package com.example.core.audio

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * Generates warm, calm ambient electric-piano/pad WAV loops cached locally
 * so ExoPlayer plays real audio with live seek, DSP EQ, bass boost, and sleep fade-out
 * for showcase tracks when the device has no user MP3/FLAC files yet.
 */
object AmbientToneGenerator {
    private const val SAMPLE_RATE = 22050
    private val CHORD_BANKS = listOf(
        floatArrayOf(220.0f, 261.63f, 329.63f, 392.0f), // Am7
        floatArrayOf(174.61f, 220.0f, 261.63f, 329.63f), // Fmaj7
        floatArrayOf(196.0f, 246.94f, 293.66f, 392.0f), // G6
        floatArrayOf(164.81f, 196.0f, 246.94f, 293.66f)  // Em7
    )

    suspend fun getOrCreateAudioFile(
        context: Context,
        trackId: String,
        durationMs: Long
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "luma_audio").apply { mkdirs() }
        val file = File(dir, "${trackId.replace(Regex("[^a-zA-Z0-9_]"), "_")}.wav")
        if (file.exists() && file.length() > 1024L) {
            return@withContext file
        }

        val clampedSec = (durationMs / 1000L).coerceIn(18L, 60L).toInt()
        val totalSamples = SAMPLE_RATE * clampedSec
        val dataSize = totalSamples * 2
        val seedOffset = abs(trackId.hashCode() % 4)
        val pitchFactor = when (abs(trackId.hashCode() % 5)) {
            0 -> 1.0f
            1 -> 0.89f
            2 -> 1.12f
            3 -> 0.94f
            else -> 1.06f
        }

        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(36 + dataSize)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16) // PCM chunk size
            putShort(1) // PCM format
            putShort(1) // mono
            putInt(SAMPLE_RATE)
            putInt(SAMPLE_RATE * 2)
            putShort(2) // block align
            putShort(16) // bits per sample
            put("data".toByteArray())
            putInt(dataSize)
        }.array()

        val pcmBuffer = ByteBuffer.allocate(dataSize).order(ByteOrder.LITTLE_ENDIAN)
        val chordLengthSamples = SAMPLE_RATE * 6

        for (i in 0 until totalSamples) {
            val chordIdx = ((i / chordLengthSamples) + seedOffset) % CHORD_BANKS.size
            val localPos = (i % chordLengthSamples).toFloat() / chordLengthSamples.toFloat()
            val env = sin(localPos * PI).toFloat().coerceIn(0f, 1f)
            val t = i.toDouble() / SAMPLE_RATE.toDouble()
            val chord = CHORD_BANKS[chordIdx]

            var sample = 0.0
            for (c in chord.indices) {
                val freq = chord[c] * pitchFactor
                sample += sin(2.0 * PI * freq * t) * 0.16
                sample += sin(2.0 * PI * (freq * 0.5) * t) * 0.07
            }
            // Gentle breathing shimmer
            val lfo = 0.72 + 0.28 * sin(2.0 * PI * 0.35 * t)
            val fadeEdge = when {
                i < SAMPLE_RATE -> i.toFloat() / SAMPLE_RATE
                i > totalSamples - SAMPLE_RATE -> (totalSamples - i).toFloat() / SAMPLE_RATE
                else -> 1f
            }
            val finalSample = (sample * env * lfo * fadeEdge * 0.55)
                .coerceIn(-0.98, 0.98)
            pcmBuffer.putShort((finalSample * Short.MAX_VALUE).toInt().toShort())
        }

        FileOutputStream(file).use { out ->
            out.write(header)
            out.write(pcmBuffer.array())
        }
        file
    }

    fun generateWaveformForTrack(trackId: String, bars: Int = 46): List<Float> {
        val seed = abs(trackId.hashCode())
        return List(bars) { idx ->
            val phase1 = sin((idx + seed % 13) * 0.42)
            val phase2 = sin((idx + seed % 7) * 0.18 + 1.1)
            val arch = sin((idx.toDouble() / (bars - 1).coerceAtLeast(1)) * PI)
            (0.20f + 0.72f * abs(phase1 * phase2).toFloat() * (0.45f + 0.55f * arch.toFloat()))
                .coerceIn(0.18f, 1f)
        }
    }
}
