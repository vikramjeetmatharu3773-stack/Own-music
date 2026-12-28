package com.example.feature.lyrics

import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.core.audio.PlaybackUiState
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.ArtworkImage
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteReactiveButton
import com.example.core.lyrics.LrcParser
import com.example.data.model.Track
import com.example.data.model.formatDurationShort
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary
import com.example.ui.theme.fontFamilyForText

@Composable
fun SyncedLyricsScreen(
    playback: PlaybackUiState,
    artworkBitmap: Bitmap?,
    onDismiss: () -> Unit,
    onSeekToMs: (Long) -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSaveLyrics: (String, String) -> Unit,
    onAdjustOffset: (String, Long) -> Unit
) {
    val track: Track = playback.currentTrack ?: return
    val config = LocalGlassLabConfig.current
    val lines = remember(track.lrcContent) { LrcParser.parse(track.lrcContent) }
    val activeIdx = remember(lines, playback.positionMs, track.lyricOffsetMs) {
        LrcParser.activeLineIndex(lines, playback.positionMs, track.lyricOffsetMs)
    }
    val listState = rememberLazyListState()
    var showEditor by remember { mutableStateOf(false) }
    var draftLyrics by remember(track.id) { mutableStateOf(track.lrcContent) }

    LaunchedEffect(activeIdx) {
        if (activeIdx >= 0 && lines.isNotEmpty()) {
            listState.animateScrollToItem(index = (activeIdx - 2).coerceAtLeast(0))
        }
    }

    BackHandler(onBack = onDismiss)

    AmbientTintBackground(
        tintColor = track.ambientColor,
        secondaryTint = track.secondaryAmbientColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 10.dp)
        ) {
            // Top bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("lyrics_dismiss_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.KeyboardArrowDown,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = LumaTextPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
                Text(
                    text = "Synced lyrics",
                    style = MaterialTheme.typography.titleSmall,
                    color = LumaTextSecondary,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
                IconButton(
                    onClick = {
                        draftLyrics = track.lrcContent
                        showEditor = true
                    },
                    modifier = Modifier.testTag("lyrics_edit_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit lyrics",
                        tint = LumaTextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))

            // Track mini header matching mockup
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ArtworkImage(
                    drawableRes = track.artworkRes,
                    artworkUri = track.artworkUri,
                    artworkBitmap = artworkBitmap,
                    contentDescription = stringResource(R.string.cd_album_art),
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = fontFamilyForText(track.title, config.fontPairing.family)
                        ),
                        color = LumaTextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = LumaTextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = { onToggleFavorite(track.id) }) {
                    Icon(
                        imageVector = if (track.isFavorite) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (track.isFavorite) config.activeAccent else LumaTextPrimary
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Timing Offset control row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MatteReactiveButton(
                    onClick = { onAdjustOffset(track.id, -500L) },
                    horizontalPadding = 12.dp,
                    verticalPadding = 6.dp
                ) {
                    Text("-0.5s", style = MaterialTheme.typography.labelMedium, color = LumaTextPrimary)
                }
                Text(
                    text = String.format("Offset %+.1fs", track.lyricOffsetMs / 1000f),
                    style = MaterialTheme.typography.labelMedium,
                    color = LumaTextMuted
                )
                MatteReactiveButton(
                    onClick = { onAdjustOffset(track.id, 500L) },
                    horizontalPadding = 12.dp,
                    verticalPadding = 6.dp
                ) {
                    Text("+0.5s", style = MaterialTheme.typography.labelMedium, color = LumaTextPrimary)
                }
            }

            Spacer(Modifier.height(10.dp))

            // Synced Lyrics scroll view
            if (lines.isEmpty()) {
                Box(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No synced lyrics yet. Tap Edit to paste .lrc lines.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = LumaTextSecondary
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(vertical = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    itemsIndexed(lines, key = { idx, line -> "${idx}_${line.timestampMs}" }) { index, line ->
                        val isActive = index == activeIdx
                        val textColor by animateColorAsState(
                            targetValue = if (isActive) LumaTextPrimary else LumaTextSecondary.copy(alpha = 0.42f),
                            animationSpec = tween(260),
                            label = "lyricColor"
                        )
                        Text(
                            text = line.text,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = fontFamilyForText(line.text, config.fontPairing.family),
                                fontSize = if (isActive) 24.sp else 20.sp,
                                lineHeight = if (isActive) 33.sp else 28.sp,
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSeekToMs(line.timestampMs) }
                                .padding(vertical = 2.dp)
                        )
                    }
                }
            }

            // Compact bottom transport bar matching mockup
            MatteGlassSurface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(config.resolveCornerDp(14.dp, 22.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = onPrevious) {
                        Icon(Icons.Rounded.SkipPrevious, stringResource(R.string.cd_previous), tint = LumaTextPrimary)
                    }
                    Text(
                        text = "${formatDurationShort(playback.positionMs)} / ${formatDurationShort(playback.durationMs)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = LumaTextPrimary
                    )
                    Row {
                        IconButton(onClick = onPlayPause) {
                            Icon(
                                imageVector = if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                contentDescription = stringResource(R.string.cd_play_pause),
                                tint = LumaTextPrimary
                            )
                        }
                        IconButton(onClick = onNext) {
                            Icon(Icons.Rounded.SkipNext, stringResource(R.string.cd_next), tint = LumaTextPrimary)
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = Color(0xFF151922),
            title = { Text("Edit LRC lyrics", color = LumaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = draftLyrics,
                    onValueChange = { draftLyrics = it },
                    minLines = 6,
                    maxLines = 10,
                    placeholder = { Text("[00:00.00]First lyric line...", color = LumaTextMuted) }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onSaveLyrics(track.id, draftLyrics)
                        showEditor = false
                    }
                ) {
                    Text("Save", color = config.activeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditor = false }) {
                    Text("Cancel", color = LumaTextSecondary)
                }
            }
        )
    }
}
