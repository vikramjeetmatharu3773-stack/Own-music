package com.example.feature.home

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.ArtworkImage
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteIconButton
import com.example.core.designsystem.MatteReactiveButton
import com.example.data.model.Album
import com.example.data.model.Track
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary
import com.example.ui.theme.fontFamilyForText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val HOME_FILTERS = listOf("For you", "Chill", "Punjabi", "Focus")

@Composable
fun HomeScreen(
    tracks: List<Track>,
    albums: List<Album>,
    currentTrack: Track?,
    activeFilter: String,
    generatedBitmaps: Map<String, Bitmap>,
    hasAudioPermission: Boolean,
    isScanning: Boolean,
    onSelectFilter: (String) -> Unit,
    onPlayTrack: (Track, List<Track>, String) -> Unit,
    onOpenAlbum: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenGlassLab: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenAiStudio: () -> Unit,
    onOpenSettings: () -> Unit,
    onRequestScanPermission: () -> Unit,
    onAddToQueue: (Track) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onEditTags: (Track) -> Unit
) {
    val config = LocalGlassLabConfig.current
    val dayLabel = remember {
        SimpleDateFormat("EEEE", Locale.getDefault()).format(Date())
    }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Good morning"
            in 12..16 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val filteredTracks = remember(tracks, activeFilter) {
        if (activeFilter == "For you") tracks
        else tracks.filter { t ->
            t.moodTags.any { it.equals(activeFilter, ignoreCase = true) } ||
                t.genre.equals(activeFilter, ignoreCase = true) ||
                t.folderName.equals(activeFilter, ignoreCase = true)
        }.ifEmpty { tracks }
    }

    val featuredTrack = filteredTracks.firstOrNull() ?: currentTrack
    val jumpBackAlbums = remember(albums) { albums.take(6) }

    AmbientTintBackground(
        tintColor = currentTrack?.ambientColor ?: Color(0xFF3E405B),
        secondaryTint = currentTrack?.secondaryAmbientColor ?: Color(0xFF6B5344)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Top bar: Day + Luma wordmark + Search / AI / Glass Lab
            item(key = "home_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = dayLabel,
                            style = MaterialTheme.typography.bodySmall,
                            color = LumaTextSecondary
                        )
                        Text(
                            text = "Luma",
                            style = MaterialTheme.typography.headlineMedium,
                            color = LumaTextPrimary
                        )
                    }
                    MatteIconButton(
                        onClick = onOpenAiStudio,
                        visualSize = 38.dp,
                        modifier = Modifier.testTag("home_ai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = stringResource(R.string.cd_ai_studio),
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    MatteIconButton(
                        onClick = onOpenGlassLab,
                        visualSize = 38.dp,
                        modifier = Modifier.testTag("home_glass_lab_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = stringResource(R.string.cd_glass_lab),
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    MatteIconButton(
                        onClick = onOpenSearch,
                        visualSize = 38.dp,
                        modifier = Modifier.testTag("home_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = stringResource(R.string.cd_search),
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            // Greeting + filter chips
            item(key = "home_greeting_filters") {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.displaySmall,
                        color = LumaTextPrimary
                    )
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HOME_FILTERS.forEach { chip ->
                            val selected = chip == activeFilter
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) config.activeAccent else Color.White.copy(alpha = 0.08f)
                                    )
                                    .testTag("home_chip_${chip.lowercase().replace(" ", "_")}")
                                    .clickable { onSelectFilter(chip) }
                                    .padding(horizontal = 18.dp, vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = chip,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                                )
                            }
                        }
                    }
                }
            }

            // Featured Mix Card (matching mockup's "Late night mix")
            if (featuredTrack != null) {
                item(key = "home_featured_mix") {
                    val cardShape = RoundedCornerShape(config.resolveCornerDp(16.dp, 24.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                            .clip(cardShape)
                            .testTag("home_featured_mix_card")
                            .clickable {
                                onPlayTrack(featuredTrack, filteredTracks, "$activeFilter mix")
                            }
                    ) {
                        ArtworkImage(
                            drawableRes = featuredTrack.artworkRes,
                            artworkUri = featuredTrack.artworkUri,
                            artworkBitmap = generatedBitmaps[featuredTrack.id],
                            contentDescription = stringResource(R.string.cd_album_art),
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.12f),
                                            Color.Black.copy(alpha = 0.52f)
                                        )
                                    )
                                )
                        )
                        MatteGlassSurface(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .padding(14.dp),
                            shape = RoundedCornerShape(config.resolveCornerDp(14.dp, 20.dp)),
                            darkBackdrop = true
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (activeFilter == "For you") "Late night mix" else "$activeFilter mix",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LumaTextPrimary
                                    )
                                    Text(
                                        text = "${filteredTracks.size} songs from your library",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LumaTextSecondary
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(config.activeAccent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.PlayArrow,
                                        contentDescription = stringResource(R.string.cd_play_pause),
                                        tint = Color(0xFF0B0D12),
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Compact quick-access matte pills for Sound Studio / Glass Lab / AI / Settings
            item(key = "home_quick_pills") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MatteReactiveButton(
                        onClick = onOpenEqualizer,
                        modifier = Modifier.weight(1f).testTag("home_eq_pill"),
                        horizontalPadding = 12.dp,
                        verticalPadding = 10.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GraphicEq,
                            contentDescription = null,
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Sound",
                            style = MaterialTheme.typography.labelLarge,
                            color = LumaTextPrimary,
                            maxLines = 1
                        )
                    }
                    MatteReactiveButton(
                        onClick = onOpenGlassLab,
                        modifier = Modifier.weight(1f).testTag("home_glass_pill"),
                        horizontalPadding = 12.dp,
                        verticalPadding = 10.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Glass",
                            style = MaterialTheme.typography.labelLarge,
                            color = LumaTextPrimary,
                            maxLines = 1
                        )
                    }
                    MatteReactiveButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.weight(1f).testTag("home_settings_pill"),
                        horizontalPadding = 12.dp,
                        verticalPadding = 10.dp
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "More",
                            style = MaterialTheme.typography.labelLarge,
                            color = LumaTextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            // Optional clean matte onboarding card to scan real local device audio
            if (!hasAudioPermission) {
                item(key = "home_scan_card") {
                    MatteGlassSurface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(config.resolveCornerDp())
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = config.activeAccent,
                                modifier = Modifier.size(24.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.permission_audio_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LumaTextPrimary
                                )
                                Text(
                                    text = if (isScanning) "Scanning device storage..." else "Scan local FLAC, MP3, WAV & OPUS files",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LumaTextSecondary
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(config.activeAccent)
                                    .testTag("home_scan_button")
                                    .clickable(onClick = onRequestScanPermission)
                                    .padding(horizontal = 14.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "Scan",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFF0B0D12)
                                )
                            }
                        }
                    }
                }
            }

            // Jump back in carousel
            item(key = "home_jump_back_header") {
                Text(
                    text = "Jump back in",
                    style = MaterialTheme.typography.titleLarge,
                    color = LumaTextPrimary
                )
            }

            item(key = "home_jump_back_row") {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(jumpBackAlbums, key = { "album_${it.id}" }) { album ->
                        val artBitmap = album.tracks.firstNotNullOfOrNull { generatedBitmaps[it.id] }
                        Column(
                            modifier = Modifier
                                .width(114.dp)
                                .testTag("jump_album_${album.title.lowercase().replace(" ", "_")}")
                                .clickable { onOpenAlbum(album.title) },
                            verticalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            ArtworkImage(
                                drawableRes = album.artworkRes,
                                artworkUri = album.artworkUri,
                                artworkBitmap = artBitmap,
                                contentDescription = album.title,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(config.resolveCornerDp(12.dp, 20.dp)))
                            )
                            Text(
                                text = album.title,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                color = LumaTextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            // Recently added list
            item(key = "home_recent_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Recently added",
                        style = MaterialTheme.typography.titleLarge,
                        color = LumaTextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${filteredTracks.size} tracks",
                        style = MaterialTheme.typography.bodySmall,
                        color = LumaTextMuted
                    )
                }
            }

            items(filteredTracks.take(8), key = { "recent_${it.id}" }) { track ->
                TrackListRow(
                    track = track,
                    isActive = track.id == currentTrack?.id,
                    artworkBitmap = generatedBitmaps[track.id],
                    showCodecBadge = config.showCodecBadges,
                    onClick = { onPlayTrack(track, filteredTracks, "Recently added") },
                    onAddToQueue = { onAddToQueue(track) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onEditTags = { onEditTags(track) }
                )
            }
        }
    }
}

@Composable
fun TrackListRow(
    track: Track,
    isActive: Boolean,
    artworkBitmap: Bitmap?,
    showCodecBadge: Boolean,
    onClick: () -> Unit,
    onAddToQueue: () -> Unit,
    onToggleFavorite: () -> Unit,
    onEditTags: () -> Unit,
    modifier: Modifier = Modifier
) {
    val config = LocalGlassLabConfig.current
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(config.resolveCornerDp(10.dp, 16.dp)))
            .background(if (isActive) Color.White.copy(alpha = 0.08f) else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArtworkImage(
            drawableRes = track.artworkRes,
            artworkUri = track.artworkUri,
            artworkBitmap = artworkBitmap,
            contentDescription = track.title,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(10.dp))
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = fontFamilyForText(track.title, config.fontPairing.family)
                ),
                color = if (isActive) config.activeAccent else LumaTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = track.artist,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = fontFamilyForText(track.artist, config.fontPairing.family)
                    ),
                    color = LumaTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (showCodecBadge) {
                    Text(
                        text = track.codec,
                        style = MaterialTheme.typography.labelSmall,
                        color = LumaTextMuted
                    )
                }
            }
        }
        Box {
            IconButton(onClick = { menuExpanded = true }) {
                Icon(
                    imageVector = Icons.Rounded.MoreVert,
                    contentDescription = stringResource(R.string.cd_more),
                    tint = LumaTextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
                containerColor = Color(0xFF1A1F2A)
            ) {
                DropdownMenuItem(
                    text = { Text("Play next", color = LumaTextPrimary) },
                    onClick = {
                        menuExpanded = false
                        onAddToQueue()
                    }
                )
                DropdownMenuItem(
                    text = { Text(if (track.isFavorite) "Remove favorite" else "Add to favorites", color = LumaTextPrimary) },
                    onClick = {
                        menuExpanded = false
                        onToggleFavorite()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Edit tags", color = LumaTextPrimary) },
                    onClick = {
                        menuExpanded = false
                        onEditTags()
                    }
                )
            }
        }
    }
}
