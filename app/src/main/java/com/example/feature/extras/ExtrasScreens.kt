package com.example.feature.extras

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.audio.PlaybackUiState
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.ArtworkImage
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteReactiveButton
import com.example.core.designsystem.MatteSlider
import com.example.data.model.ListeningStats
import com.example.data.model.PlaybackSettings
import com.example.data.model.Track
import com.example.data.model.formatDurationShort
import com.example.feature.home.TrackListRow
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

@Composable
fun SearchOverlayScreen(
    tracks: List<Track>,
    currentTrackId: String?,
    onDismiss: () -> Unit,
    onPlayTrack: (Track, List<Track>, String) -> Unit,
    onAddToQueue: (Track) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onEditTags: (Track) -> Unit
) {
    val config = LocalGlassLabConfig.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(tracks, query) {
        if (query.isBlank()) tracks
        else tracks.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.artist.contains(query, ignoreCase = true) ||
                it.album.contains(query, ignoreCase = true) ||
                it.folderName.contains(query, ignoreCase = true)
        }
    }

    BackHandler(onBack = onDismiss)

    AmbientTintBackground(tintColor = Color(0xFF2B3548), secondaryTint = Color(0xFF151922)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.cd_close), tint = LumaTextPrimary)
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Songs, artists, folders...", color = LumaTextMuted) },
                    leadingIcon = { Icon(Icons.Rounded.Search, null, tint = LumaTextSecondary) },
                    singleLine = true,
                    shape = CircleShape,
                    modifier = Modifier.weight(1f).testTag("search_input")
                )
            }
            Spacer(Modifier.height(12.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(filtered, key = { "srch_${it.id}" }) { track ->
                    TrackListRow(
                        track = track,
                        isActive = track.id == currentTrackId,
                        artworkBitmap = null,
                        showCodecBadge = config.showCodecBadges,
                        onClick = {
                            onPlayTrack(track, filtered, "Search")
                            onDismiss()
                        },
                        onAddToQueue = { onAddToQueue(track) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onEditTags = { onEditTags(track) }
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: PlaybackSettings,
    onDismiss: () -> Unit,
    onUpdateSettings: ((PlaybackSettings) -> PlaybackSettings) -> Unit,
    onRescanLibrary: () -> Unit,
    onOpenGlassLab: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenStats: () -> Unit,
    onOpenDrivingMode: () -> Unit,
    onBuildBackupJson: () -> String
) {
    val config = LocalGlassLabConfig.current
    var showBackup by remember { mutableStateOf(false) }

    BackHandler(onBack = onDismiss)

    AmbientTintBackground(tintColor = Color(0xFF2D3340), secondaryTint = Color(0xFF151922)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.cd_close), tint = LumaTextPrimary)
                    }
                    Text("Settings", style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Spacer(Modifier.width(48.dp))
                }
            }
            item {
                MatteGlassSurface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(config.resolveCornerDp())) {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Audio Engine", style = MaterialTheme.typography.titleSmall, color = LumaTextSecondary)
                        SettingSwitchRow("Gapless playback", settings.gaplessPlayback) { v ->
                            onUpdateSettings { it.copy(gaplessPlayback = v) }
                        }
                        SettingSwitchRow("Skip silence", settings.skipSilence) { v ->
                            onUpdateSettings { it.copy(skipSilence = v) }
                        }
                        SettingSwitchRow("Auto-pause on disconnect", settings.autoPauseDisconnect) { v ->
                            onUpdateSettings { it.copy(autoPauseDisconnect = v) }
                        }
                        Column {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("Crossfade", style = MaterialTheme.typography.bodyMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f))
                                Text("${settings.crossfadeSeconds}s", style = MaterialTheme.typography.labelLarge, color = LumaTextSecondary)
                            }
                            MatteSlider(
                                value = settings.crossfadeSeconds / 12f,
                                onValueChange = { v -> onUpdateSettings { it.copy(crossfadeSeconds = (v * 12).toInt()) } }
                            )
                        }
                        Column {
                            Row(modifier = Modifier.fillMaxWidth()) {
                                Text("Ignore short clips", style = MaterialTheme.typography.bodyMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f))
                                Text("< ${settings.ignoreShortClipsSeconds}s", style = MaterialTheme.typography.labelLarge, color = LumaTextSecondary)
                            }
                            MatteSlider(
                                value = settings.ignoreShortClipsSeconds / 120f,
                                onValueChange = { v -> onUpdateSettings { it.copy(ignoreShortClipsSeconds = (v * 120).toInt()) } }
                            )
                        }
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MatteReactiveButton(onClick = onOpenGlassLab, modifier = Modifier.weight(1f)) {
                        Text("Glass Lab", color = LumaTextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    MatteReactiveButton(onClick = onOpenEqualizer, modifier = Modifier.weight(1f)) {
                        Text("Equalizer", color = LumaTextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MatteReactiveButton(onClick = onOpenStats, modifier = Modifier.weight(1f)) {
                        Text("Stats", color = LumaTextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    MatteReactiveButton(onClick = onOpenDrivingMode, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Rounded.DirectionsCar, null, tint = LumaTextPrimary, modifier = Modifier.size(16.dp))
                        Text("Drive", color = LumaTextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MatteReactiveButton(onClick = onRescanLibrary, modifier = Modifier.weight(1f), isActive = true) {
                        Text("Rescan library", color = LumaTextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                    MatteReactiveButton(onClick = { showBackup = true }, modifier = Modifier.weight(1f)) {
                        Text("Backup JSON", color = LumaTextPrimary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }

    if (showBackup) {
        AlertDialog(
            onDismissRequest = { showBackup = false },
            containerColor = Color(0xFF151922),
            title = { Text("Local backup JSON", color = LumaTextPrimary) },
            text = { Text(onBuildBackupJson(), style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary) },
            confirmButton = {
                TextButton(onClick = { showBackup = false }) { Text("Close", color = config.activeAccent) }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    val config = LocalGlassLabConfig.current
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF0B0D12), checkedTrackColor = config.activeAccent)
        )
    }
}

@Composable
fun ListeningStatsScreen(
    stats: ListeningStats,
    onDismiss: () -> Unit
) {
    val config = LocalGlassLabConfig.current
    BackHandler(onBack = onDismiss)

    AmbientTintBackground(tintColor = Color(0xFF283A4E), secondaryTint = Color(0xFF151922)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Rounded.KeyboardArrowDown, stringResource(R.string.cd_close), tint = LumaTextPrimary)
                    }
                    Text("Listening stats", style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                    Spacer(Modifier.width(48.dp))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Total plays", "${stats.totalPlays}", Modifier.weight(1f))
                    StatTile("Minutes", "${stats.totalMinutes}", Modifier.weight(1f))
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatTile("Favorites", "${stats.favoriteCount}", Modifier.weight(1f))
                    StatTile("Hi-Res tracks", "${stats.hiResCount}", Modifier.weight(1f))
                }
            }
            item {
                Text("Most played", style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary)
            }
            items(stats.topTracks, key = { "stat_${it.id}" }) { track ->
                MatteGlassSurface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(config.resolveCornerDp())) {
                    Row(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(track.title, style = MaterialTheme.typography.titleSmall, color = LumaTextPrimary)
                            Text(track.artist, style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary)
                        }
                        Text("${track.playCount} plays", style = MaterialTheme.typography.labelLarge, color = config.activeAccent)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatTile(label: String, value: String, modifier: Modifier = Modifier) {
    MatteGlassSurface(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = LumaTextPrimary)
            Text(label, style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary)
        }
    }
}

@Composable
fun DrivingModeScreen(
    playback: PlaybackUiState,
    onDismiss: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val track = playback.currentTrack ?: return
    val config = LocalGlassLabConfig.current
    BackHandler(onBack = onDismiss)

    AmbientTintBackground(tintColor = track.ambientColor, secondaryTint = Color.Black) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Driving Mode", style = MaterialTheme.typography.titleMedium, color = LumaTextSecondary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, stringResource(R.string.cd_close), tint = LumaTextPrimary, modifier = Modifier.size(28.dp))
                }
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                ArtworkImage(
                    drawableRes = track.artworkRes,
                    contentDescription = stringResource(R.string.cd_album_art),
                    modifier = Modifier.size(160.dp).clip(RoundedCornerShape(24.dp))
                )
                Text(track.title, style = MaterialTheme.typography.displaySmall, color = LumaTextPrimary, textAlign = TextAlign.Center, maxLines = 2)
                Text(track.artist, style = MaterialTheme.typography.titleLarge, color = LumaTextSecondary)
                Text("${formatDurationShort(playback.positionMs)} / ${formatDurationShort(playback.durationMs)}", style = MaterialTheme.typography.titleMedium, color = LumaTextMuted)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).clickable(onClick = onPrevious),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipPrevious, stringResource(R.string.cd_previous), tint = LumaTextPrimary, modifier = Modifier.size(40.dp)) }
                Box(
                    modifier = Modifier.size(104.dp).clip(CircleShape).background(config.activeAccent).clickable(onClick = onPlayPause),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        if (playback.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        stringResource(R.string.cd_play_pause),
                        tint = Color(0xFF0B0D12),
                        modifier = Modifier.size(54.dp)
                    )
                }
                Box(
                    modifier = Modifier.size(80.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.12f)).clickable(onClick = onNext),
                    contentAlignment = Alignment.Center
                ) { Icon(Icons.Rounded.SkipNext, stringResource(R.string.cd_next), tint = LumaTextPrimary, modifier = Modifier.size(40.dp)) }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QueueBottomSheet(
    playback: PlaybackUiState,
    onDismiss: () -> Unit,
    onSelectIndex: (Int) -> Unit,
    onMoveItem: (Int, Int) -> Unit,
    onRemoveIndex: (Int) -> Unit
) {
    val config = LocalGlassLabConfig.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color(0xFF151922)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 8.dp)
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            Text("Up next · ${playback.queue.size} tracks", style = MaterialTheme.typography.titleLarge, color = LumaTextPrimary)
            Spacer(Modifier.height(10.dp))
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                itemsIndexed(playback.queue, key = { idx, t -> "q_${idx}_${t.id}" }) { idx, track ->
                    val current = idx == playback.queueIndex
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (current) Color.White.copy(alpha = 0.10f) else Color.Transparent)
                            .clickable { onSelectIndex(idx) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                track.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (current) config.activeAccent else LumaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(track.artist, style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary, maxLines = 1)
                        }
                        if (idx > 0) {
                            IconButton(onClick = { onMoveItem(idx, idx - 1) }) {
                                Icon(Icons.Rounded.ArrowUpward, "Move up", tint = LumaTextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (idx < playback.queue.lastIndex) {
                            IconButton(onClick = { onMoveItem(idx, idx + 1) }) {
                                Icon(Icons.Rounded.ArrowDownward, "Move down", tint = LumaTextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                        if (playback.queue.size > 1) {
                            IconButton(onClick = { onRemoveIndex(idx) }) {
                                Icon(Icons.Rounded.Close, "Remove", tint = LumaTextMuted, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SleepTimerDialog(
    remainingMs: Long?,
    endOfTrack: Boolean,
    onDismiss: () -> Unit,
    onStartMinutes: (Int) -> Unit,
    onEndOfTrack: () -> Unit,
    onCancelTimer: () -> Unit
) {
    val config = LocalGlassLabConfig.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151922),
        title = { Text("Sleep timer", color = LumaTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = when {
                        endOfTrack -> "Stops after current track"
                        remainingMs != null -> "Fading out in ${formatDurationShort(remainingMs)}"
                        else -> "Smooth 10-second volume fade-out"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = LumaTextSecondary
                )
                listOf(10, 20, 30, 45, 60).forEach { mins ->
                    MatteGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onStartMinutes(mins)
                                onDismiss()
                            },
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("$mins minutes", color = LumaTextPrimary, modifier = Modifier.fillMaxWidth().padding(12.dp))
                    }
                }
                MatteGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            onEndOfTrack()
                            onDismiss()
                        },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("End of track", color = LumaTextPrimary, modifier = Modifier.fillMaxWidth().padding(12.dp))
                }
            }
        },
        confirmButton = {
            if (remainingMs != null || endOfTrack) {
                TextButton(onClick = { onCancelTimer(); onDismiss() }) {
                    Text("Turn off", color = config.activeAccent)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = LumaTextSecondary) }
        }
    )
}

@Composable
fun TagEditorDialog(
    track: Track,
    onDismiss: () -> Unit,
    onSave: (title: String, artist: String, album: String, genre: String, year: Int) -> Unit
) {
    val config = LocalGlassLabConfig.current
    var title by remember(track.id) { mutableStateOf(track.title) }
    var artist by remember(track.id) { mutableStateOf(track.artist) }
    var album by remember(track.id) { mutableStateOf(track.album) }
    var genre by remember(track.id) { mutableStateOf(track.genre) }
    var yearText by remember(track.id) { mutableStateOf(track.albumYear.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF151922),
        title = { Text("Edit track tags", color = LumaTextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") }, singleLine = true)
                OutlinedTextField(value = artist, onValueChange = { artist = it }, label = { Text("Artist") }, singleLine = true)
                OutlinedTextField(value = album, onValueChange = { album = it }, label = { Text("Album") }, singleLine = true)
                OutlinedTextField(value = genre, onValueChange = { genre = it }, label = { Text("Genre") }, singleLine = true)
                OutlinedTextField(value = yearText, onValueChange = { yearText = it }, label = { Text("Year") }, singleLine = true)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                onSave(title, artist, album, genre, yearText.toIntOrNull() ?: track.albumYear)
                onDismiss()
            }) { Text("Save", color = config.activeAccent) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = LumaTextSecondary) }
        }
    )
}
