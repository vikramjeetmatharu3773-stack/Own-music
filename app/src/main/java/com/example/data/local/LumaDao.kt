package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackDao {
    @Query("SELECT * FROM tracks ORDER BY dateAddedMs DESC")
    fun observeAllTracks(): Flow<List<TrackEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTracks(tracks: List<TrackEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTrack(track: TrackEntity)

    @Query("UPDATE tracks SET isFavorite = :favorite WHERE id = :trackId")
    suspend fun setFavorite(trackId: String, favorite: Boolean)

    @Query("UPDATE tracks SET playCount = playCount + 1, lastPlayedMs = :timestampMs WHERE id = :trackId")
    suspend fun recordPlay(trackId: String, timestampMs: Long)

    @Query("UPDATE tracks SET title = :title, artist = :artist, album = :album, genre = :genre, albumYear = :year WHERE id = :trackId")
    suspend fun updateTags(trackId: String, title: String, artist: String, album: String, genre: String, year: Int)

    @Query("UPDATE tracks SET artworkUri = :artworkUri WHERE id = :trackId")
    suspend fun updateArtworkUri(trackId: String, artworkUri: String)

    @Query("UPDATE tracks SET lrcContent = :lrc WHERE id = :trackId")
    suspend fun updateLyrics(trackId: String, lrc: String)

    @Query("UPDATE tracks SET lyricOffsetMs = :offsetMs WHERE id = :trackId")
    suspend fun updateLyricOffset(trackId: String, offsetMs: Long)

    @Query("SELECT COUNT(*) FROM tracks")
    suspend fun count(): Int
}

@Dao
interface PlaylistDao {
    @Query("SELECT * FROM playlists ORDER BY id DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlaylist(playlist: PlaylistEntity): Long

    @Query("DELETE FROM playlists WHERE id = :id")
    suspend fun deletePlaylist(id: Long)
}

@Dao
interface FolderRuleDao {
    @Query("SELECT * FROM folder_rules")
    fun observeRules(): Flow<List<FolderRuleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setRule(rule: FolderRuleEntity)
}

@Dao
interface PlayHistoryDao {
    @Query("SELECT * FROM play_history ORDER BY playedAtMs DESC LIMIT 200")
    fun observeRecentHistory(): Flow<List<PlayHistoryEntity>>

    @Insert
    suspend fun recordHistory(entry: PlayHistoryEntity)
}
