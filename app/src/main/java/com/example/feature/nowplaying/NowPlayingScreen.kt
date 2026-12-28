package com.example.feature.nowplaying

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Lyrics
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.NightlightRound
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.audio.PlaybackUiState
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.ArtworkImage
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.LumaMusicBar
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteReactiveButton
import com.example.core.designsystem.MusicBarStyle
import com.example.core.designsystem.NowPlayingLayout
import com.example.data.model.PlaybackSettings
import com.example.data.model.RepeatMode as LumaRepeatMode
import com.example.data.model.Track
import com.example.data.model.formatDurationShort
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary
import com.example.ui.theme.fontFamilyForText
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NowPlayingScreen(
    playback: PlaybackUiState,
    playbackSettings: PlaybackSettings,
    sleepRemainingMs: Long?,
    sleepEndOfTrack: Boolean,
    artworkBitmap: Bitmap?,
    quickInsight: String?,
    onDismiss: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onSeekFraction: (Float) -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeat: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onOpenLyrics: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenGlassLab: () -> Unit,
    onOpenAiCoverArt: () -> Unit,
    onOpenDrivingMode: () -> Unit,
    onEditTags: (Track) -> Unit,
    onChangeMusicBarStyle: (MusicBarStyle) -> Unit,
    onChangeLayout: (NowPlayingLayout) -> Unit,
    onChangeSpeed: (Float) -> Unit,
    onToggleAbLoop: () -> Unit,
    onRequestQuickInsight: (Track) -> Unit
) {
    val track = playback.currentTrack ?: return
    val config = LocalGlassLabConfig.current

    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedDragY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(dampingRatio = 0.85f, stiffness = 420f),
        label = "npDragDismiss"
    )
    var showMenu by remember { mutableStateOf(false) }
    var showBarPickerSheet by remember { mutableStateOf(false) }
    var showSpeedPanel by remember { mutableStateOf(false) }

    val vinylTransition = rememberInfiniteTransition(label = "vinylSpin")
    val vinylAngle by vinylTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14_000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinylAngle"
    )

    BackHandler(onBack = onDismiss)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .offset { IntOffset(0, animatedDragY.roundToInt().coerceAtLeast(0)) }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragEnd = {
                        if (dragOffsetY > 220f) {
                            onDismiss()
                        }
                        dragOffsetY = 0f
                    },
                    onDragCancel = { dragOffsetY = 0f }
                ) { _, dragAmount ->
                    dragOffsetY = (dragOffsetY + dragAmount).coerceAtLeast(0f)
                }
            }
    ) {
        AmbientTintBackground(
            tintColor = track.ambientColor,
            secondaryTint = track.secondaryAmbientColor
        ) {
            if (config.nowPlayingLayout == NowPlayingLayout.FULL_BLEED) {
                ArtworkImage(
                    drawableRes = track.artworkRes,
                    artworkUri = track.artworkUri,
                    artworkBitmap = artworkBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.32f)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.35f),
                                    Color(0xFF0B0D12).copy(alpha = 0.85f),
                                    Color(0xFF0B0D12)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 22.dp, vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("np_dismiss_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_close),
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Text(
                        text = "Playing from ${playback.queueSourceName}",
                        style = MaterialTheme.typography.bodySmall,
                        color = LumaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                    Box {
                        IconButton(
                            onClick = { showMenu = true },
                            modifier = Modifier.testTag("np_more_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.MoreVert,
                                contentDescription = stringResource(R.string.cd_more),
                                tint = LumaTextPrimary
                            )
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false },
                            containerColor = Color(0xFF1A1F2A)
                        ) {
                            DropdownMenuItem(
                                text = { Text("Music bar style (${config.musicBarStyle.displayName})", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    showBarPickerSheet = true
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Switch layout (${config.nowPlayingLayout.displayName})", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    val next = NowPlayingLayout.entries[(config.nowPlayingLayout.ordinal + 1) % NowPlayingLayout.entries.size]
                                    onChangeLayout(next)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Generate AI cover art", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    onOpenAiCoverArt()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Quick mood insight (Flash-Lite)", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    onRequestQuickInsight(track)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Edit track tags", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    onEditTags(track)
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Driving mode", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    onOpenDrivingMode()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Glass Lab", color = LumaTextPrimary) },
                                onClick = {
                                    showMenu = false
                                    onOpenGlassLab()
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(10.dp))

                // Artwork area adapting across the 5 Now Playing layout styles
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    when (config.nowPlayingLayout) {
                        NowPlayingLayout.SPINNING_VINYL -> {
                            Box(
                                modifier = Modifier
                                    .size(276.dp)
                                    .rotate(if (playback.isPlaying) vinylAngle else 0f)
                                    .clip(CircleShape)
                                    .background(Color(0xFF10131A))
                                    .border(1.dp, Color.White.copy(alpha = 0.16f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                ArtworkImage(
                                    drawableRes = track.artworkRes,
                                    artworkUri = track.artworkUri,
                                    artworkBitmap = artworkBitmap,
                                    contentDescription = stringResource(R.string.cd_album_art),
                                    modifier = Modifier
                                        .size(164.dp)
                                        .clip(CircleShape)
                                )
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFF0B0D12))
                                        .border(1.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                                )
                            }
                        }
                        NowPlayingLayout.MINIMALIST_CARD -> {
                            MatteGlassSurface(
                                modifier = Modifier
                                    .fillMaxWidth(0.84f)
                                    .aspectRatio(1f),
                                shape = RoundedCornerShape(config.resolveCornerDp(18.dp, 28.dp))
                            ) {
                                ArtworkImage(
                                    drawableRes = track.artworkRes,
                                    artworkUri = track.artworkUri,
                                    artworkBitmap = artworkBitmap,
                                    contentDescription = stringResource(R.string.cd_album_art),
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(14.dp)
                                        .clip(RoundedCornerShape(config.resolveCornerDp(12.dp, 20.dp)))
                                )
                            }
                        }
                        NowPlayingLayout.COMPACT_STUDIO -> {
                            ArtworkImage(
                                drawableRes = track.artworkRes,
                                artworkUri = track.artworkUri,
                                artworkBitmap = artworkBitmap,
                                contentDescription = stringResource(R.string.cd_album_art),
                                modifier = Modifier
                                    .size(216.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                            )
                        }
                        else -> {
                            ArtworkImage(
                                drawableRes = track.artworkRes,
                                artworkUri = track.artworkUri,
                                artworkBitmap = artworkBitmap,
                                contentDescription = stringResource(R.string.cd_album_art),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(config.resolveCornerDp(16.dp, 26.dp)))
                                    .border(
                                        0.9.dp,
                                        Color.White.copy(alpha = 0.14f),
                                        RoundedCornerShape(config.resolveCornerDp(16.dp, 26.dp))
                                    )
                            )
                        }
                    }
                }

                // Optional Quick AI Insight Banner (Flash-Lite)
                AnimatedVisibility(visible = !quickInsight.isNullOrBlank()) {
                    MatteGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.AutoAwesome, null, tint = config.activeAccent, modifier = Modifier.size(16.dp))
                            Text(
                                text = quickInsight.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = LumaTextPrimary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Track title + artist + Favorite button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = fontFamilyForText(track.title, config.fontPairing.family)
                            ),
                            color = LumaTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = track.artist,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                fontFamily = fontFamilyForText(track.artist, config.fontPairing.family)
                            ),
                            color = LumaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { onToggleFavorite(track.id) },
                        modifier = Modifier.testTag("np_favorite_button")
                    ) {
                        Icon(
                            imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = stringResource(R.string.cd_favorite),
                            tint = if (track.isFavorite) config.activeAccent else LumaTextPrimary,
                            modifier = Modifier.size(25.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Customizable 6-style Music Bar scrubber (long-press switches style!)
                LumaMusicBar(
                    progress = playback.progress,
                    isPlaying = playback.isPlaying,
                    onSeek = onSeekFraction,
                    style = config.musicBarStyle,
                    waveformAmplitudes = playback.waveformBars,
                    onLongPressStylePicker = { showBarPickerSheet = true },
                    modifier = Modifier.testTag("np_music_bar")
                )

                Spacer(Modifier.height(4.dp))

                // Timestamps + Hi-Res Codec Pill
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = formatDurationShort(playback.positionMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = LumaTextSecondary
                    )
                    Text(
                        text = track.codecBadgeText,
                        style = MaterialTheme.typography.labelMedium,
                        color = LumaTextMuted,
                        modifier = Modifier.clickable { showBarPickerSheet = true }
                    )
                    Text(
                        text = formatDurationShort(playback.durationMs),
                        style = MaterialTheme.typography.labelMedium,
                        color = LumaTextSecondary
                    )
                }

                Spacer(Modifier.height(18.dp))

                // Main transport controls matching mockup
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(
                        onClick = onToggleShuffle,
                        modifier = Modifier.testTag("np_shuffle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shuffle,
                            contentDescription = stringResource(R.string.cd_shuffle),
                            tint = if (playback.shuffleEnabled) config.activeAccent else LumaTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    IconButton(
                        onClick = onPrevious,
                        modifier = Modifier.testTag("np_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous),
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(config.activeAccent)
                            .testTag("np_play_pause_button")
                            .clickable(onClick = onPlayPause),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                            contentDescription = stringResource(R.string.cd_play_pause),
                            tint = Color(0xFF0B0D12),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    IconButton(
                        onClick = onNext,
                        modifier = Modifier.testTag("np_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_next),
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    IconButton(
                        onClick = onCycleRepeat,
                        modifier = Modifier.testTag("np_repeat_button")
                    ) {
                        Icon(
                            imageVector = if (playback.repeatMode == LumaRepeatMode.ONE) Icons.Rounded.RepeatOne else Icons.Rounded.Repeat,
                            contentDescription = stringResource(R.string.cd_repeat),
                            tint = if (playback.repeatMode != LumaRepeatMode.OFF) config.activeAccent else LumaTextSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Spacer(Modifier.height(14.dp))

                // Expandable Speed & A-B Loop inline bar
                AnimatedVisibility(
                    visible = showSpeedPanel,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    MatteGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { spd ->
                                val active = kotlin.math.abs(playbackSettings.playbackSpeed - spd) < 0.05f
                                Text(
                                    text = "${spd}x",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (active) Color(0xFF0B0D12) else LumaTextPrimary,
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (active) config.activeAccent else Color.Transparent)
                                        .clickable { onChangeSpeed(spd) }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            val abText = when {
                                playback.abLoopStartMs == null -> "A-B"
                                playback.abLoopEndMs == null -> "A•"
                                else -> "A-B✓"
                            }
                            Text(
                                text = abText,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (playback.abLoopStartMs != null) config.activeAccent else LumaTextSecondary,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable(onClick = onToggleAbLoop)
                                    .padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Bottom Matte Quick Action Bar (Lyrics, Queue, Sleep, Sound, Speed)
                MatteGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(config.resolveCornerDp(16.dp, 24.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QuickActionItem(
                            icon = Icons.Rounded.Lyrics,
                            label = "Lyrics",
                            onClick = onOpenLyrics,
                            modifier = Modifier.testTag("np_action_lyrics")
                        )
                        QuickActionItem(
                            icon = Icons.Rounded.QueueMusic,
                            label = "Queue",
                            onClick = onOpenQueue,
                            modifier = Modifier.testTag("np_action_queue")
                        )
                        QuickActionItem(
                            icon = Icons.Rounded.NightlightRound,
                            label = when {
                                sleepEndOfTrack -> "End"
                                sleepRemainingMs != null -> "${(sleepRemainingMs / 60_000L) + 1}m"
                                else -> "Sleep"
                            },
                            active = sleepRemainingMs != null || sleepEndOfTrack,
                            onClick = onOpenSleepTimer,
                            modifier = Modifier.testTag("np_action_sleep")
                        )
                        QuickActionItem(
                            icon = Icons.Rounded.GraphicEq,
                            label = "Sound",
                            onClick = onOpenEqualizer,
                            modifier = Modifier.testTag("np_action_sound")
                        )
                        QuickActionItem(
                            icon = Icons.Rounded.Speed,
                            label = "${playbackSettings.playbackSpeed}x",
                            active = showSpeedPanel || kotlin.math.abs(playbackSettings.playbackSpeed - 1f) > 0.05f,
                            onClick = { showSpeedPanel = !showSpeedPanel },
                            modifier = Modifier.testTag("np_action_speed")
                        )
                    }
                }
            }
        }
    }

    if (showBarPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showBarPickerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Color(0xFF151922)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp)
                    .windowInsetsPadding(WindowInsets.navigationBars),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Music bar style",
                    style = MaterialTheme.typography.titleLarge,
                    color = LumaTextPrimary
                )
                MusicBarStyle.entries.forEach { style ->
                    val selected = style == config.musicBarStyle
                    MatteGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onChangeMusicBarStyle(style)
                                showBarPickerSheet = false
                            },
                        isActive = selected,
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Text(
                                text = style.displayName,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) config.activeAccent else LumaTextSecondary,
                                modifier = Modifier.width(72.dp)
                            )
                            LumaMusicBar(
                                progress = 0.58f,
                                isPlaying = playback.isPlaying,
                                onSeek = {},
                                style = style,
                                interactive = false,
                                modifier = Modifier.weight(1f).height(26.dp)
                            )
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }
    }
}

@Composable
private fun QuickActionItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = false
) {
    val tint = if (active) LocalGlassLabConfig.current.activeAccent else LumaTextSecondary
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(20.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = tint, maxLines = 1)
    }
}
