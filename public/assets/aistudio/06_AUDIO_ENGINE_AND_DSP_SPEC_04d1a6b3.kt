package com.luma.music.core.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.session.MediaLibraryService
import androidx.media3.session.MediaSession
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Pro DSP Controller for Luma Sound Studio.
 * Binds to ExoPlayer's audioSessionId and manages Equalizer, BassBoost,
 * 3D Virtualizer/Surround, and LoudnessEnhancer without audio pops.
 */
@Singleton
class AudioEffectsController @Inject constructor() {

    data class DspState(
        val enabled: Boolean = false,
        val activePresetName: String = "Custom",
        val bandLevelsMb: List<Short> = emptyList(),
        val bandFrequenciesHz: List<Int> = emptyList(),
        val minBandLevelMb: Short = -1500,
        val maxBandLevelMb: Short = 1500,
        val bassBoostPercent: Int = 40,
        val surroundPercent: Int = 25,
        val loudnessPercent: Int = 15
    )

    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null

    private val _dspState = MutableStateFlow(DspState())
    val dspState: StateFlow<DspState> = _dspState.asStateFlow()

    fun attachToAudioSession(audioSessionId: Int) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        release()

        runCatching {
            equalizer = Equalizer(0, audioSessionId).apply {
                enabled = _dspState.value.enabled
            }
            bassBoost = BassBoost(0, audioSessionId).apply {
                enabled = _dspState.value.enabled
                if (strengthSupported) setStrength((_dspState.value.bassBoostPercent * 10).toShort())
            }
            virtualizer = Virtualizer(0, audioSessionId).apply {
                enabled = _dspState.value.enabled
                if (strengthSupported) setStrength((_dspState.value.surroundPercent * 10).toShort())
            }
            loudnessEnhancer = LoudnessEnhancer(audioSessionId).apply {
                enabled = _dspState.value.enabled
                setTargetGain(_dspState.value.loudnessPercent * 12) // up to 1200 mB
            }

            equalizer?.let { eq ->
                val range = eq.bandLevelRange
                val count = eq.numberOfBands.toInt()
                val freqs = (0 until count).map { eq.getCenterFreq(it.toShort()) / 1000 }
                val levels = (0 until count).map { eq.getBandLevel(it.toShort()) }
                _dspState.value = _dspState.value.copy(
                    bandFrequenciesHz = freqs,
                    bandLevelsMb = levels,
                    minBandLevelMb = range[0],
                    maxBandLevelMb = range[1]
                )
            }
        }
    }

    fun setMasterEnabled(enabled: Boolean) {
        equalizer?.enabled = enabled
        bassBoost?.enabled = enabled
        virtualizer?.enabled = enabled
        loudnessEnhancer?.enabled = enabled
        _dspState.value = _dspState.value.copy(enabled = enabled)
    }

    fun setBandLevel(bandIndex: Int, levelMb: Short) {
        equalizer?.let { eq ->
            val clamped = levelMb.coerceIn(_dspState.value.minBandLevelMb, _dspState.value.maxBandLevelMb)
            eq.setBandLevel(bandIndex.toShort(), clamped)
            val updated = _dspState.value.bandLevelsMb.toMutableList()
            if (bandIndex in updated.indices) updated[bandIndex] = clamped
            _dspState.value = _dspState.value.copy(bandLevelsMb = updated, activePresetName = "Custom")
        }
    }

    fun setBassBoost(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        bassBoost?.let { if (it.strengthSupported) it.setStrength((clamped * 10).toShort()) }
        _dspState.value = _dspState.value.copy(bassBoostPercent = clamped)
    }

    fun setSurround(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        virtualizer?.let { if (it.strengthSupported) it.setStrength((clamped * 10).toShort()) }
        _dspState.value = _dspState.value.copy(surroundPercent = clamped)
    }

    fun setLoudness(percent: Int) {
        val clamped = percent.coerceIn(0, 100)
        loudnessEnhancer?.setTargetGain(clamped * 12)
        _dspState.value = _dspState.value.copy(loudnessPercent = clamped)
    }

    fun release() {
        runCatching { equalizer?.release() }
        runCatching { bassBoost?.release() }
        runCatching { virtualizer?.release() }
        runCatching { loudnessEnhancer?.release() }
        equalizer = null
        bassBoost = null
        virtualizer = null
        loudnessEnhancer = null
    }
}

/**
 * Smart Sleep Timer with smooth 10-second volume fade-out.
 */
@Singleton
class SleepTimerManager @Inject constructor() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var timerJob: Job? = null

    private val _remainingMs = MutableStateFlow<Long?>(null)
    val remainingMs: StateFlow<Long?> = _remainingMs.asStateFlow()

    fun start(durationMinutes: Int, player: Player) {
        cancel(player)
        val totalMs = durationMinutes * 60_000L
        val originalVolume = player.volume
        timerJob = scope.launch {
            var left = totalMs
            while (left > 0) {
                _remainingMs.value = left
                if (left <= 10_000L) {
                    player.volume = (originalVolume * (left / 10_000f)).coerceIn(0f, 1f)
                }
                delay(500L)
                left -= 500L
            }
            player.pause()
            player.volume = originalVolume
            _remainingMs.value = null
        }
    }

    fun cancel(player: Player? = null) {
        timerJob?.cancel()
        timerJob = null
        _remainingMs.value = null
        player?.volume = 1f
    }
}

/**
 * Foreground Media3 Playback Service powering Lock Screen, Notification,
 * Bluetooth AVRCP, and Android Auto.
 */
@AndroidEntryPoint
class LumaPlaybackService : MediaLibraryService() {

    @Inject lateinit var dspController: AudioEffectsController
    private var mediaLibrarySession: MediaLibrarySession? = null
    private lateinit var player: ExoPlayer

    override fun onCreate() {
        super.onCreate()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(C.USAGE_MEDIA)
            .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
            .build()

        player = ExoPlayer.Builder(this)
            .setAudioAttributes(audioAttributes, true)
            .setHandleAudioBecomingNoisy(true) // Auto-pause on headset/BT disconnect
            .setWakeMode(C.WAKE_MODE_LOCAL)
            .build()

        player.addListener(object : Player.Listener {
            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                dspController.attachToAudioSession(audioSessionId)
            }
        })

        mediaLibrarySession = MediaLibrarySession.Builder(
            this,
            player,
            object : MediaLibrarySession.Callback {}
        ).build()
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaLibrarySession? =
        mediaLibrarySession

    override fun onDestroy() {
        dspController.release()
        mediaLibrarySession?.run {
            player.release()
            release()
            mediaLibrarySession = null
        }
        super.onDestroy()
    }
}
