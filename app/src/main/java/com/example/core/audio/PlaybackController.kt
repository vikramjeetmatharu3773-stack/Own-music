package com.example.core.audio

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.example.data.model.DspSettings
import com.example.data.model.PlaybackSettings
import com.example.data.model.RepeatMode
import com.example.data.model.Track
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val currentTrack: Track? = null,
    val queue: List<Track> = emptyList(),
    val queueIndex: Int = 0,
    val queueSourceName: String = "Night Drive",
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 54_000L,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.OFF,
    val waveformBars: List<Float> = emptyList(),
    val abLoopStartMs: Long? = null,
    val abLoopEndMs: Long? = null
) {
    val progress: Float
        get() = if (durationMs > 0L) (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) else 0f
}

class PlaybackController(
    private val context: Context,
    val dspController: AudioEffectsController,
    val sleepTimerManager: SleepTimerManager,
    private val onTrackStarted: (Track) -> Unit
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var progressJob: Job? = null
    private var loadJob: Job? = null

    private var player: ExoPlayer? = null
    private var playbackSettings: PlaybackSettings = PlaybackSettings()
    private var dspSettings: DspSettings = DspSettings()

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    init {
        initializePlayer()
    }

    private fun initializePlayer() {
        runCatching {
            val attrs = AudioAttributes.Builder()
                .setUsage(C.USAGE_MEDIA)
                .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                .build()

            player = ExoPlayer.Builder(context)
                .setAudioAttributes(attrs, true)
                .setHandleAudioBecomingNoisy(true)
                .build()
                .apply {
                    addListener(object : Player.Listener {
                        override fun onIsPlayingChanged(isPlaying: Boolean) {
                            _state.value = _state.value.copy(isPlaying = isPlaying)
                            if (isPlaying) startProgressLoop() else stopProgressLoop()
                        }

                        override fun onPlaybackStateChanged(playbackState: Int) {
                            if (playbackState == Player.STATE_READY) {
                                val realDur = duration.takeIf { it > 0L }
                                    ?: _state.value.currentTrack?.durationMs
                                    ?: 54_000L
                                _state.value = _state.value.copy(durationMs = realDur)
                            } else if (playbackState == Player.STATE_ENDED) {
                                if (sleepTimerManager.consumeEndOfTrack()) {
                                    pause()
                                } else {
                                    when (_state.value.repeatMode) {
                                        RepeatMode.ONE -> {
                                            seekTo(0L)
                                            play()
                                        }
                                        RepeatMode.ALL -> next()
                                        RepeatMode.OFF -> {
                                            val s = _state.value
                                            if (s.queueIndex < s.queue.lastIndex) next() else pause()
                                        }
                                    }
                                }
                            }
                        }

                        override fun onAudioSessionIdChanged(audioSessionId: Int) {
                            dspController.attachToAudioSession(audioSessionId, dspSettings)
                        }
                    })
                }
        }.onFailure { e ->
            Log.e("PlaybackController", "ExoPlayer init failed", e)
        }
    }

    fun primeQueue(tracks: List<Track>, startIndex: Int = 0, sourceName: String = "Night Drive", autoPlay: Boolean = false) {
        if (tracks.isEmpty()) return
        val safeIdx = startIndex.coerceIn(0, tracks.lastIndex)
        val track = tracks[safeIdx]
        _state.value = _state.value.copy(
            currentTrack = track,
            queue = tracks,
            queueIndex = safeIdx,
            queueSourceName = sourceName,
            durationMs = track.durationMs,
            positionMs = 0L,
            waveformBars = AmbientToneGenerator.generateWaveformForTrack(track.id),
            abLoopStartMs = null,
            abLoopEndMs = null
        )
        prepareTrack(track, autoPlay)
    }

    fun playTrackFromQueue(index: Int) {
        val q = _state.value.queue
        if (index !in q.indices) return
        val track = q[index]
        _state.value = _state.value.copy(
            currentTrack = track,
            queueIndex = index,
            durationMs = track.durationMs,
            positionMs = 0L,
            waveformBars = AmbientToneGenerator.generateWaveformForTrack(track.id),
            abLoopStartMs = null,
            abLoopEndMs = null
        )
        prepareTrack(track, true)
    }

    private fun prepareTrack(track: Track, autoPlay: Boolean) {
        loadJob?.cancel()
        loadJob = scope.launch {
            val uri = if (track.isLocalFile && track.uri.isNotBlank()) {
                Uri.parse(track.uri)
            } else {
                val wav = AmbientToneGenerator.getOrCreateAudioFile(context, track.id, track.durationMs)
                Uri.fromFile(wav)
            }
            val mediaItem = MediaItem.Builder()
                .setMediaId(track.id)
                .setUri(uri)
                .setMediaMetadata(
                    MediaMetadata.Builder()
                        .setTitle(track.title)
                        .setArtist(track.artist)
                        .setAlbumTitle(track.album)
                        .build()
                )
                .build()

            player?.let { p ->
                p.setMediaItem(mediaItem)
                p.playbackParameters = PlaybackParameters(playbackSettings.playbackSpeed, playbackSettings.pitchShift)
                p.skipSilenceEnabled = playbackSettings.skipSilence
                p.prepare()
                p.playWhenReady = autoPlay
                if (autoPlay) {
                    onTrackStarted(track)
                }
            } ?: run {
                // Headless / test environment fallback progress state
                _state.value = _state.value.copy(isPlaying = autoPlay)
            }
        }
    }

    fun togglePlayPause() {
        val p = player ?: return
        if (p.isPlaying) {
            p.pause()
        } else {
            if (p.playbackState == Player.STATE_IDLE || p.mediaItemCount == 0) {
                _state.value.currentTrack?.let { prepareTrack(it, true) }
            } else {
                p.play()
            }
        }
    }

    fun play() {
        player?.play()
    }

    fun pause() {
        player?.pause()
    }

    fun seekToFraction(fraction: Float) {
        val target = (_state.value.durationMs * fraction.coerceIn(0f, 1f)).toLong()
        seekTo(target)
    }

    fun seekTo(positionMs: Long) {
        val clamped = positionMs.coerceIn(0L, _state.value.durationMs)
        player?.seekTo(clamped)
        _state.value = _state.value.copy(positionMs = clamped)
    }

    fun next() {
        val s = _state.value
        if (s.queue.isEmpty()) return
        val nextIndex = if (s.shuffleEnabled && s.queue.size > 1) {
            val candidates = s.queue.indices.filter { it != s.queueIndex }
            candidates.random()
        } else {
            (s.queueIndex + 1) % s.queue.size
        }
        playTrackFromQueue(nextIndex)
    }

    fun previous() {
        val s = _state.value
        if (s.queue.isEmpty()) return
        if (s.positionMs > 4_000L) {
            seekTo(0L)
            return
        }
        val prevIndex = if (s.queueIndex - 1 < 0) s.queue.lastIndex else s.queueIndex - 1
        playTrackFromQueue(prevIndex)
    }

    fun toggleShuffle() {
        _state.value = _state.value.copy(shuffleEnabled = !_state.value.shuffleEnabled)
    }

    fun cycleRepeatMode() {
        val nextMode = when (_state.value.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        _state.value = _state.value.copy(repeatMode = nextMode)
    }

    fun addToQueueNext(track: Track) {
        val current = _state.value.queue.toMutableList()
        val insertIdx = (_state.value.queueIndex + 1).coerceAtMost(current.size)
        current.add(insertIdx, track)
        _state.value = _state.value.copy(queue = current)
    }

    fun removeFromQueue(index: Int) {
        val current = _state.value.queue.toMutableList()
        if (index !in current.indices || current.size <= 1) return
        current.removeAt(index)
        val newIdx = when {
            index < _state.value.queueIndex -> _state.value.queueIndex - 1
            index >= current.size -> current.lastIndex
            else -> _state.value.queueIndex
        }
        _state.value = _state.value.copy(queue = current, queueIndex = newIdx)
    }

    fun moveQueueItem(fromIndex: Int, toIndex: Int) {
        val current = _state.value.queue.toMutableList()
        if (fromIndex !in current.indices || toIndex !in current.indices) return
        val item = current.removeAt(fromIndex)
        current.add(toIndex, item)
        val currentId = _state.value.currentTrack?.id
        val newCurrentIdx = current.indexOfFirst { it.id == currentId }.coerceAtLeast(0)
        _state.value = _state.value.copy(queue = current, queueIndex = newCurrentIdx)
    }

    fun toggleAbLoopPoint() {
        val s = _state.value
        when {
            s.abLoopStartMs == null -> _state.value = s.copy(abLoopStartMs = s.positionMs)
            s.abLoopEndMs == null -> {
                val end = s.positionMs.coerceAtLeast(s.abLoopStartMs + 1000L)
                _state.value = s.copy(abLoopEndMs = end)
            }
            else -> _state.value = s.copy(abLoopStartMs = null, abLoopEndMs = null)
        }
    }

    fun startSleepTimer(minutes: Int) {
        sleepTimerManager.start(
            durationMinutes = minutes,
            onVolumeChange = { vol -> player?.volume = vol },
            onFinishPause = { pause() }
        )
    }

    fun enableEndOfTrackSleep() {
        sleepTimerManager.enableEndOfTrack()
    }

    fun cancelSleepTimer() {
        sleepTimerManager.cancel { vol -> player?.volume = vol }
    }

    fun updatePlaybackSettings(settings: PlaybackSettings) {
        playbackSettings = settings
        player?.let { p ->
            p.playbackParameters = PlaybackParameters(settings.playbackSpeed, settings.pitchShift)
            p.skipSilenceEnabled = settings.skipSilence
        }
    }

    fun updateDspSettings(settings: DspSettings) {
        dspSettings = settings
        dspController.applySettings(settings)
    }

    fun updateCurrentTrackMetadata(updated: Track) {
        val newQueue = _state.value.queue.map { if (it.id == updated.id) updated else it }
        val newCurrent = if (_state.value.currentTrack?.id == updated.id) updated else _state.value.currentTrack
        _state.value = _state.value.copy(currentTrack = newCurrent, queue = newQueue)
    }

    private fun startProgressLoop() {
        if (progressJob?.isActive == true) return
        progressJob = scope.launch {
            while (true) {
                player?.let { p ->
                    val pos = p.currentPosition.coerceAtLeast(0L)
                    val s = _state.value
                    val loopStart = s.abLoopStartMs
                    val loopEnd = s.abLoopEndMs
                    if (loopStart != null && loopEnd != null && pos >= loopEnd) {
                        p.seekTo(loopStart)
                        _state.value = s.copy(positionMs = loopStart)
                    } else {
                        _state.value = s.copy(positionMs = pos)
                    }
                }
                delay(180L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    fun release() {
        stopProgressLoop()
        loadJob?.cancel()
        sleepTimerManager.cancel(null)
        dspController.release()
        player?.release()
        player = null
    }
}
