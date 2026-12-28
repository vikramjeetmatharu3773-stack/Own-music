package com.example.core.scanner

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.data.model.Track
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

object LocalMediaScanner {
    suspend fun scanDeviceAudio(
        context: Context,
        minDurationSeconds: Int = 30
    ): List<Track> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Track>()
        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.DATE_ADDED,
            MediaStore.Audio.Media.YEAR
        )
        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf((minDurationSeconds * 1000L).toString())

        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                selection,
                selectionArgs,
                "${MediaStore.Audio.Media.DATE_ADDED} DESC"
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val albumIdCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val durCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE)
                val dataCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)
                val yearCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.YEAR)

                val paletteChoices = listOf(
                    Triple("monsoon", "#3B425E", "#6C564A"),
                    Triple("bluehour", "#2E4A73", "#1F304D"),
                    Triple("saffron", "#6B4E2D", "#2E251F"),
                    Triple("tidewater", "#234F4E", "#1A3337")
                )

                while (cursor.moveToNext()) {
                    val id = cursor.getLong(idCol)
                    val title = cursor.getString(titleCol).orEmpty().ifBlank { "Untitled Track" }
                    val artist = cursor.getString(artistCol).orEmpty().ifBlank { "Unknown Artist" }
                    val album = cursor.getString(albumCol).orEmpty().ifBlank { "Single" }
                    val albumId = cursor.getLong(albumIdCol)
                    val durationMs = cursor.getLong(durCol).coerceAtLeast(1000L)
                    val mime = cursor.getString(mimeCol).orEmpty()
                    val filePath = cursor.getString(dataCol).orEmpty()
                    val dateAdded = cursor.getLong(dateCol) * 1000L
                    val year = cursor.getInt(yearCol).takeIf { it > 1900 } ?: 2025

                    val contentUri = ContentUris.withAppendedId(collection, id).toString()
                    val albumArtUri = ContentUris.withAppendedId(
                        android.net.Uri.parse("content://media/external/audio/albumart"),
                        albumId
                    ).toString()

                    val file = File(filePath)
                    val ext = file.extension.uppercase().ifBlank {
                        when {
                            mime.contains("flac", true) -> "FLAC"
                            mime.contains("wav", true) -> "WAV"
                            mime.contains("opus", true) -> "OPUS"
                            mime.contains("ogg", true) -> "OGG"
                            mime.contains("mp4", true) || mime.contains("m4a", true) -> "M4A"
                            else -> "MP3"
                        }
                    }

                    val folderName = file.parentFile?.name ?: "Music"
                    val displayPath = file.parentFile?.absolutePath
                        ?.replace("/storage/emulated/0", "Internal storage")
                        ?.replace("/", " > ")
                        ?: "Internal storage > Music"

                    val sidecarLrc = runCatching {
                        val lrcFile = File(file.parentFile, "${file.nameWithoutExtension}.lrc")
                        if (lrcFile.exists()) lrcFile.readText() else ""
                    }.getOrDefault("")

                    val (artKey, amb1, amb2) = paletteChoices[(id % paletteChoices.size).toInt().coerceIn(0, 3)]
                    val sampleRate = if (ext in listOf("FLAC", "WAV", "ALAC", "DSF")) 48000 else 44100
                    val bitDepth = if (ext in listOf("FLAC", "WAV", "ALAC")) 24 else 16

                    results.add(
                        Track(
                            id = "local_$id",
                            title = title,
                            artist = artist,
                            album = album,
                            albumYear = year,
                            genre = "Local",
                            folderName = folderName,
                            folderPath = displayPath,
                            durationMs = durationMs,
                            uri = contentUri,
                            artworkKey = artKey,
                            artworkUri = albumArtUri,
                            codec = ext,
                            sampleRateHz = sampleRate,
                            bitDepth = bitDepth,
                            bitrateKbps = if (ext == "FLAC") 1411 else 320,
                            dateAddedMs = dateAdded,
                            lrcContent = sidecarLrc,
                            ambientHex = amb1,
                            secondaryAmbientHex = amb2,
                            moodTags = listOf("For you", folderName),
                            isLocalFile = true
                        )
                    )
                }
            }
        }
        results
    }
}
