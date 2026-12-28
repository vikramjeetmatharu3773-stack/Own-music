package com.example.feature.library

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HighQuality
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.QueueMusic
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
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
import com.example.data.model.Artist
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

private val LIBRARY_TABS = listOf("Albums", "Artists", "Playlists", "Genres")

@Composable
fun LibraryScreen(
    tracks: List<Track>,
    albums: List<Album>,
    artists: List<Artist>,
    playlists: List<Playlist>,
    generatedBitmaps: Map<String, Bitmap>,
    onOpenAlbum: (String) -> Unit,
    onPlayTracks: (List<Track>, String) -> Unit,
    onCreatePlaylist: (String) -> Unit,
    onDeletePlaylist: (Long) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenStats: () -> Unit
) {
    val config = LocalGlassLabConfig.current
    var activeTab by remember { mutableStateOf("Albums") }
    var gridColumns by remember { mutableIntStateOf(2) }
    var showCreatePlaylist by remember { mutableStateOf(false) }
    var newPlaylistName by remember { mutableStateOf("") }

    val favoriteTracks = remember(tracks) { tracks.filter { it.isFavorite } }
    val hiResTracks = remember(tracks) { tracks.filter { it.codec in listOf("FLAC", "ALAC", "WAV", "DSF") } }
    val genres = remember(tracks) { tracks.groupBy { it.genre }.entries.sortedByDescending { it.value.size } }

    AmbientTintBackground(
        tintColor = Color(0xFF283A63),
        secondaryTint = Color(0xFF1A2232)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "library_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${tracks.size} songs",
                            style = MaterialTheme.typography.bodySmall,
                            color = LumaTextSecondary
                        )
                        Text(
                            text = "Library",
                            style = MaterialTheme.typography.displaySmall,
                            color = LumaTextPrimary
                        )
                    }
                    MatteIconButton(
                        onClick = onOpenStats,
                        visualSize = 38.dp,
                        modifier = Modifier.testTag("library_stats_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Insights,
                            contentDescription = "Listening stats",
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    if (activeTab == "Albums") {
                        MatteIconButton(
                            onClick = { gridColumns = if (gridColumns == 2) 3 else 2 },
                            visualSize = 38.dp,
                            modifier = Modifier.testTag("library_grid_toggle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.GridView,
                                contentDescription = "Toggle grid density",
                                tint = LumaTextPrimary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    MatteIconButton(
                        onClick = onOpenSearch,
                        visualSize = 38.dp,
                        modifier = Modifier.testTag("library_search_button")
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

            // Segment tabs matching mockup
            item(key = "library_tabs") {
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LIBRARY_TABS.forEach { tab ->
                        val selected = tab == activeTab
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(
                                    if (selected) config.activeAccent else Color.White.copy(alpha = 0.08f)
                                )
                                .testTag("library_tab_${tab.lowercase()}")
                                .clickable { activeTab = tab }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = tab,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) Color(0xFF0B0D12) else LumaTextPrimary
                            )
                        }
                    }
                }
            }

            when (activeTab) {
                "Albums" -> {
                    val rows = albums.chunked(gridColumns)
                    items(rows, key = { r -> r.joinToString("_") { it.id } }) { rowAlbums ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            rowAlbums.forEach { album ->
                                val bitmap = album.tracks.firstNotNullOfOrNull { generatedBitmaps[it.id] }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("lib_album_${album.title.lowercase().replace(" ", "_")}")
                                        .clickable { onOpenAlbum(album.title) },
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    ArtworkImage(
                                        drawableRes = album.artworkRes,
                                        artworkUri = album.artworkUri,
                                        artworkBitmap = bitmap,
                                        contentDescription = album.title,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .aspectRatio(1f)
                                            .clip(RoundedCornerShape(config.resolveCornerDp(14.dp, 22.dp)))
                                    )
                                    Text(
                                        text = album.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LumaTextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = album.artist,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LumaTextSecondary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            repeat(gridColumns - rowAlbums.size) {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }

                "Artists" -> {
                    items(artists, key = { "artist_${it.name}" }) { artist ->
                        MatteGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayTracks(artist.tracks, artist.name) },
                            shape = RoundedCornerShape(config.resolveCornerDp(12.dp, 18.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ArtworkImage(
                                    drawableRes = artist.tracks.first().artworkRes,
                                    contentDescription = artist.name,
                                    modifier = Modifier
                                        .size(50.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(artist.name, style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary)
                                    Text(
                                        "${artist.albumCount} albums · ${artist.trackCount} songs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LumaTextSecondary
                                    )
                                }
                                Icon(Icons.Rounded.PlayArrow, null, tint = LumaTextPrimary)
                            }
                        }
                    }
                }

                "Playlists" -> {
                    item(key = "smart_playlists_row") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MatteGlassSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (favoriteTracks.isNotEmpty()) onPlayTracks(favoriteTracks, "Favorites")
                                    },
                                shape = RoundedCornerShape(config.resolveCornerDp())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Favorite, null, tint = config.activeAccent, modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Favorites", style = MaterialTheme.typography.titleSmall, color = LumaTextPrimary)
                                        Text("${favoriteTracks.size} songs", style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary)
                                    }
                                }
                            }
                            MatteGlassSurface(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (hiResTracks.isNotEmpty()) onPlayTracks(hiResTracks, "Hi-Res Audio")
                                    },
                                shape = RoundedCornerShape(config.resolveCornerDp())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Rounded.HighQuality, null, tint = config.activeAccent, modifier = Modifier.size(20.dp))
                                    Column {
                                        Text("Hi-Res", style = MaterialTheme.typography.titleSmall, color = LumaTextPrimary)
                                        Text("${hiResTracks.size} songs", style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary)
                                    }
                                }
                            }
                        }
                    }
                    item(key = "create_playlist_btn") {
                        MatteReactiveButton(
                            onClick = { showCreatePlaylist = true },
                            modifier = Modifier.fillMaxWidth().testTag("create_playlist_button"),
                            isActive = true
                        ) {
                            Icon(Icons.Rounded.Add, null, tint = LumaTextPrimary, modifier = Modifier.size(18.dp))
                            Text("New playlist", style = MaterialTheme.typography.labelLarge, color = LumaTextPrimary)
                        }
                    }
                    items(playlists, key = { "pl_${it.id}" }) { pl ->
                        val plTracks = pl.trackIds.mapNotNull { id -> tracks.firstOrNull { it.id == id } }
                        MatteGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (plTracks.isNotEmpty()) onPlayTracks(plTracks, pl.name)
                                },
                            shape = RoundedCornerShape(config.resolveCornerDp())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.QueueMusic, null, tint = LumaTextPrimary, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(pl.name, style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary)
                                    Text(
                                        "${plTracks.size} songs",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LumaTextSecondary
                                    )
                                }
                                IconButton(onClick = { onDeletePlaylist(pl.id) }) {
                                    Icon(Icons.Rounded.DeleteOutline, "Delete playlist", tint = LumaTextMuted, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                "Genres" -> {
                    items(genres, key = { "genre_${it.key}" }) { (genre, list) ->
                        MatteGlassSurface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onPlayTracks(list, genre) },
                            shape = RoundedCornerShape(config.resolveCornerDp())
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(genre, style = MaterialTheme.typography.titleMedium, color = LumaTextPrimary)
                                    Text("${list.size} songs", style = MaterialTheme.typography.bodySmall, color = LumaTextSecondary)
                                }
                                Icon(Icons.Rounded.PlayArrow, null, tint = LumaTextPrimary)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreatePlaylist) {
        AlertDialog(
            onDismissRequest = { showCreatePlaylist = false },
            containerColor = Color(0xFF151922),
            title = { Text("New playlist", color = LumaTextPrimary) },
            text = {
                OutlinedTextField(
                    value = newPlaylistName,
                    onValueChange = { newPlaylistName = it },
                    singleLine = true,
                    placeholder = { Text("Midnight acoustic", color = LumaTextMuted) }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onCreatePlaylist(newPlaylistName)
                        newPlaylistName = ""
                        showCreatePlaylist = false
                    }
                ) {
                    Text("Create", color = config.activeAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCreatePlaylist = false }) {
                    Text("Cancel", color = LumaTextSecondary)
                }
            }
        )
    }
}
