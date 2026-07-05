package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TtsDao {
    // Saved Phrases Queries
    @Query("SELECT * FROM saved_phrases ORDER BY createdAt DESC")
    fun getAllSavedPhrases(): Flow<List<SavedPhrase>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSavedPhrase(phrase: SavedPhrase)

    @Query("DELETE FROM saved_phrases WHERE id = :id")
    suspend fun deleteSavedPhraseById(id: Int)

    // Speech History Queries
    @Query("SELECT * FROM speech_history ORDER BY spokenAt DESC")
    fun getAllSpeechHistory(): Flow<List<SpeechHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpeechHistory(history: SpeechHistory)

    @Query("DELETE FROM speech_history WHERE id = :id")
    suspend fun deleteSpeechHistoryById(id: Int)

    @Query("DELETE FROM speech_history")
    suspend fun clearSpeechHistory()
}
