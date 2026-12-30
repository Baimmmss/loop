@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.desktop.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.desktop.state.app.UiState
import com.metrolist.desktop.state.playback.LyricsState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.app_name
import com.metrolist.shared.generated.resources.choose_lyrics
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.lyrics
import com.metrolist.shared.generated.resources.lyrics_menu
import com.metrolist.shared.generated.resources.no_provider_results_found
import com.metrolist.shared.model.LyricsProvider
import com.metrolist.shared.settings.PlayerBackgroundStyle
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.ui.components.LiquidBackground
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.images.AsyncImage
import com.metrolist.shared.ui.components.lyrics.LyricsContrastScrim
import com.metrolist.shared.ui.components.lyrics.LyricsOffsetEditor
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.LyricsProviderDialog
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.player.PlayerGradientBackground
import com.metrolist.shared.ui.theme.getGradientColors
import com.metrolist.shared.ui.utils.ArtworkBlurStyle
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource

@Composable
fun LyricsDrawer(
    drawerOpen: Boolean,
    animatedDrawerWidth: Dp,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = { UiState.showLyricsDrawer = false },
    isVisible: Boolean = true,
) {
    AnimatedVisibility(
        visible = drawerOpen,
        modifier = modifier.fillMaxHeight(),
        enter =
            expandHorizontally(
                expandFrom = Alignment.End,
                animationSpec = tween(durationMillis = 280, easing = EaseOutCubic),
            ) + fadeIn(animationSpec = tween(200)),
        exit =
            shrinkHorizontally(
                shrinkTowards = Alignment.End,
                animationSpec = tween(durationMillis = 250, easing = EaseOutCubic),
            ) + fadeOut(animationSpec = tween(150)),
    ) {
        DesktopLyricsContent(
            onClose = onClose,
            colorScheme = colorScheme,
            modifier = Modifier.width(animatedDrawerWidth),
            isVisible = isVisible,
        )
    }
}

@Composable
internal fun DesktopLyricsContent(
    onClose: () -> Unit = { UiState.showLyricsDrawer = false },
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    modifier: Modifier = Modifier,
    isVisible: Boolean = true,
    showHeader: Boolean = true,
) {
    val activeSeedColor = UiState.seedColor

    val isImmersiveBg = Settings.shared.playerBackgroundStyle != PlayerBackgroundStyle.SOLID
    val isLightLiquidBg =
        Settings.shared.playerBackgroundStyle == PlayerBackgroundStyle.LIQUID && colorScheme.surface.luminance() >= 0.5f
    val immersiveForeground = if (isLightLiquidBg) Color.Black else Color.White

    val textBackgroundColor by animateColorAsState(
        targetValue =
            when (Settings.shared.playerBackgroundStyle) {
                PlayerBackgroundStyle.BLURRED_ARTWORK,
                PlayerBackgroundStyle.GRADIENT,
                PlayerBackgroundStyle.ANIMATED_GRADIENT,
                -> Color.White

                PlayerBackgroundStyle.LIQUID -> immersiveForeground

                PlayerBackgroundStyle.SOLID -> colorScheme.primary
            },
        label = "TextBackgroundColor",
    )

    val headerBg =
        if (isImmersiveBg) {
            immersiveForeground.copy(alpha = 0.14f)
        } else {
            Color.Transparent
        }
    val headerTextColor = if (isImmersiveBg) immersiveForeground else colorScheme.onSurface
    val headerIconTint = if (isImmersiveBg) immersiveForeground.copy(alpha = 0.85f) else colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = RoundedCornerShape(16.dp),
        color =
            if (isImmersiveBg) {
                if (isLightLiquidBg) {
                    Color.White
                } else {
                    Color.Black
                }
            } else {
                colorScheme.surface
            },
    ) {
        val drawerContent = @Composable {
            if (isImmersiveBg) {
                val style = Settings.shared.playerBackgroundStyle
                val hasArtwork = style == PlayerBackgroundStyle.BLURRED_ARTWORK || style == PlayerBackgroundStyle.LIQUID
                LyricsContrastScrim(
                    backgroundColors =
                        when (style) {
                            PlayerBackgroundStyle.BLURRED_ARTWORK -> listOf(colorScheme.surfaceContainerHigh)
                            PlayerBackgroundStyle.LIQUID -> listOf(Color.Black)
                            else -> getGradientColors(activeSeedColor)
                        },
                    artworkUrl = PlayerState.currentArtworkUrl.takeIf { hasArtwork },
                    artworkScrimAlpha = 0.45f,
                    isLiquid = style == PlayerBackgroundStyle.LIQUID,
                    foregroundColor = textBackgroundColor,
                )
            }
            Column(modifier = Modifier.fillMaxSize()) {
                if (showHeader) {
                    Surface(
                        color = headerBg,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 12.dp),
                    ) {
                        LyricsHeader(
                            contentColor = headerTextColor,
                            secondaryColor = headerIconTint,
                            onClose = onClose,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        )
                    }
                }

                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 32.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    val currentSongId = PlayerState.currentTrack?.id
                    val hasLyrics = LyricsState.currentLyricsSongId == currentSongId && !LyricsState.currentLyrics.isNullOrBlank()
                    val contentMaxWidth = if (hasLyrics) 1100.dp else Dp.Unspecified
                    Box(modifier = Modifier.fillMaxHeight().widthIn(max = contentMaxWidth).fillMaxWidth()) {
                        LaunchedEffect(
                            currentSongId,
                            Settings.shared.lyricsProviderOrder,
                            Settings.shared.lyricsEnabledProviders,
                            Settings.shared.lyricsYoutubeCaptionsEnabled,
                        ) {
                            if (currentSongId != null) {
                                PlayerState.currentTrack?.let { track ->
                                    val currentProvider =
                                        LyricsState.currentLyricsProvider?.let {
                                            LyricsProvider.parseTokenFromSettings(it)
                                        }
                                    val isCurrentProviderDisabled =
                                        currentProvider in LyricsProvider.userConfigurable &&
                                            currentProvider !in LyricsState.lyricsEnabledProviders
                                    LyricsState.fetchLyrics(track, skipCache = isCurrentProviderDisabled)
                                }
                            }
                        }
                        DesktopLyricsContent(
                            textColor = textBackgroundColor,
                            textSizeMultiplier = 1.55f,
                            isVisible = isVisible,
                        )
                    }
                }

                AnimatedVisibility(
                    visible = LyricsState.showLyricsOffsetEditor,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut(),
                ) {
                    LyricsOffsetEditor(
                        offsetMs = LyricsState.currentLyricsOffsetMs,
                        onOffsetChange = { offset ->
                            LyricsState.updateLyricsOffset(offset)
                        },
                        onDone = { LyricsState.showLyricsOffsetEditor = false },
                        contentColor = textBackgroundColor,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Keep the background moving until a covering player or video has finished its entry transition.
        val backgroundActive by produceState(isVisible, isVisible) {
            if (!isVisible) delay(COVER_TRANSITION_SETTLE_MS)
            value = isVisible
        }
        Box(modifier = Modifier.fillMaxSize()) {
            when (Settings.shared.playerBackgroundStyle) {
                PlayerBackgroundStyle.GRADIENT -> {
                    PlayerGradientBackground(getGradientColors(activeSeedColor), animate = false) {
                        drawerContent()
                    }
                }

                PlayerBackgroundStyle.ANIMATED_GRADIENT -> {
                    PlayerGradientBackground(
                        getGradientColors(activeSeedColor),
                        animate = true,
                        active = PlayerState.isPlaying && backgroundActive,
                    ) {
                        drawerContent()
                    }
                }

                PlayerBackgroundStyle.BLURRED_ARTWORK -> {
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black))
                    Box(modifier = Modifier.fillMaxSize()) {
                        AsyncImage(
                            url = PlayerState.currentArtworkUrl ?: "",
                            artworkPreview = PlayerState.artworkPreview,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            blur =
                                ArtworkBlurStyle(
                                    radius = 60.dp,
                                    backgroundColor = Color.Black,
                                    scale = 1.6f,
                                    scrimColor = Color.Black.copy(alpha = 0.45f),
                                ),
                        )
                    }
                    drawerContent()
                }

                PlayerBackgroundStyle.LIQUID -> {
                    LiquidBackground(
                        artworkUrl = PlayerState.currentArtworkUrl,
                        isPlaying = PlayerState.isPlaying,
                        visible = backgroundActive,
                    )
                    drawerContent()
                }

                PlayerBackgroundStyle.SOLID -> {
                    drawerContent()
                }
            }
        }
    }
}

private const val COVER_TRANSITION_SETTLE_MS = 500L

@Composable
internal fun LyricsProviderButton(modifier: Modifier = Modifier) {
    val track = PlayerState.currentTrack ?: return
    var showProviderDialog by remember { mutableStateOf(false) }
    PopupVisibility(visible = showProviderDialog) {
        LyricsProviderDialog(
            search = LyricsState.providerSearch,
            noResultsText = stringResource(Res.string.no_provider_results_found),
            onDismiss = { showProviderDialog = false },
            onSelect = { result ->
                PlayerState.currentTrack?.let { LyricsState.selectProviderResult(it, result) }
                showProviderDialog = false
            },
        )
    }
    Button(
        onClick = {
            LyricsState.fetchProviderResults(
                track,
                LyricsState.queryTitle ?: track.title,
                LyricsState.queryArtist ?: track.artists.joinToString { it.name },
            )
            showProviderDialog = true
        },
        modifier = modifier,
    ) {
        Text(
            text = stringResource(Res.string.choose_lyrics),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
        )
    }
}

@Composable
internal fun LyricsHeader(
    contentColor: Color,
    secondaryColor: Color,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    showWordmark: Boolean = false,
) {
    var showLyricsMenu by remember { mutableStateOf(false) }
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = {
                showLyricsMenu = false
                LyricsState.showLyricsOffsetEditor = false
                onClose()
            },
            modifier = Modifier.size(40.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                MetrolistIcons.Outlined.KeyboardArrowDown,
                contentDescription = stringResource(Res.string.close),
                modifier = Modifier.size(20.dp),
            )
        }
        if (showWordmark) {
            Text(
                stringResource(Res.string.app_name),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                modifier = Modifier.padding(end = 12.dp),
            )
        }
        val artworkUrl = PlayerState.currentArtworkUrl
        if (!artworkUrl.isNullOrBlank()) {
            AsyncImage(
                url = artworkUrl,
                artworkPreview = PlayerState.artworkPreview,
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)),
                contentScale = ContentScale.Crop,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            val track = PlayerState.currentTrack
            Text(
                track?.title?.takeIf { it.isNotBlank() } ?: stringResource(Res.string.lyrics),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (track != null) {
                Text(
                    text =
                        listOfNotNull(
                            track.artists.joinToString { it.name },
                            track.album?.name,
                        ).filter { it.isNotBlank() }.joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = secondaryColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            LyricsProviderButton()
            Box {
                IconButton(
                    onClick = { showLyricsMenu = !showLyricsMenu },
                    modifier = Modifier.size(36.dp).navigationPopupSource(),
                    shapes = IconButtonDefaults.shapes(),
                ) {
                    Icon(
                        MetrolistIcons.Outlined.MoreVert,
                        contentDescription = stringResource(Res.string.lyrics_menu),
                        modifier = Modifier.size(20.dp),
                        tint = secondaryColor,
                    )
                }
                LyricsActionsMenuCard(
                    expanded = showLyricsMenu,
                    colorScheme = MaterialTheme.colorScheme,
                    onDismiss = { showLyricsMenu = false },
                    onShowLyricsOffset = {
                        showLyricsMenu = false
                        LyricsState.showLyricsOffsetEditor = true
                    },
                )
            }
        }
    }
}
