package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.AudioEffectsController
import com.example.core.audio.EqPresets
import com.example.core.audio.PlaybackController
import com.example.core.audio.PlaybackUiState
import com.example.core.audio.SleepTimerManager
import com.example.core.designsystem.GlassLabConfig
import com.example.core.designsystem.GlassThemePreset
import com.example.core.designsystem.MainTab
import com.example.core.designsystem.MusicBarStyle
import com.example.core.designsystem.NowPlayingLayout
import com.example.core.designsystem.loadBundledPresets
import com.example.core.scanner.LocalMediaScanner
import com.example.data.local.FolderRuleEntity
import com.example.data.local.LumaDataStore
import com.example.data.local.LumaDatabase
import com.example.data.local.PlayHistoryEntity
import com.example.data.local.PlaylistEntity
import com.example.data.local.toEntity
import com.example.data.model.Album
import com.example.data.model.Artist
import com.example.data.model.DspSettings
import com.example.data.model.FolderInfo
import com.example.data.model.ListeningStats
import com.example.data.model.PlaybackSettings
import com.example.data.model.Playlist
import com.example.data.model.Track
import com.example.data.sample.LumaLibrarySeed
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

sealed interface LumaOverlayScreen {
    data object None : LumaOverlayScreen
    data object NowPlaying : LumaOverlayScreen
    data object Lyrics : LumaOverlayScreen
    data class AlbumDetail(val albumTitle: String) : LumaOverlayScreen
    data object Equalizer : LumaOverlayScreen
    data object GlassLab : LumaOverlayScreen
    data class AiStudio(val initialTab: Int = 0) : LumaOverlayScreen
    data object Search : LumaOverlayScreen
    data object Settings : LumaOverlayScreen
    data object Stats : LumaOverlayScreen
    data object DrivingMode : LumaOverlayScreen
}

class LumaViewModel(application: Application) : AndroidViewModel(application) {
    private val context: Context = application.applicationContext
    private val db = LumaDatabase.getInstance(context)
    private val trackDao = db.trackDao()
    private val playlistDao = db.playlistDao()
    private val folderRuleDao = db.folderRuleDao()
    private val historyDao = db.playHistoryDao()
    private val dataStore = LumaDataStore(context)

    val dspController = AudioEffectsController()
    val sleepTimerManager = SleepTimerManager()
    val playbackController = PlaybackController(
        context = context,
        dspController = dspController,
        sleepTimerManager = sleepTimerManager,
        onTrackStarted = { track ->
            viewModelScope.launch {
                trackDao.recordPlay(track.id, System.currentTimeMillis())
                historyDao.recordHistory(
                    PlayHistoryEntity(
                        trackId = track.id,
                        playedAtMs = System.currentTimeMillis(),
                        durationListenedMs = track.durationMs
                    )
                )
            }
        }
    )

    val bundledPresets: List<GlassThemePreset> = loadBundledPresets(context)

    val customPresets: StateFlow<List<GlassThemePreset>> = dataStore.customPresetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val glassConfig: StateFlow<GlassLabConfig> = dataStore.glassConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GlassLabConfig())

    val dspSettings: StateFlow<DspSettings> = dataStore.dspSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DspSettings())

    val playbackSettings: StateFlow<PlaybackSettings> = dataStore.playbackSettingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PlaybackSettings())

    val playbackState: StateFlow<PlaybackUiState> = playbackController.state
    val sleepRemainingMs: StateFlow<Long?> = sleepTimerManager.remainingMs
    val sleepEndOfTrack: StateFlow<Boolean> = sleepTimerManager.endOfTrackMode

    val tracks: StateFlow<List<Track>> = trackDao.observeAllTracks()
        .map { list -> list.map { it.toDomain() } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val folderExclusionMap: StateFlow<Map<String, Boolean>> = folderRuleDao.observeRules()
        .map { rules -> rules.associate { it.folderPath to it.isExcluded } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyMap())

    val playlists: StateFlow<List<Playlist>> = playlistDao.observePlaylists()
        .map { list ->
            list.map { entity ->
                Playlist(
                    id = entity.id,
                    name = entity.name,
                    description = entity.description,
                    trackIds = entity.trackIdsCsv.split(",").filter { it.isNotBlank() }
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val albums: StateFlow<List<Album>> = tracks.map { all ->
        all.groupBy { it.album }.values.map { albumTracks ->
            val first = albumTracks.first()
            Album(
                id = first.album,
                title = first.album,
                artist = first.artist,
                year = first.albumYear,
                tracks = albumTracks,
                artworkKey = first.artworkKey,
                artworkUri = first.artworkUri,
                ambientColor = first.ambientColor,
                secondaryAmbientColor = first.secondaryAmbientColor
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val artists: StateFlow<List<Artist>> = tracks.map { all ->
        all.groupBy { it.artist }.map { (name, list) ->
            Artist(
                name = name,
                trackCount = list.size,
                albumCount = list.map { it.album }.distinct().size,
                artworkKey = list.first().artworkKey,
                tracks = list
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val folders: StateFlow<List<FolderInfo>> = combine(tracks, folderExclusionMap) { all, rules ->
        all.groupBy { it.folderPath }.map { (path, list) ->
            val name = list.first().folderName
            FolderInfo(
                path = path,
                name = name,
                trackCount = list.size,
                totalDurationMs = list.sumOf { it.durationMs },
                tracks = list,
                isExcluded = rules[path] == true
            )
        }.sortedBy { it.name }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val listeningStats: StateFlow<ListeningStats> = tracks.map { all ->
        val totalPlays = all.sumOf { it.playCount }
        val totalMinutes = (all.sumOf { it.playCount * it.durationMs } / 60_000L).toInt()
        val favs = all.count { it.isFavorite }
        val hiRes = all.count { it.codec in listOf("FLAC", "ALAC", "WAV", "DSF", "AIFF") }
        val topTracks = all.sortedByDescending { it.playCount }.take(5)
        val topGenres = all.groupBy { it.genre }
            .map { (genre, list) -> genre to list.sumOf { it.playCount } }
            .sortedByDescending { it.second }
            .take(5)
        ListeningStats(totalPlays, totalMinutes, favs, hiRes, topTracks, topGenres)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ListeningStats())

    private val _selectedTab = MutableStateFlow(MainTab.HOME)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _overlayStack = MutableStateFlow<List<LumaOverlayScreen>>(emptyList())
    val overlayStack: StateFlow<List<LumaOverlayScreen>> = _overlayStack.asStateFlow()

    private val _activeHomeFilter = MutableStateFlow("For you")
    val activeHomeFilter: StateFlow<String> = _activeHomeFilter.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    private val _generatedBitmaps = MutableStateFlow<Map<String, Bitmap>>(emptyMap())
    val generatedBitmaps: StateFlow<Map<String, Bitmap>> = _generatedBitmaps.asStateFlow()

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()

    init {
        viewModelScope.launch {
            if (trackDao.count() == 0) {
                trackDao.insertTracks(LumaLibrarySeed.initialTracks().map { it.toEntity() })
                playlistDao.upsertPlaylist(
                    PlaylistEntity(
                        name = "Late night mix",
                        description = "Warm matte evening favorites",
                        trackIdsCsv = "seed_neon_monsoon,seed_green_room,seed_first_light,seed_saffron_dusk,seed_chann_di_raat"
                    )
                )
            }
            val initialTracks = trackDao.observeAllTracks().first().map { it.toDomain() }
            if (initialTracks.isNotEmpty() && playbackState.value.currentTrack == null) {
                val neonIdx = initialTracks.indexOfFirst { it.id == "seed_neon_monsoon" }.coerceAtLeast(0)
                playbackController.primeQueue(
                    tracks = initialTracks,
                    startIndex = neonIdx,
                    sourceName = "Night Drive",
                    autoPlay = false
                )
            }
        }
        viewModelScope.launch {
            dataStore.dspSettingsFlow.collect { playbackController.updateDspSettings(it) }
        }
        viewModelScope.launch {
            dataStore.playbackSettingsFlow.collect { playbackController.updatePlaybackSettings(it) }
        }
    }

    fun selectTab(tab: MainTab) {
        _selectedTab.value = tab
        _overlayStack.value = emptyList()
    }

    fun openOverlay(screen: LumaOverlayScreen) {
        if (screen == LumaOverlayScreen.None) {
            _overlayStack.value = emptyList()
            return
        }
        val current = _overlayStack.value
        if (current.lastOrNull() == screen) return
        _overlayStack.value = current + screen
    }

    fun popOverlay(): Boolean {
        val current = _overlayStack.value
        if (current.isEmpty()) return false
        _overlayStack.value = current.dropLast(1)
        return true
    }

    fun setHomeFilter(filter: String) {
        _activeHomeFilter.value = filter
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showToast(msg: String) {
        _statusMessage.value = msg
    }

    fun playTrack(track: Track, queue: List<Track> = tracks.value, sourceName: String = "Library") {
        val list = if (queue.isEmpty()) listOf(track) else queue
        val idx = list.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
        playbackController.primeQueue(list, idx, sourceName, autoPlay = true)
    }

    fun playShuffled(queue: List<Track>, sourceName: String) {
        if (queue.isEmpty()) return
        val shuffled = queue.shuffled()
        playbackController.primeQueue(shuffled, 0, sourceName, autoPlay = true)
        if (!playbackState.value.shuffleEnabled) {
            playbackController.toggleShuffle()
        }
    }

    fun toggleFavorite(trackId: String) {
        val target = tracks.value.firstOrNull { it.id == trackId } ?: return
        val nextFav = !target.isFavorite
        viewModelScope.launch {
            trackDao.setFavorite(trackId, nextFav)
            playbackController.updateCurrentTrackMetadata(target.copy(isFavorite = nextFav))
        }
    }

    fun updateTrackTags(trackId: String, title: String, artist: String, album: String, genre: String, year: Int) {
        viewModelScope.launch {
            trackDao.updateTags(trackId, title.trim(), artist.trim(), album.trim(), genre.trim(), year)
            tracks.value.firstOrNull { it.id == trackId }?.let { old ->
                playbackController.updateCurrentTrackMetadata(
                    old.copy(title = title.trim(), artist = artist.trim(), album = album.trim(), genre = genre.trim(), albumYear = year)
                )
            }
            _statusMessage.value = "Tags updated locally"
        }
    }

    fun applyGeneratedCoverArt(trackId: String, bitmap: Bitmap, uriString: String) {
        viewModelScope.launch {
            trackDao.updateArtworkUri(trackId, uriString)
            _generatedBitmaps.value = _generatedBitmaps.value + (trackId to bitmap)
            tracks.value.firstOrNull { it.id == trackId }?.let { old ->
                playbackController.updateCurrentTrackMetadata(old.copy(artworkUri = uriString))
            }
            _statusMessage.value = "Applied custom cover art"
        }
    }

    fun updateTrackLyrics(trackId: String, lrcText: String) {
        viewModelScope.launch {
            trackDao.updateLyrics(trackId, lrcText)
            tracks.value.firstOrNull { it.id == trackId }?.let { old ->
                playbackController.updateCurrentTrackMetadata(old.copy(lrcContent = lrcText))
            }
            _statusMessage.value = "Lyrics saved"
        }
    }

    fun adjustLyricOffset(trackId: String, deltaMs: Long) {
        val track = tracks.value.firstOrNull { it.id == trackId } ?: return
        val updated = (track.lyricOffsetMs + deltaMs).coerceIn(-5_000L, 5_000L)
        viewModelScope.launch {
            trackDao.updateLyricOffset(trackId, updated)
            playbackController.updateCurrentTrackMetadata(track.copy(lyricOffsetMs = updated))
        }
    }

    fun createPlaylist(name: String, initialTrackId: String? = null) {
        if (name.isBlank()) return
        viewModelScope.launch {
            playlistDao.upsertPlaylist(
                PlaylistEntity(
                    name = name.trim(),
                    trackIdsCsv = initialTrackId.orEmpty()
                )
            )
            _statusMessage.value = "Playlist \"$name\" created"
        }
    }

    fun addTrackToPlaylist(playlistId: Long, trackId: String) {
        val existing = playlists.value.firstOrNull { it.id == playlistId } ?: return
        if (trackId in existing.trackIds) {
            _statusMessage.value = "Already in ${existing.name}"
            return
        }
        viewModelScope.launch {
            playlistDao.upsertPlaylist(
                PlaylistEntity(
                    id = existing.id,
                    name = existing.name,
                    description = existing.description,
                    trackIdsCsv = (existing.trackIds + trackId).joinToString(",")
                )
            )
            _statusMessage.value = "Added to ${existing.name}"
        }
    }

    fun deletePlaylist(id: Long) {
        viewModelScope.launch {
            playlistDao.deletePlaylist(id)
        }
    }

    fun toggleFolderExclusion(folderPath: String) {
        val currentlyExcluded = folderExclusionMap.value[folderPath] == true
        viewModelScope.launch {
            folderRuleDao.setRule(FolderRuleEntity(folderPath = folderPath, isExcluded = !currentlyExcluded))
        }
    }

    fun scanLocalDeviceAudio() {
        if (_isScanning.value) return
        viewModelScope.launch {
            _isScanning.value = true
            val minSec = playbackSettings.value.ignoreShortClipsSeconds
            val found = LocalMediaScanner.scanDeviceAudio(context, minSec)
            if (found.isNotEmpty()) {
                trackDao.insertTracks(found.map { it.toEntity() })
                _statusMessage.value = "Added ${found.size} local tracks"
            } else {
                _statusMessage.value = "No new local audio files found (showing library)"
            }
            _isScanning.value = false
        }
    }

    // Glass Lab Controls
    fun updateGlassConfig(transform: (GlassLabConfig) -> GlassLabConfig) {
        val updated = transform(glassConfig.value)
        viewModelScope.launch { dataStore.saveGlassConfig(updated) }
    }

    fun setMusicBarStyle(style: MusicBarStyle) {
        updateGlassConfig { it.copy(musicBarStyle = style) }
    }

    fun setNowPlayingLayout(layout: NowPlayingLayout) {
        updateGlassConfig { it.copy(nowPlayingLayout = layout) }
    }

    fun applyGlassPreset(preset: GlassThemePreset) {
        viewModelScope.launch {
            dataStore.saveGlassConfig(preset.config.copy(activePresetId = preset.id))
            _statusMessage.value = "Applied ${preset.name}"
        }
    }

    fun saveCurrentAsCustomPreset(name: String) {
        val label = name.trim().ifBlank { "Custom ${customPresets.value.size + 1}" }
        val newPreset = GlassThemePreset(
            id = "custom_${System.currentTimeMillis()}",
            name = label,
            description = "Saved matte preset",
            config = glassConfig.value,
            isCustom = true
        )
        viewModelScope.launch {
            dataStore.saveCustomPresets(customPresets.value + newPreset)
            _statusMessage.value = "Saved preset \"$label\""
        }
    }

    fun resetGlassLab() {
        val defaultPreset = bundledPresets.firstOrNull()
        val cfg = defaultPreset?.config ?: GlassLabConfig()
        viewModelScope.launch {
            dataStore.saveGlassConfig(cfg)
            _statusMessage.value = "Reset to Classic Matte Slate"
        }
    }

    // DSP / Equalizer Controls
    fun updateDsp(transform: (DspSettings) -> DspSettings) {
        val updated = transform(dspSettings.value)
        viewModelScope.launch { dataStore.saveDspSettings(updated) }
    }

    fun selectEqPreset(presetName: String) {
        val current = dspSettings.value
        val b5 = EqPresets.presets5[presetName] ?: current.bands5
        val b10 = EqPresets.presets10[presetName] ?: current.bands10
        updateDsp {
            it.copy(activePreset = presetName, bands5 = b5, bands10 = b10)
        }
    }

    fun setEqBand(index: Int, normValue: Float) {
        val clamped = normValue.coerceIn(-1f, 1f)
        updateDsp { s ->
            if (s.isTenBandMode) {
                val updated = s.bands10.toMutableList()
                if (index in updated.indices) updated[index] = clamped
                s.copy(bands10 = updated, activePreset = "Custom")
            } else {
                val updated = s.bands5.toMutableList()
                if (index in updated.indices) updated[index] = clamped
                s.copy(bands5 = updated, activePreset = "Custom")
            }
        }
    }

    // Playback Settings
    fun updatePlaybackSettings(transform: (PlaybackSettings) -> PlaybackSettings) {
        val updated = transform(playbackSettings.value)
        viewModelScope.launch { dataStore.savePlaybackSettings(updated) }
    }

    fun buildBackupJson(): String {
        val root = JSONObject()
        root.put("app", "Luma")
        root.put("version", 1)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("glassConfig", JSONObject(glassConfig.value.toJsonString()))
        val plArr = JSONArray()
        playlists.value.forEach { pl ->
            plArr.put(JSONObject().apply {
                put("name", pl.name)
                put("tracks", pl.trackIds.joinToString(","))
            })
        }
        root.put("playlists", plArr)
        root.put("eqPreset", dspSettings.value.activePreset)
        return root.toString(2)
    }

    override fun onCleared() {
        playbackController.release()
        super.onCleared()
    }
}
