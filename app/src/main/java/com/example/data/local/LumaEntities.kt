package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.Track

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val album: String,
    val albumYear: Int,
    val genre: String,
    val folderName: String,
    val folderPath: String,
    val durationMs: Long,
    val uri: String,
    val artworkKey: String,
    val artworkUri: String?,
    val codec: String,
    val sampleRateHz: Int,
    val bitDepth: Int,
    val bitrateKbps: Int,
    val isFavorite: Boolean,
    val playCount: Int,
    val dateAddedMs: Long,
    val lastPlayedMs: Long,
    val lrcContent: String,
    val lyricOffsetMs: Long,
    val ambientHex: String,
    val secondaryAmbientHex: String,
    val moodTagsCsv: String,
    val isLocalFile: Boolean
) {
    fun toDomain(): Track = Track(
        id = id,
        title = title,
        artist = artist,
        album = album,
        albumYear = albumYear,
        genre = genre,
        folderName = folderName,
        folderPath = folderPath,
        durationMs = durationMs,
        uri = uri,
        artworkKey = artworkKey,
        artworkUri = artworkUri,
        codec = codec,
        sampleRateHz = sampleRateHz,
        bitDepth = bitDepth,
        bitrateKbps = bitrateKbps,
        isFavorite = isFavorite,
        playCount = playCount,
        dateAddedMs = dateAddedMs,
        lastPlayedMs = lastPlayedMs,
        lrcContent = lrcContent,
        lyricOffsetMs = lyricOffsetMs,
        ambientHex = ambientHex,
        secondaryAmbientHex = secondaryAmbientHex,
        moodTags = moodTagsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() },
        isLocalFile = isLocalFile
    )
}

fun Track.toEntity(): TrackEntity = TrackEntity(
    id = id,
    title = title,
    artist = artist,
    album = album,
    albumYear = albumYear,
    genre = genre,
    folderName = folderName,
    folderPath = folderPath,
    durationMs = durationMs,
    uri = uri,
    artworkKey = artworkKey,
    artworkUri = artworkUri,
    codec = codec,
    sampleRateHz = sampleRateHz,
    bitDepth = bitDepth,
    bitrateKbps = bitrateKbps,
    isFavorite = isFavorite,
    playCount = playCount,
    dateAddedMs = dateAddedMs,
    lastPlayedMs = lastPlayedMs,
    lrcContent = lrcContent,
    lyricOffsetMs = lyricOffsetMs,
    ambientHex = ambientHex,
    secondaryAmbientHex = secondaryAmbientHex,
    moodTagsCsv = moodTags.joinToString(","),
    isLocalFile = isLocalFile
)

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val trackIdsCsv: String = ""
)

@Entity(tableName = "folder_rules")
data class FolderRuleEntity(
    @PrimaryKey val folderPath: String,
    val isExcluded: Boolean
)

@Entity(tableName = "play_history")
data class PlayHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val trackId: String,
    val playedAtMs: Long,
    val durationListenedMs: Long
)
