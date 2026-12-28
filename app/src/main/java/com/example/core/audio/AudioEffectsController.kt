package com.example.core.audio

import android.media.audiofx.BassBoost
import android.media.audiofx.Equalizer
import android.media.audiofx.LoudnessEnhancer
import android.media.audiofx.Virtualizer
import androidx.media3.common.C
import com.example.data.model.DspSettings

object EqPresets {
    val bands5Labels = listOf("60", "230", "910", "3.6k", "14k")
    val bands10Labels = listOf("31", "62", "125", "250", "500", "1k", "2k", "4k", "8k", "16k")

    val presets5: Map<String, List<Float>> = linkedMapOf(
        "Custom" to listOf(0.45f, 0.25f, -0.08f, 0.12f, 0.36f),
        "Bass" to listOf(0.75f, 0.55f, 0.05f, -0.10f, 0.10f),
        "Vocal" to listOf(-0.20f, 0.10f, 0.58f, 0.45f, 0.12f),
        "Flat" to listOf(0.0f, 0.0f, 0.0f, 0.0f, 0.0f),
        "Punjabi Beats" to listOf(0.70f, 0.48f, -0.05f, 0.32f, 0.52f),
        "Late Night" to listOf(0.32f, 0.18f, -0.18f, -0.08f, 0.14f),
        "Acoustic" to listOf(0.22f, 0.18f, 0.26f, 0.38f, 0.30f),
        "Lecture" to listOf(-0.45f, -0.15f, 0.62f, 0.50f, -0.10f)
    )

    val presets10: Map<String, List<Float>> = linkedMapOf(
        "Custom" to listOf(0.50f, 0.42f, 0.28f, 0.10f, -0.06f, 0.0f, 0.12f, 0.22f, 0.34f, 0.38f),
        "Bass" to listOf(0.80f, 0.72f, 0.55f, 0.32f, 0.08f, -0.05f, -0.08f, 0.02f, 0.10f, 0.12f),
        "Vocal" to listOf(-0.28f, -0.18f, 0.02f, 0.18f, 0.50f, 0.60f, 0.50f, 0.32f, 0.15f, 0.05f),
        "Flat" to List(10) { 0f },
        "Punjabi Beats" to listOf(0.74f, 0.64f, 0.46f, 0.18f, -0.06f, 0.05f, 0.24f, 0.38f, 0.52f, 0.56f),
        "Late Night" to listOf(0.35f, 0.28f, 0.18f, 0.04f, -0.16f, -0.14f, -0.08f, 0.0f, 0.12f, 0.16f),
        "Acoustic" to listOf(0.18f, 0.22f, 0.20f, 0.14f, 0.22f, 0.30f, 0.36f, 0.38f, 0.30f, 0.24f),
        "Lecture" to listOf(-0.55f, -0.45f, -0.20f, 0.08f, 0.52f, 0.64f, 0.54f, 0.35f, -0.08f, -0.20f)
    )
}

class AudioEffectsController {
    private var equalizer: Equalizer? = null
    private var bassBoost: BassBoost? = null
    private var virtualizer: Virtualizer? = null
    private var loudnessEnhancer: LoudnessEnhancer? = null
    private var lastSettings: DspSettings = DspSettings()

    fun attachToAudioSession(audioSessionId: Int, settings: DspSettings = lastSettings) {
        if (audioSessionId == C.AUDIO_SESSION_ID_UNSET || audioSessionId == 0) return
        lastSettings = settings
        release()
        runCatching {
            equalizer = Equalizer(0, audioSessionId)
            bassBoost = BassBoost(0, audioSessionId)
            virtualizer = Virtualizer(0, audioSessionId)
            loudnessEnhancer = LoudnessEnhancer(audioSessionId)
            applySettings(settings)
        }
    }

    fun applySettings(settings: DspSettings) {
        lastSettings = settings
        runCatching {
            equalizer?.let { eq ->
                eq.enabled = settings.enabled
                val range = eq.bandLevelRange
                val minMb = range[0]
                val maxMb = range[1]
                val hwBands = eq.numberOfBands.toInt()
                val sourceBands = if (settings.isTenBandMode) settings.bands10 else settings.bands5
                for (i in 0 until hwBands) {
                    val mappedIdx = ((i.toFloat() / hwBands.coerceAtLeast(1)) * sourceBands.size)
                        .toInt()
                        .coerceIn(0, sourceBands.lastIndex)
                    val norm = sourceBands[mappedIdx].coerceIn(-1f, 1f)
                    val mb = ((norm + 1f) / 2f * (maxMb - minMb) + minMb).toInt()
                        .coerceIn(minMb.toInt(), maxMb.toInt())
                        .toShort()
                    eq.setBandLevel(i.toShort(), mb)
                }
            }
            bassBoost?.let { bb ->
                bb.enabled = settings.enabled
                if (bb.strengthSupported) {
                    bb.setStrength((settings.bassBoostPercent * 10).coerceIn(0, 1000).toShort())
                }
            }
            virtualizer?.let { v ->
                v.enabled = settings.enabled
                if (v.strengthSupported) {
                    v.setStrength((settings.surroundPercent * 10).coerceIn(0, 1000).toShort())
                }
            }
            loudnessEnhancer?.let { le ->
                le.enabled = settings.enabled
                le.setTargetGain((settings.loudnessPercent * 12).coerceIn(0, 1200))
            }
        }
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
