package com.metrolist.shared.api.lyrics

import com.metrolist.shared.api.musicvideo.MusicVideoMatcher

internal data class OriginalSongQuery(
    val title: String,
    val artist: String,
)

private const val VARIANT_WORDS =
    "remix|slowed|slow down|reverb|sped|speed up|nightcore|bootleg|dj|版|纯音乐|edit|version|ver\\.|tik ?tok|douyin|phonk|" +
        "jumpstyle|bass ?boost(?:ed)?|8d|lyrics?|lirik|pitched|feat\\.?|ft\\.?|official|video|audio|visuali[sz]er|instrumental|extended|best part|mashup|tradu[cç][aã]o"
private val PIPE = Regex("\\s*[|｜]\\s*")
private val BRACKETED_VARIANT =
    Regex("\\s*[(\\[（【][^()\\[\\]（）【】]*(?:$VARIANT_WORDS)[^()\\[\\]（）【】]*[)\\]）】]", RegexOption.IGNORE_CASE)
private val TRAILING_VARIANT = Regex("\\s+(?:[-–—]\\s*)?(?:slowed|sped up|nightcore|remix)(?:\\s.*)?$", RegexOption.IGNORE_CASE)
private val HASHTAG = Regex("\\s*[@#]\\S+")
private val ARTIST_DASH = Regex("\\s+[-–—]\\s+")
private val ANY_BRACKETS = Regex("\\s*[(\\[（【][^()\\[\\]（）【】]*[)\\]）】]")
private val MASHUP_SEPARATOR = Regex("\\s+[x×]\\s+", RegexOption.IGNORE_CASE)
private const val MAX_MASHUP_SONGS = 3
private const val MIN_ARTIST_CREDITS = 3
private val ARTIST_SEPARATOR = Regex("\\s*,\\s*|\\s+(?:&|x|feat\\.?|ft\\.?)\\s+", RegexOption.IGNORE_CASE)
private val SYMBOLS = Regex("[\\p{So}\\p{Cf}]")

/**
 * The songs a remix, slowed upload or mashup is based on, each with the readings of its title worth trying in order.
 * Empty when the title is not that of an edited version.
 */
internal fun originalSongQueries(
    title: String,
    artist: String,
): List<List<OriginalSongQuery>> {
    var core = title.split(PIPE).first()
    while (true) {
        val stripped = core.replace(BRACKETED_VARIANT, " ")
        if (stripped == core) break
        core = stripped
    }
    core = core.replace(HASHTAG, "").replace(TRAILING_VARIANT, "").cleaned()
    val songs =
        core
            .replace(ANY_BRACKETS, "")
            .split(MASHUP_SEPARATOR)
            .map { it.cleaned() }
            .filter(String::isNotBlank)
    if (songs.size > 1) return songs.take(MAX_MASHUP_SONGS).map { listOf(OriginalSongQuery(it, "")) }
    if (core.isBlank() || core == title.trim()) return emptyList()
    val parts = core.split(ARTIST_DASH, limit = 2).map { it.cleaned() }.filter(String::isNotBlank)
    return listOf(
        if (parts.size == 2) {
            listOf(OriginalSongQuery(parts[1], parts[0]), OriginalSongQuery(parts[0], parts[1]))
        } else {
            listOf(OriginalSongQuery(core, artist.trim()))
        },
    )
}

/**
 * The artist most video titles credit for [title], from (video title, uploader) pairs.
 * Null when no name clearly leads, because a guess would show another song's lyrics.
 */
internal fun originalArtist(
    title: String,
    videos: List<Pair<String, String?>>,
): String? {
    val wanted = MusicVideoMatcher.normalizeTitle(title)
    val credits =
        videos
            .mapNotNull { (videoTitle, uploader) ->
                val parts =
                    videoTitle
                        .split(PIPE)
                        .first()
                        .replace(ANY_BRACKETS, " ")
                        .split(ARTIST_DASH)
                        .map { it.trim() }
                        .filter(String::isNotEmpty)
                val names = parts.map(MusicVideoMatcher::normalizeTitle)
                when {
                    names.size >= 2 && "${names[1]} ".startsWith("$wanted ") -> parts[0]
                    names.size >= 2 && names[0] == wanted -> parts[1]
                    names.singleOrNull() == wanted -> uploader
                    else -> null
                }?.split(ARTIST_SEPARATOR)?.first()?.replace(SYMBOLS, "")?.trim()?.takeIf(String::isNotEmpty)
            }.groupBy(MusicVideoMatcher::normalizeName)
            .values
            .sortedByDescending { it.size }
    val best = credits.firstOrNull() ?: return null
    if (best.size < MIN_ARTIST_CREDITS || best.size == credits.getOrNull(1)?.size) return null
    return best
        .groupingBy { it }
        .eachCount()
        .maxBy { it.value }
        .key
}

private fun String.cleaned(): String = trim(' ', '-', '–', '—')
