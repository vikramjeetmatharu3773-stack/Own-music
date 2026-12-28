package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        TrackEntity::class,
        PlaylistEntity::class,
        FolderRuleEntity::class,
        PlayHistoryEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class LumaDatabase : RoomDatabase() {
    abstract fun trackDao(): TrackDao
    abstract fun playlistDao(): PlaylistDao
    abstract fun folderRuleDao(): FolderRuleDao
    abstract fun playHistoryDao(): PlayHistoryDao

    companion object {
        @Volatile private var instance: LumaDatabase? = null

        fun getInstance(context: Context): LumaDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    LumaDatabase::class.java,
                    "luma_music.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build()
                    .also { instance = it }
            }
    }
}
