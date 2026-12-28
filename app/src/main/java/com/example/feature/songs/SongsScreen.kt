package com.example.feature.songs

import android.graphics.Bitmap
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteIconButton
import com.example.core.designsystem.MatteReactiveButton
import com.example.data.model.Track
import com.example.feature.home.TrackListRow
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

@Composable
fun SongsScreen(
    tracks: List<Track>,
    currentTrack: Track?,
    generatedBitmaps: Map<String, Bitmap>,
    onPlayTrack: (Track, List<Track>, String) -> Unit,
    onShuffleAll: () -> Unit,
    onOpenSearch: () -> Unit,
    onAddToQueue: (Track) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onEditTags: (Track) -> Unit
) {
    val config = LocalGlassLabConfig.current
    var sortMode by remember { mutableStateOf("Recent") }
    val sortedTracks = remember(tracks, sortMode) {
        when (sortMode) {
            "Title" -> tracks.sortedBy { it.title.lowercase() }
            "Artist" -> tracks.sortedBy { it.artist.lowercase() }
            "Most played" -> tracks.sortedByDescending { it.playCount }
            else -> tracks.sortedByDescending { it.dateAddedMs }
        }
    }

    AmbientTintBackground(
        tintColor = currentTrack?.ambientColor ?: Color(0xFF2D3C58),
        secondaryTint = currentTrack?.secondaryAmbientColor ?: Color(0xFF1F2735)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "songs_header") {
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
                            text = "Songs",
                            style = MaterialTheme.typography.displaySmall,
                            color = LumaTextPrimary
                        )
                    }
                    MatteIconButton(
                        onClick = onOpenSearch,
                        visualSize = 40.dp,
                        modifier = Modifier.testTag("songs_search_button")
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

            item(key = "songs_actions") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    MatteReactiveButton(
                        onClick = { sortedTracks.firstOrNull()?.let { onPlayTrack(it, sortedTracks, "All songs") } },
                        modifier = Modifier.testTag("songs_play_all_button"),
                        isActive = true
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = LumaTextPrimary, modifier = Modifier.size(18.dp))
                        Text("Play all", style = MaterialTheme.typography.labelLarge, color = LumaTextPrimary)
                    }
                    MatteReactiveButton(
                        onClick = onShuffleAll,
                        modifier = Modifier.testTag("songs_shuffle_button")
                    ) {
                        Icon(Icons.Rounded.Shuffle, null, tint = LumaTextPrimary, modifier = Modifier.size(16.dp))
                        Text("Shuffle", style = MaterialTheme.typography.labelLarge, color = LumaTextPrimary)
                    }
                    MatteReactiveButton(
                        onClick = {
                            val order = listOf("Recent", "Title", "Artist", "Most played")
                            sortMode = order[(order.indexOf(sortMode) + 1) % order.size]
                        },
                        modifier = Modifier.testTag("songs_sort_button")
                    ) {
                        Text(sortMode, style = MaterialTheme.typography.labelLarge, color = LumaTextPrimary)
                    }
                }
            }

            items(sortedTracks, key = { "song_${it.id}" }) { track ->
                TrackListRow(
                    track = track,
                    isActive = track.id == currentTrack?.id,
                    artworkBitmap = generatedBitmaps[track.id],
                    showCodecBadge = config.showCodecBadges,
                    onClick = { onPlayTrack(track, sortedTracks, "All songs") },
                    onAddToQueue = { onAddToQueue(track) },
                    onToggleFavorite = { onToggleFavorite(track.id) },
                    onEditTags = { onEditTags(track) }
                )
            }
        }
    }
}
