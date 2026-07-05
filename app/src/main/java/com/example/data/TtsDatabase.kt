package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [SavedPhrase::class, SpeechHistory::class], version = 1, exportSchema = false)
abstract class TtsDatabase : RoomDatabase() {
    abstract fun ttsDao(): TtsDao

    companion object {
        @Volatile
        private var INSTANCE: TtsDatabase? = null

        fun getDatabase(context: Context): TtsDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TtsDatabase::class.java,
                    "tts_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
