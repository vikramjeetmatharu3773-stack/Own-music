package com.example.feature.detail

import android.graphics.Bitmap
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.ArtworkImage
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteReactiveButton
import com.example.data.model.Album
import com.example.data.model.Track
import com.example.data.model.formatDurationShort
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary
import com.example.ui.theme.fontFamilyForText

@Composable
fun AlbumDetailScreen(
    album: Album,
    currentTrackId: String?,
    generatedBitmaps: Map<String, Bitmap>,
    onDismiss: () -> Unit,
    onPlayTrack: (Track, List<Track>, String) -> Unit,
    onShuffleAlbum: (List<Track>, String) -> Unit,
    onOpenAiCoverArt: () -> Unit
) {
    val config = LocalGlassLabConfig.current
    val coverBitmap = album.tracks.firstNotNullOfOrNull { generatedBitmaps[it.id] }
    BackHandler(onBack = onDismiss)

    AmbientTintBackground(
        tintColor = album.ambientColor,
        secondaryTint = album.secondaryAmbientColor
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
                .windowInsetsPadding(WindowInsets.navigationBars),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(key = "album_top_bar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = LumaTextPrimary
                        )
                    }
                    Text(
                        text = "Album",
                        style = MaterialTheme.typography.titleSmall,
                        color = LumaTextSecondary,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                    IconButton(onClick = onOpenAiCoverArt) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = "Generate cover art",
                            tint = LumaTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }

            item(key = "album_hero") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ArtworkImage(
                        drawableRes = album.artworkRes,
                        artworkUri = album.artworkUri,
                        artworkBitmap = coverBitmap,
                        contentDescription = album.title,
                        modifier = Modifier
                            .size(210.dp)
                            .clip(RoundedCornerShape(config.resolveCornerDp(16.dp, 24.dp)))
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = album.title,
                        style = MaterialTheme.typography.headlineMedium,
                        color = LumaTextPrimary,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${album.artist} · ${album.year} · ${album.tracks.size} songs",
                        style = MaterialTheme.typography.bodySmall,
                        color = LumaTextSecondary
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(config.activeAccent)
                                .clickable {
                                    album.tracks.firstOrNull()?.let { onPlayTrack(it, album.tracks, album.title) }
                                }
                                .padding(horizontal = 24.dp, vertical = 11.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(Icons.Rounded.PlayArrow, null, tint = Color(0xFF0B0D12), modifier = Modifier.size(18.dp))
                                Text("Play", style = MaterialTheme.typography.labelLarge, color = Color(0xFF0B0D12))
                            }
                        }
                        MatteReactiveButton(
                            onClick = { onShuffleAlbum(album.tracks, album.title) },
                            shape = CircleShape,
                            horizontalPadding = 22.dp,
                            verticalPadding = 11.dp
                        ) {
                            Icon(Icons.Rounded.Shuffle, null, tint = LumaTextPrimary, modifier = Modifier.size(16.dp))
                            Text("Shuffle", style = MaterialTheme.typography.labelLarge, color = LumaTextPrimary)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(4.dp)) }

            itemsIndexed(album.tracks, key = { _, t -> "alb_t_${t.id}" }) { index, track ->
                val isPlaying = track.id == currentTrackId
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isPlaying) Color.White.copy(alpha = 0.08f) else Color.Transparent)
                        .clickable { onPlayTrack(track, album.tracks, album.title) }
                        .padding(horizontal = 10.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${index + 1}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (isPlaying) config.activeAccent else LumaTextMuted,
                        modifier = Modifier.width(28.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = track.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = fontFamilyForText(track.title, config.fontPairing.family)
                            ),
                            color = if (isPlaying) config.activeAccent else LumaTextPrimary
                        )
                        Text(
                            text = "${formatDurationShort(track.durationMs)} · ${track.codec}",
                            style = MaterialTheme.typography.bodySmall,
                            color = LumaTextSecondary
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.cd_more),
                        tint = LumaTextMuted,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
