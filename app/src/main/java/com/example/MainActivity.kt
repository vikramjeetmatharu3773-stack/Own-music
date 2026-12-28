package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.core.ai.configureAppCheck
import com.example.core.designsystem.FloatingMatteDock
import com.example.core.designsystem.LumaTransitions
import com.example.core.designsystem.MainTab
import com.example.core.designsystem.MatteGlassSurface
import com.example.data.model.Track
import com.example.feature.ai.AiStudioScreen
import com.example.feature.detail.AlbumDetailScreen
import com.example.feature.equalizer.EqualizerScreen
import com.example.feature.extras.DrivingModeScreen
import com.example.feature.extras.ListeningStatsScreen
import com.example.feature.extras.QueueBottomSheet
import com.example.feature.extras.SearchOverlayScreen
import com.example.feature.extras.SettingsScreen
import com.example.feature.extras.SleepTimerDialog
import com.example.feature.extras.TagEditorDialog
import com.example.feature.folders.FoldersScreen
import com.example.feature.glasslab.GlassLabScreen
import com.example.feature.home.HomeScreen
import com.example.feature.library.LibraryScreen
import com.example.feature.lyrics.SyncedLyricsScreen
import com.example.feature.nowplaying.NowPlayingScreen
import com.example.feature.songs.SongsScreen
import com.example.ui.AiStudioViewModel
import com.example.ui.LumaOverlayScreen
import com.example.ui.LumaViewModel
import com.example.ui.theme.LumaTextPrimary
import com.example.ui.theme.LumaTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before UI/ViewModels
        configureAppCheck(this, intent)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )

        setContent {
            LumaAppRoot()
        }
    }
}

@Composable
private fun LumaAppRoot(
    lumaVm: LumaViewModel = viewModel(),
    aiVm: AiStudioViewModel = viewModel()
) {
    val context = LocalContext.current
    val glassConfig by lumaVm.glassConfig.collectAsStateWithLifecycle()
    val customPresets by lumaVm.customPresets.collectAsStateWithLifecycle()
    val dspSettings by lumaVm.dspSettings.collectAsStateWithLifecycle()
    val playbackSettings by lumaVm.playbackSettings.collectAsStateWithLifecycle()
    val playback by lumaVm.playbackState.collectAsStateWithLifecycle()
    val sleepRemaining by lumaVm.sleepRemainingMs.collectAsStateWithLifecycle()
    val sleepEndOfTrack by lumaVm.sleepEndOfTrack.collectAsStateWithLifecycle()

    val tracks by lumaVm.tracks.collectAsStateWithLifecycle()
    val albums by lumaVm.albums.collectAsStateWithLifecycle()
    val artists by lumaVm.artists.collectAsStateWithLifecycle()
    val playlists by lumaVm.playlists.collectAsStateWithLifecycle()
    val folders by lumaVm.folders.collectAsStateWithLifecycle()
    val stats by lumaVm.listeningStats.collectAsStateWithLifecycle()
    val generatedBitmaps by lumaVm.generatedBitmaps.collectAsStateWithLifecycle()
    val isScanning by lumaVm.isScanning.collectAsStateWithLifecycle()

    val selectedTab by lumaVm.selectedTab.collectAsStateWithLifecycle()
    val overlayStack by lumaVm.overlayStack.collectAsStateWithLifecycle()
    val activeHomeFilter by lumaVm.activeHomeFilter.collectAsStateWithLifecycle()
    val statusMessage by lumaVm.statusMessage.collectAsStateWithLifecycle()

    val aiModel by aiVm.selectedModel.collectAsStateWithLifecycle()
    val aiRole by aiVm.selectedRole.collectAsStateWithLifecycle()
    val aiMessages by aiVm.messages.collectAsStateWithLifecycle()
    val aiBusy by aiVm.isChatBusy.collectAsStateWithLifecycle()
    val aiError by aiVm.chatError.collectAsStateWithLifecycle()
    val aiImageSize by aiVm.selectedImageSize.collectAsStateWithLifecycle()
    val aiImageState by aiVm.imageGenState.collectAsStateWithLifecycle()
    val quickInsight by aiVm.quickInsightState.collectAsStateWithLifecycle()

    val audioPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        Manifest.permission.READ_MEDIA_AUDIO
    } else {
        Manifest.permission.READ_EXTERNAL_STORAGE
    }
    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, audioPermission) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasAudioPermission = granted
        if (granted) {
            lumaVm.scanLocalDeviceAudio()
        } else {
            lumaVm.showToast("Audio permission denied — showing built-in library")
        }
    }

    var showQueueSheet by remember { mutableStateOf(false) }
    var showSleepDialog by remember { mutableStateOf(false) }
    var tagEditorTrack by remember { mutableStateOf<Track?>(null) }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(2400L)
            lumaVm.clearStatusMessage()
        }
    }

    val topOverlay = overlayStack.lastOrNull() ?: LumaOverlayScreen.None

    LumaTheme(glassConfig = glassConfig) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Base Tab Layer
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    LumaTransitions.screenEnter(glassConfig.animationSpeed) togetherWith
                        LumaTransitions.screenExit(glassConfig.animationSpeed)
                },
                label = "mainTabTransition"
            ) { tab ->
                when (tab) {
                    MainTab.HOME -> HomeScreen(
                        tracks = tracks,
                        albums = albums,
                        currentTrack = playback.currentTrack,
                        activeFilter = activeHomeFilter,
                        generatedBitmaps = generatedBitmaps,
                        hasAudioPermission = hasAudioPermission,
                        isScanning = isScanning,
                        onSelectFilter = lumaVm::setHomeFilter,
                        onPlayTrack = lumaVm::playTrack,
                        onOpenAlbum = { lumaVm.openOverlay(LumaOverlayScreen.AlbumDetail(it)) },
                        onOpenSearch = { lumaVm.openOverlay(LumaOverlayScreen.Search) },
                        onOpenGlassLab = { lumaVm.openOverlay(LumaOverlayScreen.GlassLab) },
                        onOpenEqualizer = { lumaVm.openOverlay(LumaOverlayScreen.Equalizer) },
                        onOpenAiStudio = { lumaVm.openOverlay(LumaOverlayScreen.AiStudio(0)) },
                        onOpenSettings = { lumaVm.openOverlay(LumaOverlayScreen.Settings) },
                        onRequestScanPermission = {
                            if (hasAudioPermission) lumaVm.scanLocalDeviceAudio()
                            else permissionLauncher.launch(audioPermission)
                        },
                        onAddToQueue = {
                            lumaVm.playbackController.addToQueueNext(it)
                            lumaVm.showToast("Added \"${it.title}\" to play next")
                        },
                        onToggleFavorite = lumaVm::toggleFavorite,
                        onEditTags = { tagEditorTrack = it }
                    )

                    MainTab.SONGS -> SongsScreen(
                        tracks = tracks,
                        currentTrack = playback.currentTrack,
                        generatedBitmaps = generatedBitmaps,
                        onPlayTrack = lumaVm::playTrack,
                        onShuffleAll = { lumaVm.playShuffled(tracks, "All songs") },
                        onOpenSearch = { lumaVm.openOverlay(LumaOverlayScreen.Search) },
                        onAddToQueue = {
                            lumaVm.playbackController.addToQueueNext(it)
                            lumaVm.showToast("Added \"${it.title}\" to play next")
                        },
                        onToggleFavorite = lumaVm::toggleFavorite,
                        onEditTags = { tagEditorTrack = it }
                    )

                    MainTab.FOLDERS -> FoldersScreen(
                        folders = folders,
                        currentTrack = playback.currentTrack,
                        includeSubfolders = playbackSettings.includeSubfolders,
                        onToggleSubfolders = {
                            lumaVm.updatePlaybackSettings { it.copy(includeSubfolders = !it.includeSubfolders) }
                        },
                        onPlayTracks = { list, name ->
                            list.firstOrNull()?.let { lumaVm.playTrack(it, list, name) }
                        },
                        onToggleFolderExclusion = lumaVm::toggleFolderExclusion,
                        onOpenSearch = { lumaVm.openOverlay(LumaOverlayScreen.Search) },
                        onScanDevice = {
                            if (hasAudioPermission) lumaVm.scanLocalDeviceAudio()
                            else permissionLauncher.launch(audioPermission)
                        },
                        onAddToQueue = {
                            lumaVm.playbackController.addToQueueNext(it)
                            lumaVm.showToast("Added \"${it.title}\" to play next")
                        },
                        onToggleFavorite = lumaVm::toggleFavorite,
                        onEditTags = { tagEditorTrack = it }
                    )

                    MainTab.LIBRARY -> LibraryScreen(
                        tracks = tracks,
                        albums = albums,
                        artists = artists,
                        playlists = playlists,
                        generatedBitmaps = generatedBitmaps,
                        onOpenAlbum = { lumaVm.openOverlay(LumaOverlayScreen.AlbumDetail(it)) },
                        onPlayTracks = { list, name ->
                            list.firstOrNull()?.let { lumaVm.playTrack(it, list, name) }
                        },
                        onCreatePlaylist = { name -> lumaVm.createPlaylist(name) },
                        onDeletePlaylist = lumaVm::deletePlaylist,
                        onOpenSearch = { lumaVm.openOverlay(LumaOverlayScreen.Search) },
                        onOpenStats = { lumaVm.openOverlay(LumaOverlayScreen.Stats) }
                    )
                }
            }

            // Floating Matte Glass Bottom Nav + Mini-Player (hidden when full-screen overlay is open)
            AnimatedVisibility(
                visible = topOverlay == LumaOverlayScreen.None,
                enter = fadeIn(tween(220)) + slideInVertically { it / 2 },
                exit = fadeOut(tween(180)) + slideOutVertically { it / 2 },
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                val track = playback.currentTrack
                FloatingMatteDock(
                    selectedTab = selectedTab,
                    onSelectTab = lumaVm::selectTab,
                    trackTitle = track?.title ?: "Neon Monsoon",
                    trackArtist = track?.artist ?: "Aarav Sen",
                    artworkRes = track?.artworkRes ?: R.drawable.img_cover_monsoon,
                    artworkUri = track?.artworkUri,
                    artworkBitmap = track?.let { generatedBitmaps[it.id] },
                    progress = playback.progress,
                    isPlaying = playback.isPlaying,
                    onMiniPlayerClick = { lumaVm.openOverlay(LumaOverlayScreen.NowPlaying) },
                    onPlayPause = lumaVm.playbackController::togglePlayPause,
                    onNext = lumaVm.playbackController::next
                )
            }

            // Depth-layered Overlay Screens with flagship open/close animations
            AnimatedContent(
                targetState = topOverlay,
                transitionSpec = {
                    if (targetState == LumaOverlayScreen.NowPlaying || targetState == LumaOverlayScreen.Lyrics) {
                        LumaTransitions.nowPlayingOpen(glassConfig.animationSpeed) togetherWith
                            LumaTransitions.screenExit(glassConfig.animationSpeed)
                    } else if (targetState == LumaOverlayScreen.None) {
                        fadeIn(tween(180)) togetherWith
                            LumaTransitions.nowPlayingClose(glassConfig.animationSpeed)
                    } else {
                        LumaTransitions.screenEnter(glassConfig.animationSpeed) togetherWith
                            LumaTransitions.screenExit(glassConfig.animationSpeed)
                    }
                },
                label = "overlayTransition"
            ) { screen ->
                when (screen) {
                    LumaOverlayScreen.None -> Unit

                    LumaOverlayScreen.NowPlaying -> NowPlayingScreen(
                        playback = playback,
                        playbackSettings = playbackSettings,
                        sleepRemainingMs = sleepRemaining,
                        sleepEndOfTrack = sleepEndOfTrack,
                        artworkBitmap = playback.currentTrack?.let { generatedBitmaps[it.id] },
                        quickInsight = quickInsight,
                        onDismiss = {
                            aiVm.clearQuickInsight()
                            lumaVm.popOverlay()
                        },
                        onPlayPause = lumaVm.playbackController::togglePlayPause,
                        onNext = lumaVm.playbackController::next,
                        onPrevious = lumaVm.playbackController::previous,
                        onSeekFraction = lumaVm.playbackController::seekToFraction,
                        onToggleShuffle = lumaVm.playbackController::toggleShuffle,
                        onCycleRepeat = lumaVm.playbackController::cycleRepeatMode,
                        onToggleFavorite = lumaVm::toggleFavorite,
                        onOpenLyrics = { lumaVm.openOverlay(LumaOverlayScreen.Lyrics) },
                        onOpenQueue = { showQueueSheet = true },
                        onOpenSleepTimer = { showSleepDialog = true },
                        onOpenEqualizer = { lumaVm.openOverlay(LumaOverlayScreen.Equalizer) },
                        onOpenGlassLab = { lumaVm.openOverlay(LumaOverlayScreen.GlassLab) },
                        onOpenAiCoverArt = { lumaVm.openOverlay(LumaOverlayScreen.AiStudio(1)) },
                        onOpenDrivingMode = { lumaVm.openOverlay(LumaOverlayScreen.DrivingMode) },
                        onEditTags = { tagEditorTrack = it },
                        onChangeMusicBarStyle = lumaVm::setMusicBarStyle,
                        onChangeLayout = lumaVm::setNowPlayingLayout,
                        onChangeSpeed = { spd ->
                            lumaVm.updatePlaybackSettings { it.copy(playbackSpeed = spd) }
                        },
                        onToggleAbLoop = lumaVm.playbackController::toggleAbLoopPoint,
                        onRequestQuickInsight = { t ->
                            aiVm.requestQuickTrackMood(t.title, t.artist, t.genre)
                        }
                    )

                    LumaOverlayScreen.Lyrics -> SyncedLyricsScreen(
                        playback = playback,
                        artworkBitmap = playback.currentTrack?.let { generatedBitmaps[it.id] },
                        onDismiss = { lumaVm.popOverlay() },
                        onSeekToMs = lumaVm.playbackController::seekTo,
                        onPlayPause = lumaVm.playbackController::togglePlayPause,
                        onNext = lumaVm.playbackController::next,
                        onPrevious = lumaVm.playbackController::previous,
                        onToggleFavorite = lumaVm::toggleFavorite,
                        onSaveLyrics = lumaVm::updateTrackLyrics,
                        onAdjustOffset = lumaVm::adjustLyricOffset
                    )

                    is LumaOverlayScreen.AlbumDetail -> {
                        val album = albums.firstOrNull { it.title == screen.albumTitle }
                        if (album != null) {
                            AlbumDetailScreen(
                                album = album,
                                currentTrackId = playback.currentTrack?.id,
                                generatedBitmaps = generatedBitmaps,
                                onDismiss = { lumaVm.popOverlay() },
                                onPlayTrack = lumaVm::playTrack,
                                onShuffleAlbum = lumaVm::playShuffled,
                                onOpenAiCoverArt = { lumaVm.openOverlay(LumaOverlayScreen.AiStudio(1)) }
                            )
                        }
                    }

                    LumaOverlayScreen.Equalizer -> EqualizerScreen(
                        dsp = dspSettings,
                        onDismiss = { lumaVm.popOverlay() },
                        onToggleEnabled = { lumaVm.updateDsp { it.copy(enabled = !it.enabled) } },
                        onSelectPreset = lumaVm::selectEqPreset,
                        onToggleTenBand = { lumaVm.updateDsp { it.copy(isTenBandMode = !it.isTenBandMode) } },
                        onBandChange = lumaVm::setEqBand,
                        onBassChange = { v -> lumaVm.updateDsp { it.copy(bassBoostPercent = v) } },
                        onSurroundChange = { v -> lumaVm.updateDsp { it.copy(surroundPercent = v) } },
                        onLoudnessChange = { v -> lumaVm.updateDsp { it.copy(loudnessPercent = v) } },
                        onBalanceChange = { v -> lumaVm.updateDsp { it.copy(stereoBalance = v) } },
                        onToggleMono = { lumaVm.updateDsp { it.copy(monoDownmix = !it.monoDownmix) } },
                        onSelectOutputProfile = { p ->
                            lumaVm.updateDsp { it.copy(outputProfile = p) }
                            lumaVm.showToast("Switched to $p EQ profile")
                        }
                    )

                    LumaOverlayScreen.GlassLab -> GlassLabScreen(
                        config = glassConfig,
                        bundledPresets = lumaVm.bundledPresets,
                        customPresets = customPresets,
                        onDismiss = { lumaVm.popOverlay() },
                        onUpdateConfig = lumaVm::updateGlassConfig,
                        onApplyPreset = lumaVm::applyGlassPreset,
                        onSaveCustomPreset = lumaVm::saveCurrentAsCustomPreset,
                        onReset = lumaVm::resetGlassLab
                    )

                    is LumaOverlayScreen.AiStudio -> AiStudioScreen(
                        initialTab = screen.initialTab,
                        currentTrack = playback.currentTrack,
                        selectedModel = aiModel,
                        selectedRole = aiRole,
                        messages = aiMessages,
                        isChatBusy = aiBusy,
                        chatError = aiError,
                        selectedImageSize = aiImageSize,
                        imageGenState = aiImageState,
                        onDismiss = { lumaVm.popOverlay() },
                        onSelectModel = aiVm::selectModel,
                        onSelectRole = aiVm::selectRole,
                        onSendMessage = { text ->
                            val ctx = playback.currentTrack?.let { "${it.title} by ${it.artist} (${it.genre})" }
                            aiVm.sendMessage(text, ctx)
                        },
                        onClearChat = aiVm::clearChat,
                        onSelectImageSize = aiVm::selectImageSize,
                        onGenerateCoverArt = aiVm::generateCoverArt,
                        onApplyCoverToCurrentTrack = { bitmap, uriStr ->
                            playback.currentTrack?.let { t ->
                                lumaVm.applyGeneratedCoverArt(t.id, bitmap, uriStr)
                            }
                        }
                    )

                    LumaOverlayScreen.Search -> SearchOverlayScreen(
                        tracks = tracks,
                        currentTrackId = playback.currentTrack?.id,
                        onDismiss = { lumaVm.popOverlay() },
                        onPlayTrack = lumaVm::playTrack,
                        onAddToQueue = {
                            lumaVm.playbackController.addToQueueNext(it)
                            lumaVm.showToast("Added \"${it.title}\" to play next")
                        },
                        onToggleFavorite = lumaVm::toggleFavorite,
                        onEditTags = { tagEditorTrack = it }
                    )

                    LumaOverlayScreen.Settings -> SettingsScreen(
                        settings = playbackSettings,
                        onDismiss = { lumaVm.popOverlay() },
                        onUpdateSettings = lumaVm::updatePlaybackSettings,
                        onRescanLibrary = {
                            if (hasAudioPermission) lumaVm.scanLocalDeviceAudio()
                            else permissionLauncher.launch(audioPermission)
                        },
                        onOpenGlassLab = { lumaVm.openOverlay(LumaOverlayScreen.GlassLab) },
                        onOpenEqualizer = { lumaVm.openOverlay(LumaOverlayScreen.Equalizer) },
                        onOpenStats = { lumaVm.openOverlay(LumaOverlayScreen.Stats) },
                        onOpenDrivingMode = { lumaVm.openOverlay(LumaOverlayScreen.DrivingMode) },
                        onBuildBackupJson = lumaVm::buildBackupJson
                    )

                    LumaOverlayScreen.Stats -> ListeningStatsScreen(
                        stats = stats,
                        onDismiss = { lumaVm.popOverlay() }
                    )

                    LumaOverlayScreen.DrivingMode -> DrivingModeScreen(
                        playback = playback,
                        onDismiss = { lumaVm.popOverlay() },
                        onPlayPause = lumaVm.playbackController::togglePlayPause,
                        onNext = lumaVm.playbackController::next,
                        onPrevious = lumaVm.playbackController::previous
                    )
                }
            }

            // Subtle Matte Toast Pill
            AnimatedVisibility(
                visible = statusMessage != null,
                enter = fadeIn() + slideInVertically { -it },
                exit = fadeOut() + slideOutVertically { -it },
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp, start = 24.dp, end = 24.dp)
            ) {
                MatteGlassSurface(darkBackdrop = true) {
                    Text(
                        text = statusMessage.orEmpty(),
                        style = MaterialTheme.typography.labelLarge,
                        color = LumaTextPrimary,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )
                }
            }
        }

        if (showQueueSheet) {
            QueueBottomSheet(
                playback = playback,
                onDismiss = { showQueueSheet = false },
                onSelectIndex = { lumaVm.playbackController.playTrackFromQueue(it) },
                onMoveItem = lumaVm.playbackController::moveQueueItem,
                onRemoveIndex = lumaVm.playbackController::removeFromQueue
            )
        }

        if (showSleepDialog) {
            SleepTimerDialog(
                remainingMs = sleepRemaining,
                endOfTrack = sleepEndOfTrack,
                onDismiss = { showSleepDialog = false },
                onStartMinutes = lumaVm.playbackController::startSleepTimer,
                onEndOfTrack = lumaVm.playbackController::enableEndOfTrackSleep,
                onCancelTimer = lumaVm.playbackController::cancelSleepTimer
            )
        }

        tagEditorTrack?.let { editing ->
            TagEditorDialog(
                track = editing,
                onDismiss = { tagEditorTrack = null },
                onSave = { title, artist, album, genre, year ->
                    lumaVm.updateTrackTags(editing.id, title, artist, album, genre, year)
                }
            )
        }
    }
}
