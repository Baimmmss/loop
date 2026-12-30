/**
 * Metrolist Project (C) 2026
 * Licensed under GPL-3.0 | See git history for contributors
 */

@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class, ExperimentalMaterial3ExpressiveApi::class)

package com.metrolist.desktop.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInBack
import androidx.compose.animation.core.EaseOutBack
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.metrolist.desktop.constants.BottomPlayerHeight
import com.metrolist.desktop.deviceconnect.DesktopDeviceConnect
import com.metrolist.desktop.state.app.AppState
import com.metrolist.desktop.state.app.UiState
import com.metrolist.desktop.state.content.ArtistState
import com.metrolist.desktop.state.content.PlaylistAlbumState
import com.metrolist.desktop.state.playback.ListenTogetherState
import com.metrolist.desktop.state.playback.LyricsState
import com.metrolist.desktop.state.playback.PlayerState
import com.metrolist.desktop.ui.theme.InkTheme
import com.metrolist.shared.db.MusicDatabase
import com.metrolist.shared.generated.resources.Res
import com.metrolist.shared.generated.resources.action_like
import com.metrolist.shared.generated.resources.cast
import com.metrolist.shared.generated.resources.close
import com.metrolist.shared.generated.resources.close_miniplayer
import com.metrolist.shared.generated.resources.device_connect_title
import com.metrolist.shared.generated.resources.done
import com.metrolist.shared.generated.resources.expand
import com.metrolist.shared.generated.resources.loading
import com.metrolist.shared.generated.resources.lyrics
import com.metrolist.shared.generated.resources.media_details
import com.metrolist.shared.generated.resources.menu_repeat_all
import com.metrolist.shared.generated.resources.menu_repeat_off
import com.metrolist.shared.generated.resources.menu_repeat_one
import com.metrolist.shared.generated.resources.menu_shuffle_off
import com.metrolist.shared.generated.resources.menu_shuffle_on
import com.metrolist.shared.generated.resources.more
import com.metrolist.shared.generated.resources.next
import com.metrolist.shared.generated.resources.not_playing
import com.metrolist.shared.generated.resources.now_spinning
import com.metrolist.shared.generated.resources.open_miniplayer
import com.metrolist.shared.generated.resources.pause
import com.metrolist.shared.generated.resources.play
import com.metrolist.shared.generated.resources.playback_reconnecting
import com.metrolist.shared.generated.resources.previous
import com.metrolist.shared.generated.resources.repeat
import com.metrolist.shared.generated.resources.shuffle
import com.metrolist.shared.generated.resources.video_viewer
import com.metrolist.shared.generated.resources.volume
import com.metrolist.shared.model.RepeatMode
import com.metrolist.shared.model.SongItem
import com.metrolist.shared.model.isLive
import com.metrolist.shared.playback.SleepTimerState
import com.metrolist.shared.settings.PlayerType
import com.metrolist.shared.settings.Settings
import com.metrolist.shared.settings.SliderStyle
import com.metrolist.shared.settings.displayName
import com.metrolist.shared.state.SongLikeState
import com.metrolist.shared.ui.components.AlertDialog
import com.metrolist.shared.ui.components.LiveBadge
import com.metrolist.shared.ui.components.PlayerLikeShareButtons
import com.metrolist.shared.ui.components.PlayerMenuAction
import com.metrolist.shared.ui.components.PopupVisibility
import com.metrolist.shared.ui.components.VintagePlayerControls
import com.metrolist.shared.ui.components.VintagePlayerControlsText
import com.metrolist.shared.ui.components.isLikedAsState
import com.metrolist.shared.ui.components.rememberTrackMarquee
import com.metrolist.shared.ui.components.sliders.PlaybackProgressSlider
import com.metrolist.shared.ui.icons.MetrolistIcons
import com.metrolist.shared.ui.menu.SongDetailsContent
import com.metrolist.shared.ui.menu.cursorContextMenu
import com.metrolist.shared.ui.menu.rememberCursorContextMenuState
import com.metrolist.shared.ui.navigation.AdaptiveWidthBreakpoint
import com.metrolist.shared.ui.navigation.blockInput
import com.metrolist.shared.ui.navigation.navigationPopupSource
import com.metrolist.shared.ui.theme.uiEnhanced
import com.metrolist.shared.utils.ShareUrls
import com.metrolist.shared.utils.formatDuration
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import org.jetbrains.compose.resources.stringResource
import org.koin.core.context.GlobalContext
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds
import com.metrolist.shared.ui.components.SleepTimerDialog as SharedSleepTimerDialog

@Composable
fun PersistentPlayerDrawer(
    colorScheme: ColorScheme,
    availableWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val preferredWidth =
        when (AdaptiveWidthBreakpoint.of(currentWindowAdaptiveInfoV2().windowSizeClass.minWidthDp.dp)) {
            AdaptiveWidthBreakpoint.COMPACT -> 300.dp
            AdaptiveWidthBreakpoint.MEDIUM, AdaptiveWidthBreakpoint.EXPANDED -> 320.dp
            else -> 400.dp
        }
    val drawerOpen =
        UiState.showPersistentPlayerDrawer &&
            PlayerState.currentTrack != null &&
            availableWidth >= 280.dp
    val targetDrawerWidth = if (drawerOpen) minOf(preferredWidth, availableWidth) else 0.dp
    val animatedDrawerWidth by animateDpAsState(
        targetValue = targetDrawerWidth,
        animationSpec = tween(durationMillis = 280, easing = EaseOutCubic),
        label = "queueDrawerWidth",
    )
    AnimatedVisibility(
        visible = drawerOpen,
        modifier = modifier.fillMaxHeight(),
        enter = fadeIn(animationSpec = tween(200)),
        exit = fadeOut(animationSpec = tween(150)),
    ) {
        DesktopQueueContent(
            onDismiss = { UiState.showPersistentPlayerDrawer = false },
            colorScheme = colorScheme,
            modifier = Modifier.width(animatedDrawerWidth).blockInput(!drawerOpen || animatedDrawerWidth != targetDrawerWidth),
        )
    }
}

@Composable
fun LyricsDrawer(
    colorScheme: ColorScheme,
    availableWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val preferredWidth =
        when (AdaptiveWidthBreakpoint.of(currentWindowAdaptiveInfoV2().windowSizeClass.minWidthDp.dp)) {
            AdaptiveWidthBreakpoint.COMPACT -> 300.dp
            AdaptiveWidthBreakpoint.MEDIUM, AdaptiveWidthBreakpoint.EXPANDED -> 320.dp
            else -> 420.dp
        }
    val drawerOpen =
        UiState.showLyricsDrawer &&
            PlayerState.currentTrack != null &&
            availableWidth >= 280.dp
    val targetDrawerWidth = if (drawerOpen) minOf(preferredWidth, availableWidth) else 0.dp
    val animatedDrawerWidth by animateDpAsState(
        targetValue = targetDrawerWidth,
        animationSpec = tween(durationMillis = 280, easing = EaseOutCubic),
        label = "lyricsDrawerWidth",
    )
    LyricsDrawer(
        drawerOpen = drawerOpen,
        animatedDrawerWidth = animatedDrawerWidth,
        colorScheme = colorScheme,
        modifier = modifier,
        onClose = { UiState.showLyricsDrawer = false },
        isVisible = !PlayerState.isExpanded && !UiState.videoFullscreenObscuresPlayer,
    )
}

private fun openCurrentTrackCollection() {
    val song = PlayerState.currentTrack ?: return
    PlaylistAlbumState.openSongAlbum(song)
}

@Composable
internal fun SleepTimerDialog(onDismiss: () -> Unit) {
    val remaining by PlayerState.sleepTimerTimeLeftMs.collectAsState()
    SharedSleepTimerDialog(
        state =
            SleepTimerState(
                isActive = PlayerState.sleepTimerEnabled,
                remainingMs = remaining,
                stopAfterCurrentSong = PlayerState.sleepTimerStopAfterCurrentSong,
                fadeOut = PlayerState.sleepTimerFadeOut,
                finishCurrentSong = PlayerState.sleepTimerFinishCurrentSong,
            ),
        onDismiss = onDismiss,
        onStart = { durationMs, fadeOut, finishCurrentSong ->
            PlayerState.startSleepTimer(durationMs, stopAfterCurrentSong = false, fadeOut = fadeOut, finishCurrentSong = finishCurrentSong)
        },
        onStopAfterCurrentSong = { fadeOut -> PlayerState.startSleepTimer(0L, stopAfterCurrentSong = true, fadeOut = fadeOut) },
        onCancelTimer = PlayerState::clearSleepTimer,
        allowEndOfSong = !PlayerState.isLiveStream,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun MetrolistPlayPauseButton(
    isPlaying: Boolean,
    isLoading: Boolean,
    onClick: () -> Unit,
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()

    val scale by animateFloatAsState(
        targetValue =
            when {
                isPressed -> 0.92f
                isHovered -> 1.08f
                else -> 1f
            },
        animationSpec = spring(dampingRatio = 0.75f),
    )

    val width by animateDpAsState(if (isWide) 120.dp else 56.dp)
    val height = 48.dp
    val shapeRadius = 24.dp
    val loadingDescription = stringResource(Res.string.loading)

    FilledTonalButton(
        modifier =
            modifier
                .size(width = width, height = height)
                .scale(scale)
                .hoverable(interactionSource),
        shapes = ButtonDefaults.shapes(shape = RoundedCornerShape(shapeRadius)),
        colors =
            ButtonDefaults.filledTonalButtonColors(
                containerColor = if (isHovered) colorScheme.primaryContainer.copy(alpha = 0.9f) else colorScheme.primaryContainer,
                contentColor = colorScheme.onPrimaryContainer,
            ),
        contentPadding = PaddingValues(0.dp),
        onClick = onClick,
        interactionSource = interactionSource,
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedContent(
                targetState = if (isLoading) null else isPlaying,
                transitionSpec = {
                    (scaleIn(animationSpec = tween(250, easing = EaseOutBack)) + fadeIn()).togetherWith(
                        scaleOut(animationSpec = tween(250, easing = EaseInBack)) + fadeOut(),
                    )
                },
            ) { playing ->
                if (playing == null) {
                    LoadingIndicator(
                        modifier = Modifier.size(24.dp).semantics { contentDescription = loadingDescription },
                        color = colorScheme.onPrimaryContainer,
                    )
                } else {
                    Icon(
                        imageVector = if (playing) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(if (isWide) 24.dp else 32.dp),
                        tint = colorScheme.onPrimaryContainer,
                    )
                }
            }
            if (isWide && !isLoading) {
                Spacer(Modifier.width(8.dp))
                AnimatedContent(
                    targetState =
                        stringResource(
                            if (isPlaying) {
                                Res.string.pause
                            } else {
                                Res.string.play
                            },
                        ),
                    transitionSpec = {
                        (slideInVertically { it / 2 } + fadeIn()).togetherWith(
                            slideOutVertically { -it / 2 } + fadeOut(),
                        )
                    },
                ) { label ->
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.onPrimaryContainer,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PlayerSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit = {},
    style: SliderStyle,
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    bufferedValue: Float = 0f,
    enabled: Boolean = true,
    showThumb: Boolean = true,
    valueProvider: () -> Float = { value },
    bufferedValueProvider: () -> Float = { bufferedValue },
) {
    PlaybackProgressSlider(
        value = value,
        valueProvider = valueProvider,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        style = style,
        isPlaying = isPlaying,
        enabled = enabled,
        showThumb = showThumb,
        colors =
            SliderDefaults.colors(
                activeTrackColor = color,
                thumbColor = if (showThumb) color else Color.Transparent,
                disabledActiveTrackColor = color,
                disabledThumbColor = if (showThumb) color else Color.Transparent,
                inactiveTrackColor = color.copy(alpha = 0.24f),
                disabledInactiveTrackColor = color.copy(alpha = 0.24f),
            ),
        bufferedFraction = bufferedValueProvider(),
        modifier = modifier,
    )
}

@Composable
fun LiveProgressBar(
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.primary,
    style: SliderStyle = Settings.shared.sliderStyle,
) {
    PlayerSlider(
        value = 1f,
        valueProvider = { 1f },
        onValueChange = {},
        onValueChangeFinished = {},
        style = style,
        isPlaying = PlayerState.isPlaying,
        color = color,
        bufferedValue = 1f,
        enabled = false,
        showThumb = false,
        modifier = modifier,
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun StandardPlayerProgress(
    colorScheme: ColorScheme,
    modifier: Modifier = Modifier,
) {
    if (UiState.videoFullscreenObscuresPlayer) return
    val playerPosition = rememberPlaybackSecondPosition()
    val playerBufferedPosition = PlayerState.playbackBufferedPosition.collectAsSecondsState()
    val playerDuration by PlayerState.playbackDuration.collectAsState()
    val isPlaying = PlayerState.isPlaying
    val isListenTogetherGuest = ListenTogetherState.isListenTogetherGuest()

    val isLive = playerIsLiveStream()
    var sliderWidthPx by remember { mutableIntStateOf(0) }
    val smoothPosition = rememberPlayerProgressPosition(playerDuration, sliderWidthPx, isLive)
    // Read the initial slider value without subscribing this row to position samples.
    val sampledProgress = if (playerDuration > 0L) PlayerState.playbackPosition.value.toFloat() / playerDuration else 0f
    val maxProgress = if (PlayerState.isCrossfading) 0.995f else 1f

    var isDragging by remember { mutableStateOf(false) }
    var pendingSeekTargetMs by remember { mutableStateOf<Long?>(null) }
    var dragStartPosMs by remember { mutableLongStateOf(-1L) }
    var sliderValue by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(pendingSeekTargetMs) {
        if (pendingSeekTargetMs != null) {
            delay(1200.milliseconds)
            pendingSeekTargetMs = null
        }
    }

    LaunchedEffect(isDragging, pendingSeekTargetMs, dragStartPosMs) {
        if (isDragging) return@LaunchedEffect
        val targetMs = pendingSeekTargetMs ?: return@LaunchedEffect
        PlayerState.playbackPosition.collect { sample ->
            if (sample != dragStartPosMs && abs(sample - targetMs) < 2000L) {
                pendingSeekTargetMs = null
            }
        }
    }

    val canSeek = !isListenTogetherGuest && !isLive

    val displayPosition = {
        when {
            isDragging || pendingSeekTargetMs != null -> (sliderValue * playerDuration).toLong()

            isLive -> playerPosition.value

            // The seek bar's clock, so the label changes in the same repaint as a progress step.
            else -> smoothPosition.longValue
        }
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (isLive) {
            LiveBadge()
            LiveProgressBar(
                modifier = Modifier.weight(1f),
                color = colorScheme.primary,
            )
            PlayerProgressTime(
                positionProvider = displayPosition,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 52.dp),
                textAlign = TextAlign.Center,
            )
        } else {
            PlayerProgressTime(
                positionProvider = displayPosition,
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 52.dp),
                textAlign = TextAlign.Center,
            )
            PlayerSlider(
                value = if (isDragging || pendingSeekTargetMs != null) sliderValue else sampledProgress.coerceIn(0f, maxProgress),
                valueProvider = {
                    when {
                        isDragging || pendingSeekTargetMs != null -> sliderValue
                        playerDuration > 0L -> (smoothPosition.longValue.toFloat() / playerDuration.toFloat()).coerceIn(0f, maxProgress)
                        else -> 0f
                    }
                },
                onValueChange = {
                    if (canSeek) {
                        if (!isDragging) {
                            isDragging = true
                            dragStartPosMs = PlayerState.playbackPosition.value
                        }
                        pendingSeekTargetMs = null
                        sliderValue = it
                    }
                },
                onValueChangeFinished = {
                    if (canSeek) {
                        val targetMs = (sliderValue * playerDuration).toLong()
                        PlayerState.seekTo(sliderValue)
                        isDragging = false
                        pendingSeekTargetMs = targetMs
                    }
                },
                style = Settings.shared.sliderStyle,
                isPlaying = isPlaying,
                color = colorScheme.primary,
                modifier = Modifier.weight(1f).onSizeChanged { sliderWidthPx = it.width },
                bufferedValueProvider = {
                    if (playerDuration > 0L) {
                        (playerBufferedPosition.value.toFloat() / playerDuration.toFloat()).coerceIn(0f, 1f)
                    } else {
                        0f
                    }
                },
                enabled = canSeek,
            )
            Text(
                text = formatDuration(playerDuration),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
                modifier = Modifier.widthIn(min = 52.dp),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun StandardBottomPlayer(
    colorScheme: ColorScheme,
    toggleWindowFullscreen: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(
                colorScheme.background,
            ).padding(horizontal = if (UiState.showLyricsDrawer) 48.dp else 32.dp)
            .padding(top = 4.dp, bottom = 16.dp),
    ) {
        InkTheme {
            CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) {
                BottomPlayerBar(MaterialTheme.colorScheme, toggleWindowFullscreen)
            }
        }
    }
}

@Composable
private fun BottomPlayerBar(
    colorScheme: ColorScheme,
    toggleWindowFullscreen: () -> Unit,
) {
    val castConnection =
        remember {
            PlayerState.castManager.state
                .map { it.isConnected }
                .distinctUntilChanged()
        }
    val isCasting by castConnection.collectAsState(PlayerState.castManager.state.value.isConnected)
    val deviceConnectState by DesktopDeviceConnect.manager.remote.state
        .collectAsState()
    val isListenTogetherGuest = ListenTogetherState.isListenTogetherGuest()
    val playerMenu = rememberCursorContextMenuState()
    var showSleepDialog by remember { mutableStateOf(false) }
    var showDetailsDialog by remember { mutableStateOf(false) }
    var showCastDialog by remember { mutableStateOf(false) }
    var showVolumeDialog by remember { mutableStateOf(false) }

    // Switch during composition so open popups dispose before Compose measures their owners.
    val windowWidth = LocalWindowInfo.current.containerSize.width
    val width = with(LocalDensity.current) { windowWidth.toDp() }

    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(colorScheme.surfaceContainer)
                .cursorContextMenu(playerMenu),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            val lyricsActive = UiState.showLyricsDrawer
            // Component fit: song info, transport, progress and actions need 900 dp to share one row.
            val inlineProgress = width >= if (lyricsActive) 600.dp else 900.dp
            if (!inlineProgress) {
                StandardPlayerProgress(colorScheme, Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 2.dp))
            }
            if (PlayerState.isReconnecting) {
                Text(
                    stringResource(Res.string.playback_reconnecting),
                    style = MaterialTheme.typography.labelMedium,
                    color = colorScheme.onSurface,
                    modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }

            val artists = PlayerState.currentTrack?.artists ?: emptyList()
            val isLiked = PlayerState.currentTrack?.let { SongLikeState.isLikedAsState(it.id) } == true

            val isCompact = width < 600.dp

            if (isCompact) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(BottomPlayerHeight).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val compactCoverInteractionSource = remember { MutableInteractionSource() }
                        val isCompactCoverHovered by compactCoverInteractionSource.collectIsHoveredAsState()
                        val compactCoverOverlayAlpha by animateFloatAsState(
                            targetValue = if (isCompactCoverHovered) 1f else 0f,
                            animationSpec = spring(stiffness = Spring.StiffnessHigh),
                        )
                        Box(
                            modifier =
                                Modifier
                                    .songThumbSize(PlayerState.currentTrack, 44.dp)
                                    .clip(RoundedCornerShape(uiEnhanced(4.dp, 8.dp)))
                                    .hoverable(compactCoverInteractionSource)
                                    .clickable(
                                        indication = null,
                                        interactionSource = remember { MutableInteractionSource() },
                                    ) { PlayerState.enterExpanded() },
                        ) {
                            AsyncImage(
                                url = PlayerState.currentArtworkUrl ?: "",
                                artworkPreview = PlayerState.artworkPreview,
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .desktopPlayerArtwork(PlayerState.currentTrack?.id),
                                contentScale = if (Settings.shared.cropAlbumArt) ContentScale.Crop else ContentScale.Fit,
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .fillMaxSize()
                                        .graphicsLayer { alpha = compactCoverOverlayAlpha }
                                        .background(Color.Black.copy(alpha = 0.6f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    MetrolistIcons.Outlined.KeyboardArrowUp,
                                    contentDescription = stringResource(Res.string.expand),
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            val trackMarquee =
                                rememberTrackMarquee(
                                    PlayerState.currentTrack?.id.orEmpty(),
                                    !UiState.videoFullscreenObscuresPlayer,
                                    10_000L,
                                )
                            Text(
                                PlayerState.currentTrack?.title ?: stringResource(Res.string.not_playing),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                color = colorScheme.onSurface,
                                modifier =
                                    Modifier
                                        .wrapContentWidth(Alignment.Start)
                                        .then(trackMarquee)
                                        .clickable(
                                            enabled = PlayerState.currentTrack != null,
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() },
                                        ) { openCurrentTrackCollection() },
                            )

                            Row(
                                modifier =
                                trackMarquee,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                artists.forEachIndexed { idx, artist ->
                                    Text(
                                        text = artist.displayName,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        modifier =
                                            Modifier.clickable(
                                                enabled = artist.id != null,
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() },
                                            ) {
                                                artist.id?.let { ArtistState.fetchArtistData(it) }
                                            },
                                    )
                                    if (idx < artists.lastIndex) {
                                        Text(
                                            ", ",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                                if (PlayerState.currentTrack?.isExplicit == true) {
                                    Spacer(Modifier.width(4.dp))
                                    ExplicitBadge()
                                }
                            }
                        }
                    }

                    Spacer(Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        PlayerLikeShareButtons(
                            isLiked = isLiked,
                            onLikeClick = { PlayerState.currentTrack?.let { PlayerState.toggleLike(it) } },
                            onShareClick = {
                                PlayerState.currentTrack?.let { track ->
                                    AppState.shareLink(ShareUrls.song(track.id), track.title)
                                }
                            },
                            onAltShareClick = { onCopied ->
                                PlayerState.currentTrack?.let { track ->
                                    AppState.shareLink(ShareUrls.song(track.id), track.title, onCopied)
                                }
                            },
                            groupHeight = 36.dp,
                            iconSize = 18.dp,
                        )

                        if (!isListenTogetherGuest) {
                            Spacer(Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = colorScheme.primaryContainer,
                                modifier = Modifier.size(36.dp),
                            ) {
                                IconButton(
                                    onClick = { PlayerState.togglePlay() },
                                    modifier = Modifier.fillMaxSize(),
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    if (PlayerState.isPlaybackLoading) {
                                        LoadingIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = colorScheme.onPrimaryContainer,
                                        )
                                    } else {
                                        Icon(
                                            if (PlayerState.isPlaying) {
                                                MetrolistIcons.Rounded.Pause
                                            } else {
                                                MetrolistIcons.Rounded.PlayArrow
                                            },
                                            contentDescription =
                                                stringResource(
                                                    if (PlayerState.isPlaying) Res.string.pause else Res.string.play,
                                                ),
                                            tint = colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.width(8.dp))

                        Box {
                            val arrowRotation by animateFloatAsState(
                                targetValue = if (playerMenu.expanded) 180f else 0f,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                            )
                            val containerColor by animateColorAsState(
                                targetValue = if (playerMenu.expanded) colorScheme.primaryContainer else colorScheme.secondaryContainer,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                            )
                            val iconColor by animateColorAsState(
                                targetValue = if (playerMenu.expanded) colorScheme.onPrimaryContainer else colorScheme.onSecondaryContainer,
                                animationSpec = spring(dampingRatio = 0.6f, stiffness = 500f),
                            )

                            Surface(
                                shape = CircleShape,
                                color = containerColor,
                                modifier = Modifier.size(36.dp),
                            ) {
                                IconButton(
                                    onClick = playerMenu::openAnchored,
                                    modifier = Modifier.fillMaxSize().navigationPopupSource(),
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        MetrolistIcons.Outlined.KeyboardArrowUp,
                                        contentDescription = stringResource(Res.string.more),
                                        tint = iconColor,
                                        modifier =
                                            Modifier
                                                .size(20.dp)
                                                .graphicsLayer { rotationZ = arrowRotation },
                                    )
                                }
                            }

                            PlayerMenuPanel(
                                expanded = playerMenu.expanded,
                                offset = playerMenu.offset,
                                onDismiss = playerMenu::dismiss,
                                onShowAddToPlaylistDialog = {
                                    playerMenu.dismiss()
                                    PlayerState.currentTrack?.let { song ->
                                        PlayerState.showAddToPlaylistSong = song
                                    }
                                },
                                onShowDetailsDialog = {
                                    playerMenu.dismiss()
                                    showDetailsDialog = true
                                },
                                onShowSleepTimerDialog = {
                                    playerMenu.dismiss()
                                    showSleepDialog = true
                                },
                            )
                        }
                    }
                }
            } else {
                val swapControls = PlayerState.swapPlayerControls

                Row(
                    modifier = Modifier.fillMaxWidth().height(BottomPlayerHeight).padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    val songInfoSection: @Composable (Modifier, Boolean) -> Unit = { sectionModifier, isCentered ->
                        Row(
                            modifier = sectionModifier.fillMaxHeight(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = if (isCentered) Arrangement.Center else Arrangement.Start,
                        ) {
                            val standardCoverInteractionSource = remember { MutableInteractionSource() }
                            val isStandardCoverHovered by standardCoverInteractionSource.collectIsHoveredAsState()
                            val standardCoverOverlayAlpha by animateFloatAsState(
                                targetValue = if (isStandardCoverHovered) 1f else 0f,
                                animationSpec = spring(stiffness = Spring.StiffnessHigh),
                            )
                            Box(
                                modifier =
                                    Modifier
                                        .songThumbSize(PlayerState.currentTrack, 52.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .hoverable(standardCoverInteractionSource)
                                        .clickable(
                                            indication = null,
                                            interactionSource = remember { MutableInteractionSource() },
                                        ) { PlayerState.enterExpanded() },
                            ) {
                                AsyncImage(
                                    url = PlayerState.currentArtworkUrl ?: "",
                                    artworkPreview = PlayerState.artworkPreview,
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .desktopPlayerArtwork(PlayerState.currentTrack?.id),
                                    contentScale = if (Settings.shared.cropAlbumArt) ContentScale.Crop else ContentScale.Fit,
                                )
                                Box(
                                    modifier =
                                        Modifier
                                            .fillMaxSize()
                                            .graphicsLayer { alpha = standardCoverOverlayAlpha }
                                            .background(Color.Black.copy(alpha = 0.6f)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        MetrolistIcons.Outlined.KeyboardArrowUp,
                                        contentDescription = stringResource(Res.string.expand),
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.width(8.dp))

                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                val trackMarquee =
                                    rememberTrackMarquee(
                                        PlayerState.currentTrack?.id.orEmpty(),
                                        !UiState.videoFullscreenObscuresPlayer,
                                        10_000L,
                                    )
                                if (PlayerState.isPlaying) {
                                    Text(
                                        stringResource(Res.string.now_spinning),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = colorScheme.primary,
                                        maxLines = 1,
                                    )
                                }
                                Text(
                                    PlayerState.currentTrack?.title ?: stringResource(Res.string.not_playing),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    color = colorScheme.onSurface,
                                    modifier =
                                        Modifier
                                            .wrapContentWidth(Alignment.Start)
                                            .then(trackMarquee)
                                            .clickable(
                                                enabled = PlayerState.currentTrack != null,
                                                indication = null,
                                                interactionSource = remember { MutableInteractionSource() },
                                            ) { openCurrentTrackCollection() },
                                )

                                Row(
                                    modifier =
                                    trackMarquee,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    artists.forEachIndexed { idx, artist ->
                                        Text(
                                            text = artist.displayName,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            modifier =
                                                Modifier.clickable(
                                                    enabled = artist.id != null,
                                                    indication = null,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                ) {
                                                    artist.id?.let { ArtistState.fetchArtistData(it) }
                                                },
                                        )
                                        if (idx < artists.lastIndex) {
                                            Text(
                                                ", ",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = colorScheme.onSurfaceVariant,
                                            )
                                        }
                                    }
                                    PlayerState.currentTrack?.album?.takeIf { it.name.isNotBlank() }?.let { album ->
                                        Text(
                                            if (artists.isEmpty()) album.name else " · ${album.name}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            modifier =
                                                Modifier.clickable(
                                                    indication = null,
                                                    interactionSource = remember { MutableInteractionSource() },
                                                ) { openCurrentTrackCollection() },
                                        )
                                    }
                                    if (PlayerState.currentTrack?.isExplicit == true) {
                                        Spacer(Modifier.width(4.dp))
                                        ExplicitBadge()
                                    }
                                }
                            }
                        }
                    }

                    if (lyricsActive) {
                        if (!isListenTogetherGuest) TransportControls(colorScheme)
                    } else if (swapControls) {
                        if (!isListenTogetherGuest) TransportControls(colorScheme)
                        songInfoSection(Modifier.weight(1f), true)
                    } else {
                        songInfoSection(Modifier.weight(1f), false)
                        if (!isListenTogetherGuest) TransportControls(colorScheme)
                    }

                    if (inlineProgress) StandardPlayerProgress(colorScheme, Modifier.weight(1.6f))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!lyricsActive) {
                            OutlinedButton(
                                onClick = { LyricsState.toggleLyricsDrawer() },
                                shapes = ButtonDefaults.shapes(shape = CircleShape),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = colorScheme.onSurface),
                                border = BorderStroke(1.5.dp, colorScheme.onSurface),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(36.dp),
                            ) {
                                Icon(MetrolistIcons.Rounded.Mic, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(stringResource(Res.string.lyrics), style = MaterialTheme.typography.labelLarge, maxLines = 1)
                            }
                        }
                        IconToggleButton(
                            checked = isLiked,
                            onCheckedChange = { PlayerState.currentTrack?.let { PlayerState.toggleLike(it) } },
                            modifier = Modifier.size(40.dp),
                        ) {
                            Icon(
                                if (isLiked) MetrolistIcons.Default.Favorite else MetrolistIcons.Outlined.FavoriteBorder,
                                contentDescription = stringResource(Res.string.action_like),
                                tint = if (isLiked) colorScheme.tertiary else colorScheme.onSurface,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Box {
                            if (!lyricsActive) {
                                IconButton(
                                    onClick = playerMenu::openAnchored,
                                    modifier = Modifier.size(40.dp).navigationPopupSource(),
                                    shapes = IconButtonDefaults.shapes(),
                                ) {
                                    Icon(
                                        MetrolistIcons.Outlined.MoreVert,
                                        contentDescription = stringResource(Res.string.more),
                                        tint = colorScheme.onSurface,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            PlayerMenuPanel(
                                expanded = playerMenu.expanded,
                                offset = playerMenu.offset,
                                onDismiss = playerMenu::dismiss,
                                onShowAddToPlaylistDialog = {
                                    playerMenu.dismiss()
                                    PlayerState.currentTrack?.let { song ->
                                        PlayerState.showAddToPlaylistSong = song
                                    }
                                },
                                onShowDetailsDialog = {
                                    playerMenu.dismiss()
                                    showDetailsDialog = true
                                },
                                onShowSleepTimerDialog = {
                                    playerMenu.dismiss()
                                    showSleepDialog = true
                                },
                                onToggleQueue = UiState::togglePersistentPlayerDrawer,
                                isQueueActive = UiState.showPersistentPlayerDrawer,
                                onToggleFullscreen = toggleWindowFullscreen,
                                isFullscreen = PlayerState.isFullscreen,
                                extraActions =
                                    listOfNotNull(
                                        PlayerMenuAction(
                                            if (PlayerState.repeatMode == RepeatMode.ONE) {
                                                MetrolistIcons.Rounded.RepeatOne
                                            } else {
                                                MetrolistIcons.Rounded.Repeat
                                            },
                                            stringResource(Res.string.repeat),
                                            stringResource(
                                                when (PlayerState.repeatMode) {
                                                    RepeatMode.OFF -> Res.string.menu_repeat_off
                                                    RepeatMode.ALL -> Res.string.menu_repeat_all
                                                    RepeatMode.ONE -> Res.string.menu_repeat_one
                                                },
                                            ),
                                        ) { PlayerState.cycleRepeatMode() }.takeUnless { isListenTogetherGuest },
                                        PlayerMenuAction(
                                            MetrolistIcons.AutoMirrored.Filled.VolumeUp,
                                            stringResource(Res.string.volume),
                                        ) {
                                            playerMenu.dismiss()
                                            showVolumeDialog = true
                                        },
                                        PlayerMenuAction(
                                            MetrolistIcons.Outlined.Devices,
                                            stringResource(Res.string.device_connect_title),
                                            selected = UiState.showDeviceConnectPanel || deviceConnectState.sessionId != null,
                                        ) {
                                            playerMenu.dismiss()
                                            UiState.toggleDeviceConnectPanel()
                                        },
                                        PlayerMenuAction(
                                            MetrolistIcons.Outlined.Cast,
                                            stringResource(Res.string.cast),
                                            selected = isCasting,
                                        ) {
                                            playerMenu.dismiss()
                                            showCastDialog = true
                                        }.takeIf { !isListenTogetherGuest && Settings.shared.isPlayerCastButtonVisible },
                                        PlayerMenuAction(
                                            MetrolistIcons.Filled.Movie,
                                            stringResource(Res.string.video_viewer),
                                            selected = UiState.showVideoViewer,
                                        ) {
                                            playerMenu.dismiss()
                                            PlayerState.requestVideoMode()
                                        }.takeIf { shouldShowVideoButton() && Settings.shared.showPlayerVideoButton },
                                        PlayerMenuAction(
                                            MetrolistIcons.Filled.PictureInPicture,
                                            stringResource(
                                                if (PlayerState.showMiniplayer) Res.string.close_miniplayer else Res.string.open_miniplayer,
                                            ),
                                        ) {
                                            playerMenu.dismiss()
                                            PlayerState.showMiniplayer = !PlayerState.showMiniplayer
                                        },
                                    ),
                            )
                        }
                    }
                }
            }
        }
    }

    PopupVisibility(visible = showVolumeDialog) {
        AlertDialog(
            onDismissRequest = { showVolumeDialog = false },
            title = { Text(stringResource(Res.string.volume)) },
            text = { Slider(value = PlayerState.volume, onValueChange = PlayerState::setVolumeLevel) },
            confirmButton = {
                TextButton(onClick = { showVolumeDialog = false }, shapes = ButtonDefaults.shapes()) {
                    Text(stringResource(Res.string.done))
                }
            },
        )
    }

    PopupVisibility(visible = showCastDialog) {
        DesktopCastDialog(onDismiss = { showCastDialog = false })
    }

    PopupVisibility(visible = showSleepDialog) {
        SleepTimerDialog(onDismiss = { showSleepDialog = false })
    }

    PopupVisibility(visible = showDetailsDialog) {
        MediaDetailsDialog(
            song = PlayerState.currentTrack,
            onDismiss = { showDetailsDialog = false },
        )
    }
}

@Composable
private fun TransportControls(colorScheme: ColorScheme) {
    val onSkipPrevious = if (PlayerState.canSkipPrevious) ({ PlayerState.skipPrevious() }) else null
    val shuffleState = stringResource(if (PlayerState.shuffleEnabled) Res.string.menu_shuffle_on else Res.string.menu_shuffle_off)
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
            onClick = { PlayerState.toggleShuffle() },
            modifier = Modifier.size(40.dp).semantics { stateDescription = shuffleState },
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(
                MetrolistIcons.Rounded.Shuffle,
                contentDescription = stringResource(Res.string.shuffle),
                tint = if (PlayerState.shuffleEnabled) colorScheme.primary else colorScheme.onSurface,
                modifier = Modifier.size(20.dp),
            )
        }
        if (Settings.shared.playerType == PlayerType.VINTAGE || Settings.shared.playerType == PlayerType.CLASSIC) {
            VintagePlayerControls(
                text =
                    VintagePlayerControlsText(
                        previous = stringResource(Res.string.previous),
                        play = stringResource(Res.string.play),
                        pause = stringResource(Res.string.pause),
                        next = stringResource(Res.string.next),
                    ),
                isPlaying = PlayerState.isPlaying,
                isLoading = PlayerState.isPlaybackLoading,
                onSkipPrevious = onSkipPrevious,
                onTogglePlay = { PlayerState.togglePlay() },
                onSkipNext = { PlayerState.skipNext() },
                sideButtonColor = colorScheme.onSurface,
                buttonSize = 52.dp,
                playButtonSize = 56.dp,
                iconSize = 40.dp,
                playIconSize = 46.dp,
                spacing = 12.dp,
                modifier = Modifier.widthIn(max = 260.dp),
            )
            return@Row
        }
        IconButton(
            onClick = { onSkipPrevious?.invoke() },
            enabled = onSkipPrevious != null,
            modifier = Modifier.size(40.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(MetrolistIcons.Rounded.SkipPrevious, stringResource(Res.string.previous), modifier = Modifier.size(24.dp))
        }
        FilledIconButton(
            onClick = { PlayerState.togglePlay() },
            modifier = Modifier.padding(horizontal = 4.dp).size(48.dp),
            shapes =
                IconButtonDefaults.shapes(
                    shape = if (Settings.shared.useRoundedRectPlayButton) RoundedCornerShape(16.dp) else CircleShape,
                ),
        ) {
            if (PlayerState.isPlaybackLoading) {
                val loadingText = stringResource(Res.string.loading)
                LoadingIndicator(
                    modifier = Modifier.size(24.dp).semantics { contentDescription = loadingText },
                    color = colorScheme.onPrimary,
                )
            } else {
                Icon(
                    if (PlayerState.isPlaying) MetrolistIcons.Rounded.Pause else MetrolistIcons.Rounded.PlayArrow,
                    contentDescription = stringResource(if (PlayerState.isPlaying) Res.string.pause else Res.string.play),
                    modifier = Modifier.size(26.dp),
                )
            }
        }
        IconButton(
            onClick = { PlayerState.skipNext() },
            modifier = Modifier.size(40.dp),
            shapes = IconButtonDefaults.shapes(),
        ) {
            Icon(MetrolistIcons.Rounded.SkipNext, stringResource(Res.string.next), modifier = Modifier.size(24.dp))
        }
    }
}

internal fun shouldShowVideoButton(): Boolean {
    val track = PlayerState.currentTrack
    if (PlayerState.isListenTogetherGuest()) return false
    if (Settings.shared.hideVideoSongs || !Settings.shared.musicVideoPlaybackEnabled) return false
    if (track == null) return false
    if (track.id.startsWith("local_")) return false
    return true
}

@Composable
internal fun MediaDetailsDialog(
    song: SongItem?,
    onDismiss: () -> Unit,
) {
    val playbackResource by PlayerState.player.currentPlaybackResource.collectAsState()
    val stream = playbackResource?.takeIf { it.videoId == song?.id }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(Res.string.media_details),
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            SongDetailsContent(
                song = song,
                database = remember { GlobalContext.get().get<MusicDatabase>() },
                playbackResource = stream,
                volume = PlayerState.volume,
                modifier = Modifier.heightIn(max = 400.dp),
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss, shapes = ButtonDefaults.shapes()) {
                Text(stringResource(Res.string.close))
            }
        },
    )
}
