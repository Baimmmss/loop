/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.desktop.state.app

import androidx.compose.material3.SnackbarHostState
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.Clipboard
import com.metrolist.desktop.state.content.SearchState
import com.metrolist.desktop.utils.AppLogger
import com.metrolist.desktop.utils.WaylandScale
import com.metrolist.shared.api.artwork.AnimatedArtworkService
import com.metrolist.shared.api.artwork.DirectCanvasProvider
import com.metrolist.shared.discord.DiscordRpcManager
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.copied
import com.metrolist.shared.state.GlobalYouTube
import com.metrolist.shared.utils.OsUtil
import dev.nucleusframework.share.ShareException
import dev.nucleusframework.share.ShareSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.getString
import java.awt.Toolkit
import java.awt.datatransfer.StringSelection

object AppState {
    val directCanvasProvider by lazy { DirectCanvasProvider(GlobalYouTube.client) }
    val animatedArtworkService by lazy { AnimatedArtworkService(GlobalYouTube.client) }
    internal val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    val snackbarHostState = SnackbarHostState()

    @Volatile
    private var activeClipboard: Clipboard? = null

    internal fun bindClipboard(clipboard: Clipboard) {
        activeClipboard = clipboard
    }

    internal fun unbindClipboard(clipboard: Clipboard) {
        if (activeClipboard === clipboard) activeClipboard = null
    }

    @OptIn(ExperimentalComposeUiApi::class)
    fun copyToClipboard(
        text: String,
        onCopied: () -> Unit = {},
    ) {
        val composeClipboard = activeClipboard
        if (WaylandScale.isNativeWaylandActive() && composeClipboard != null) {
            scope.launch {
                runCatching {
                    composeClipboard.setClipEntry(ClipEntry(StringSelection(text)))
                    onCopied()
                    snackbarHostState.showSnackbar(getString(Res.string.copied))
                }
            }
            return
        }
        try {
            val sel = StringSelection(text)
            Toolkit.getDefaultToolkit().systemClipboard.setContents(sel, sel)
            onCopied()
            scope.launch { snackbarHostState.showSnackbar(getString(Res.string.copied)) }
        } catch (_: Exception) {
        }
    }

    fun shareLink(
        link: String,
        title: String,
        onCopied: () -> Unit = {},
    ) {
        copyToClipboard(link, onCopied)
        if (OsUtil.isLinux) {
            return
        }
        scope.launch {
            try {
                ShareSheet.share {
                    this.title = title
                    url(link)
                }
            } catch (e: ShareException) {
                AppLogger.warning("Main", "${e.error}: ${e.message}")
            }
        }
    }

    suspend fun release() {
        SearchState.close()
        scope.coroutineContext[Job]?.cancelAndJoin()
        DiscordRpcManager
            .destroy()
        runCatching { GlobalYouTube.close() }
    }
}
