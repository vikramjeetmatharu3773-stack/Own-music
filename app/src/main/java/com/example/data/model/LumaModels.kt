package com.example.data.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.example.core.designsystem.artworkResForKey

enum class RepeatMode { OFF, ALL, ONE }

@Immutable
data class LyricLine(
    val timestampMs: Long,
    val text: String,
    val wordTimestamps: List<Pair<Long, String>> = emptyList()
)

@Immutable
data class Track(
    val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumYear: Int = 2025,
    val genre: String = "Ambient",
    val folderName: String = "Music",
    val folderPath: String = "Internal storage > Music",
    val durationMs: Long,
    val uri: String = "",
    val artworkKey: String = "monsoon",
    val artworkUri: String? = null,
    val codec: String = "FLAC",
    val sampleRateHz: Int = 44100,
    val bitDepth: Int = 16,
    val bitrateKbps: Int = 920,
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val dateAddedMs: Long = 0L,
    val lastPlayedMs: Long = 0L,
    val lrcContent: String = "",
    val lyricOffsetMs: Long = 0L,
    val ambientHex: String = "#3B425E",
    val secondaryAmbientHex: String = "#6C564A",
    val moodTags: List<String> = listOf("For you"),
    val isLocalFile: Boolean = false
) {
    val artworkRes: Int
        get() = artworkResForKey(artworkKey)

    val codecBadgeText: String
        get() {
            val khz = if (sampleRateHz % 1000 == 0) {
                "${sampleRateHz / 1000} kHz"
            } else {
                String.format("%.1f kHz", sampleRateHz / 1000f)
            }
            return "$codec • $khz"
        }

    val ambientColor: Color
        get() = runCatching { Color(android.graphics.Color.parseColor(ambientHex)) }
            .getOrDefault(Color(0xFF3B425E))

    val secondaryAmbientColor: Color
        get() = runCatching { Color(android.graphics.Color.parseColor(secondaryAmbientHex)) }
            .getOrDefault(Color(0xFF6C564A))
}

@Immutable
data class Album(
    val id: String,
    val title: String,
    val artist: String,
    val year: Int,
    val tracks: List<Track>,
    val artworkKey: String,
    val artworkUri: String?,
    val ambientColor: Color,
    val secondaryAmbientColor: Color
) {
    val artworkRes: Int get() = artworkResForKey(artworkKey)
}

@Immutable
data class Artist(
    val name: String,
    val trackCount: Int,
    val albumCount: Int,
    val artworkKey: String,
    val tracks: List<Track>
)

@Immutable
data class FolderInfo(
    val path: String,
    val name: String,
    val trackCount: Int,
    val totalDurationMs: Long,
    val tracks: List<Track>,
    val isExcluded: Boolean = false
)

@Immutable
data class Playlist(
    val id: Long,
    val name: String,
    val description: String = "",
    val trackIds: List<String> = emptyList(),
    val isSmart: Boolean = false
)

@Immutable
data class EqBand(
    val freqHz: Int,
    val label: String,
    val levelNorm: Float // -1f..1f mapping to -15dB..+15dB
)

@Immutable
data class DspSettings(
    val enabled: Boolean = true,
    val activePreset: String = "Custom",
    val isTenBandMode: Boolean = false,
    val bands5: List<Float> = listOf(0.45f, 0.25f, -0.08f, 0.12f, 0.36f),
    val bands10: List<Float> = listOf(0.50f, 0.42f, 0.28f, 0.10f, -0.06f, 0.0f, 0.12f, 0.22f, 0.34f, 0.38f),
    val bassBoostPercent: Int = 40,
    val surroundPercent: Int = 25,
    val loudnessPercent: Int = 15,
    val stereoBalance: Float = 0f, // -1f L .. 1f R
    val monoDownmix: Boolean = false,
    val outputProfile: String = "Speaker" // Speaker / Wired / Bluetooth
)

@Immutable
data class PlaybackSettings(
    val gaplessPlayback: Boolean = true,
    val crossfadeSeconds: Int = 4,
    val replayGainMode: String = "Track",
    val skipSilence: Boolean = false,
    val playbackSpeed: Float = 1.0f,
    val pitchShift: Float = 1.0f,
    val ignoreShortClipsSeconds: Int = 30,
    val includeSubfolders: Boolean = true,
    val autoPauseDisconnect: Boolean = true
)

@Immutable
data class ListeningStats(
    val totalPlays: Int = 0,
    val totalMinutes: Int = 0,
    val favoriteCount: Int = 0,
    val hiResCount: Int = 0,
    val topTracks: List<Track> = emptyList(),
    val topGenres: List<Pair<String, Int>> = emptyList()
)

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSeconds / 3600L
    val minutes = (totalSeconds % 3600L) / 60L
    val seconds = totalSeconds % 60L
    return if (hours > 0) {
        String.format("%d h %02d m", hours, minutes)
    } else {
        String.format("%d:%02d", minutes, seconds)
    }
}

fun formatDurationShort(ms: Long): String {
    val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
    val minutes = totalSeconds / 60L
    val seconds = totalSeconds % 60L
    return String.format("%d:%02d", minutes, seconds)
}
