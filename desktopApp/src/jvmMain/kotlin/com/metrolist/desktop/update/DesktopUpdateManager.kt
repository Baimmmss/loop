/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.desktop.update

import com.metrolist.desktop.utils.desktopRestartCommand
import com.metrolist.desktop.utils.prepareDesktopRelaunch
import com.metrolist.shared.BuildConfig
import com.metrolist.shared.network.sharedOkHttpClient
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.update.ReleaseVersion
import com.metrolist.shared.utils.OsUtil
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.Call
import okhttp3.Request
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest

@Serializable
data class GitHubDesktopRelease(
    @SerialName("tag_name") val tagName: String,
    @SerialName("html_url") val url: String,
    val draft: Boolean = false,
    val prerelease: Boolean = false,
    val body: String? = null,
    @SerialName("published_at") val publishedAt: String? = null,
    val assets: List<GitHubDesktopAsset> = emptyList(),
) {
    val version: String get() = tagName.removePrefix("v")

    /** The macOS disk image for this Mac; no other desktop platform has published builds. */
    val dmg: GitHubDesktopAsset?
        get() =
            assets.singleOrNull {
                OsUtil.isMac && it.state == "uploaded" && it.name == "loop-macos-${desktopArchitecture()}-$version.dmg"
            }
}

@Serializable
data class GitHubDesktopAsset(
    val name: String,
    val state: String,
    val size: Long,
    val digest: String? = null,
    @SerialName("browser_download_url") val downloadUrl: String,
)

object DesktopUpdateManager {
    private const val RELEASES_URL = "https://api.github.com/repos/Baimmmss/loop/releases?per_page=50"

    // Waits for this process, swaps the bundles and reopens the app; a failed swap puts the old bundle back.
    private val swapScript =
        $$"""
        pid=$1 app=$2 staged=$3 previous=$4
        shift 4
        while kill -0 "$pid" 2>/dev/null; do sleep 0.2; done
        mv "$app" "$previous" && { mv "$staged" "$app" || mv "$previous" "$app"; }
        [ -d "$app" ] || exit 1
        "$@"
        rm -rf "$staged" "$previous"
        """.trimIndent()

    private val json = Json { ignoreUnknownKeys = true }
    private val mutableDownloadProgress = MutableStateFlow<Int?>(null)
    val downloadProgress = mutableDownloadProgress.asStateFlow()

    @Volatile private var activeDownload: Call? = null

    /** Published stable releases, newest first. */
    suspend fun check(): Result<List<GitHubDesktopRelease>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val request =
                    Request
                        .Builder()
                        .url(RELEASES_URL)
                        .header("Accept", "application/vnd.github+json")
                        .header("User-Agent", "loop-desktop/${BuildConfig.APP_VERSION}")
                        .build()
                val releases =
                    sharedOkHttpClient.newCall(request).execute().use { response ->
                        check(response.isSuccessful) { "GitHub returned ${response.code}" }
                        json.decodeFromString<List<GitHubDesktopRelease>>(response.body.string())
                    }
                Settings.shared.lastUpdateCheckTimestamp = System.currentTimeMillis()
                releases
                    .filter { !it.draft && !it.prerelease && ReleaseVersion.parse(it.version) != null }
                    .sortedByDescending { ReleaseVersion.parse(it.version) }
            }.onFailure { if (it is CancellationException) throw it }
        }

    /** The newest release that is newer than this app and has a build for this computer. */
    fun availableUpdate(releases: List<GitHubDesktopRelease>): GitHubDesktopRelease? {
        val current = ReleaseVersion.parse(BuildConfig.APP_VERSION) ?: return null
        return releases.firstOrNull { release ->
            release.dmg != null && ReleaseVersion.parse(release.version)?.let { it > current } == true
        }
    }

    /** False when running from source, from the disk image or from a folder this user cannot change. */
    fun canInstall(): Boolean = installedBundle() != null

    fun cancelDownload() {
        activeDownload?.cancel()
    }

    /** Prepares [release] next to the installed app. The swap happens once this process exits. */
    suspend fun install(release: GitHubDesktopRelease): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutableDownloadProgress.value = null
            runCatching {
                val bundle = checkNotNull(installedBundle()) { "This copy of the app cannot replace itself" }
                val asset = checkNotNull(release.dmg) { "Release ${release.version} has no disk image" }
                val staged = File(bundle.parentFile, ".loop-update.app")
                val previous = File(bundle.parentFile, ".loop-previous.app")
                val work = Files.createTempDirectory("loop-update").toFile()
                try {
                    val dmg = File(work, asset.name)
                    download(asset, dmg)
                    staged.deleteRecursively()
                    previous.deleteRecursively()
                    copyFromImage(dmg, File(work, "mount"), staged)
                    verify(staged, bundle, release.version)
                    currentCoroutineContext().ensureActive()
                    ProcessBuilder(
                        "/bin/sh",
                        "-c",
                        swapScript,
                        "loop-update",
                        ProcessHandle.current().pid().toString(),
                        bundle.path,
                        staged.path,
                        previous.path,
                        *desktopRestartCommand().toTypedArray(),
                    ).prepareDesktopRelaunch()
                        .redirectOutput(ProcessBuilder.Redirect.DISCARD)
                        .redirectError(ProcessBuilder.Redirect.DISCARD)
                        .start()
                    Unit
                } catch (error: Throwable) {
                    staged.deleteRecursively()
                    throw error
                } finally {
                    work.deleteRecursively()
                }
            }.onFailure { if (it is CancellationException) throw it }
        }

    private fun installedBundle(): File? {
        if (!OsUtil.isMac) return null
        val executable = System.getProperty("jpackage.app-path") ?: return null
        val bundle = File(executable.substringBefore("/Contents/MacOS/"))
        return bundle.takeIf { it.name.endsWith(".app") && it.isDirectory && it.canWrite() && it.parentFile.canWrite() }
    }

    private suspend fun download(
        asset: GitHubDesktopAsset,
        destination: File,
    ) {
        val expected = asset.digest?.takeIf { it.startsWith("sha256:") }?.removePrefix("sha256:")
        checkNotNull(expected) { "The release has no SHA-256 digest" }
        val call = sharedOkHttpClient.newCall(Request.Builder().url(asset.downloadUrl).build())
        activeDownload = call
        val digest = MessageDigest.getInstance("SHA-256")
        try {
            currentCoroutineContext().ensureActive()
            call.execute().use { response ->
                check(response.isSuccessful) { "Download returned ${response.code}" }
                response.body.byteStream().use { input ->
                    destination.outputStream().use { output ->
                        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
                        var downloaded = 0L
                        while (true) {
                            currentCoroutineContext().ensureActive()
                            val count = input.read(buffer)
                            if (count < 0) break
                            downloaded += count
                            check(downloaded <= asset.size) { "Download exceeded its expected size" }
                            output.write(buffer, 0, count)
                            digest.update(buffer, 0, count)
                            mutableDownloadProgress.value = (downloaded * 100 / asset.size).toInt()
                        }
                    }
                }
            }
        } finally {
            activeDownload = null
        }
        check(digest.digest().joinToString("") { "%02x".format(it) }.equals(expected, ignoreCase = true)) {
            "The download did not match GitHub's checksum"
        }
    }

    private fun copyFromImage(
        dmg: File,
        mount: File,
        staged: File,
    ) {
        check(mount.mkdir()) { "Could not create the mount folder" }
        run("/usr/bin/hdiutil", "attach", "-readonly", "-nobrowse", "-noautoopen", "-mountpoint", mount.path, dmg.path)
        try {
            run("/usr/bin/ditto", File(mount, "loop.app").path, staged.path)
        } finally {
            run("/usr/bin/hdiutil", "detach", "-force", mount.path)
        }
    }

    private fun verify(
        staged: File,
        bundle: File,
        version: String,
    ) {
        run("/usr/bin/codesign", "--verify", "--deep", "--strict", staged.path)
        check(plistValue(staged, "CFBundleIdentifier") == plistValue(bundle, "CFBundleIdentifier")) { "The download is a different app" }
        check(plistValue(staged, "CFBundleShortVersionString") == version) { "The download is a different version" }
    }

    private fun plistValue(
        bundle: File,
        key: String,
    ): String = run("/usr/libexec/PlistBuddy", "-c", "Print :$key", File(bundle, "Contents/Info.plist").path).trim()

    private fun run(vararg command: String): String {
        val process = ProcessBuilder(*command).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().use { it.readText() }
        check(process.waitFor() == 0) { "${command.first()} failed: $output" }
        return output
    }
}

private fun desktopArchitecture(): String = if (System.getProperty("os.arch").lowercase() in setOf("aarch64", "arm64")) "arm64" else "x64"
