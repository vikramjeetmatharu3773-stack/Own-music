package com.example.feature.folders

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.designsystem.AmbientTintBackground
import com.example.core.designsystem.LocalGlassLabConfig
import com.example.core.designsystem.MatteGlassSurface
import com.example.core.designsystem.MatteIconButton
import com.example.core.designsystem.MatteReactiveButton
import com.example.data.model.FolderInfo
import com.example.data.model.Track
import com.example.data.model.formatDuration
import com.example.feature.home.TrackListRow
import com.example.ui.theme.LumaTextMuted
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTextSecondary

@Composable
fun FoldersScreen(
    folders: List<FolderInfo>,
    currentTrack: Track?,
    includeSubfolders: Boolean,
    onToggleSubfolders: () -> Unit,
    onPlayTracks: (List<Track>, String) -> Unit,
    onToggleFolderExclusion: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onScanDevice: () -> Unit,
    onAddToQueue: (Track) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onEditTags: (Track) -> Unit
) {
    val config = LocalGlassLabConfig.current
    var openedFolder by remember { mutableStateOf<FolderInfo?>(null) }

    val activeFolders = remember(folders) { folders.filter { !it.isExcluded } }
    val allFolderTracks = remember(activeFolders) { activeFolders.flatMap { it.tracks } }

    AmbientTintBackground(
        tintColor = Color(0xFF1E494B),
        secondaryTint = Color(0xFF17272C)
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 12.dp, bottom = 190.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "folders_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = openedFolder?.path ?: "Internal storage > Music",
                            style = MaterialTheme.typography.bodySmall,
                            color = LumaTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.clickable { openedFolder = null }
                        )
                        Text(
                            text = openedFolder?.name ?: "Folders",
                            style = MaterialTheme.typography.displaySmall,
                            color = LumaTextPrimary
                        )
                    }
                    MatteIconButton(
                        onClick = onOpenSearch,
                        visualSize = 40.dp,
                        modifier = Modifier.testTag("folders_search_button")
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

            item(key = "folders_toolbar") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // White filled Play folder button matching mockup
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(config.activeAccent)
                            .testTag("folders_play_button")
                            .clickable {
                                val target = openedFolder?.tracks ?: allFolderTracks
                                val label = openedFolder?.name ?: "Folders"
                                if (target.isNotEmpty()) onPlayTracks(target, label)
                            }
                            .padding(horizontal = 18.dp, vertical = 11.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Play folder",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color(0xFF0B0D12)
                        )
                    }
                    MatteReactiveButton(
                        onClick = onToggleSubfolders,
                        isActive = includeSubfolders,
                        shape = CircleShape,
                        modifier = Modifier.testTag("folders_subfolders_toggle")
                    ) {
                        Text(
                            text = if (includeSubfolders) "Subfolders on" else "Subfolders off",
                            style = MaterialTheme.typography.labelLarge,
                            color = LumaTextPrimary,
                            maxLines = 1
                        )
                    }
                    MatteReactiveButton(
                        onClick = onScanDevice,
                        shape = CircleShape,
                        modifier = Modifier.testTag("folders_add_button")
                    ) {
                        Text(
                            text = "Rescan",
                            style = MaterialTheme.typography.labelLarge,
                            color = LumaTextPrimary,
                            maxLines = 1
                        )
                    }
                }
            }

            val folderDetail = openedFolder
            if (folderDetail == null) {
                items(folders, key = { "folder_${it.path}" }) { folder ->
                    MatteGlassSurface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("folder_row_${folder.name.lowercase()}")
                            .clickable { openedFolder = folder },
                        shape = RoundedCornerShape(config.resolveCornerDp(14.dp, 20.dp))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 6.dp, top = 16.dp, bottom = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (folder.isExcluded) Icons.Rounded.FolderOff else Icons.Rounded.Folder,
                                contentDescription = null,
                                tint = if (folder.isExcluded) LumaTextMuted else LumaTextPrimary,
                                modifier = Modifier.size(26.dp)
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = folder.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (folder.isExcluded) LumaTextMuted else LumaTextPrimary
                                )
                                Text(
                                    text = "${folder.trackCount} songs · ${formatDuration(folder.totalDurationMs)}" +
                                        if (folder.isExcluded) " · Hidden" else "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LumaTextSecondary
                                )
                            }
                            IconButton(
                                onClick = { onToggleFolderExclusion(folder.path) }
                            ) {
                                Icon(
                                    imageVector = if (folder.isExcluded) Icons.Rounded.Folder else Icons.Rounded.FolderOff,
                                    contentDescription = "Toggle folder visibility",
                                    tint = LumaTextMuted,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = {
                                    if (folder.tracks.isNotEmpty()) {
                                        onPlayTracks(folder.tracks, folder.name)
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = "Play ${folder.name}",
                                    tint = LumaTextPrimary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                    }
                }
            } else {
                item(key = "folder_back_chip") {
                    MatteReactiveButton(
                        onClick = { openedFolder = null },
                        shape = CircleShape
                    ) {
                        Text("← All folders", style = MaterialTheme.typography.labelLarge, color = LumaTextPrimary)
                    }
                }
                items(folderDetail.tracks, key = { "ftrack_${it.id}" }) { track ->
                    TrackListRow(
                        track = track,
                        isActive = track.id == currentTrack?.id,
                        artworkBitmap = null,
                        showCodecBadge = config.showCodecBadges,
                        onClick = { onPlayTracks(folderDetail.tracks, folderDetail.name) },
                        onAddToQueue = { onAddToQueue(track) },
                        onToggleFavorite = { onToggleFavorite(track.id) },
                        onEditTags = { onEditTags(track) }
                    )
                }
            }
        }
    }
}
