/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

package com.metrolist.android.widget

import com.metrolist.shared.api.lyrics.LyricsUtils
import com.metrolist.shared.model.LyricsEntry

internal enum class LyricsWidgetStatus {
    IDLE,
    LOADING,
    READY,
    NOT_FOUND,
}

internal data class LyricsWidgetSnapshot(
    val songId: String? = null,
    val status: LyricsWidgetStatus = LyricsWidgetStatus.IDLE,
    val lines: List<LyricsEntry> = emptyList(),
    val isSynced: Boolean = false,
    val providerLabel: String? = null,
    val offsetMs: Int = 0,
)

internal data class LyricsWidgetDisplayLines(
    val previous: String?,
    val current: String,
    val next: String?,
    val lineIndex: Int,
)

internal const val LYRICS_WIDGET_MIN_TICK_MS = 250L
internal const val LYRICS_WIDGET_MAX_TICK_MS = 10_000L
private const val LYRICS_WIDGET_LOOKAHEAD_MS = 100L
private const val LYRICS_WIDGET_TALL_MIN_HEIGHT_DP = 170

internal fun isTallLyricsWidget(heightDp: Int): Boolean = heightDp >= LYRICS_WIDGET_TALL_MIN_HEIGHT_DP

internal fun resolveLyricsWidgetLines(
    snapshot: LyricsWidgetSnapshot,
    positionMs: Long,
    loadingText: String,
    notFoundText: String,
    idleHintText: String,
): LyricsWidgetDisplayLines =
    when (snapshot.status) {
        LyricsWidgetStatus.IDLE -> {
            LyricsWidgetDisplayLines(
                previous = null,
                current = idleHintText,
                next = null,
                lineIndex = -1,
            )
        }

        LyricsWidgetStatus.LOADING -> {
            LyricsWidgetDisplayLines(
                previous = null,
                current = loadingText,
                next = null,
                lineIndex = -2,
            )
        }

        LyricsWidgetStatus.NOT_FOUND -> {
            LyricsWidgetDisplayLines(
                previous = null,
                current = notFoundText,
                next = null,
                lineIndex = -3,
            )
        }

        LyricsWidgetStatus.READY -> {
            val nonBlank = snapshot.lines.filter { it.text.isNotBlank() }
            if (nonBlank.isEmpty()) {
                LyricsWidgetDisplayLines(
                    previous = null,
                    current = notFoundText,
                    next = null,
                    lineIndex = -3,
                )
            } else if (!snapshot.isSynced) {
                LyricsWidgetDisplayLines(
                    previous = nonBlank.getOrNull(0)?.text?.takeIf { nonBlank.size >= 3 },
                    current =
                        if (nonBlank.size >= 3) {
                            nonBlank[1].text
                        } else {
                            nonBlank[0].text
                        },
                    next =
                        if (nonBlank.size >= 3) {
                            nonBlank[2].text
                        } else {
                            nonBlank.getOrNull(1)?.text
                        },
                    lineIndex = 0,
                )
            } else {
                val effectivePosition = LyricsUtils.lyricsPositionForOffset(positionMs, snapshot.offsetMs)
                val rawIndex = LyricsUtils.findCurrentLineIndex(nonBlank, effectivePosition)
                if (rawIndex < 0) {
                    LyricsWidgetDisplayLines(
                        previous = null,
                        current = nonBlank[0].text,
                        next = nonBlank.getOrNull(1)?.text,
                        lineIndex = -1,
                    )
                } else {
                    val idx = rawIndex.coerceIn(0, nonBlank.lastIndex)
                    LyricsWidgetDisplayLines(
                        previous = nonBlank.getOrNull(idx - 1)?.text,
                        current = nonBlank[idx].text,
                        next = nonBlank.getOrNull(idx + 1)?.text,
                        lineIndex = idx,
                    )
                }
            }
        }
    }

internal fun nextLyricsWidgetUpdateDelayMs(
    snapshot: LyricsWidgetSnapshot,
    positionMs: Long,
): Long {
    if (snapshot.status != LyricsWidgetStatus.READY || !snapshot.isSynced) {
        return LYRICS_WIDGET_MAX_TICK_MS
    }
    val nonBlank = snapshot.lines.filter { it.text.isNotBlank() }
    if (nonBlank.isEmpty()) return LYRICS_WIDGET_MAX_TICK_MS
    val effectivePosition = LyricsUtils.lyricsPositionForOffset(positionMs, snapshot.offsetMs)
    val currentIndex = LyricsUtils.findCurrentLineIndex(nonBlank, effectivePosition)
    val nextLine = nonBlank.getOrNull(currentIndex + 1) ?: return LYRICS_WIDGET_MAX_TICK_MS
    val deltaMs = nextLine.time - effectivePosition - LYRICS_WIDGET_LOOKAHEAD_MS + 40L
    return deltaMs.coerceIn(LYRICS_WIDGET_MIN_TICK_MS, LYRICS_WIDGET_MAX_TICK_MS)
}
