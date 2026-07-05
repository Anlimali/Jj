package com.example.data

import kotlinx.coroutines.flow.Flow

class TtsRepository(private val ttsDao: TtsDao) {
    val allSavedPhrases: Flow<List<SavedPhrase>> = ttsDao.getAllSavedPhrases()
    val allSpeechHistory: Flow<List<SpeechHistory>> = ttsDao.getAllSpeechHistory()

    suspend fun insertSavedPhrase(phrase: SavedPhrase) {
        ttsDao.insertSavedPhrase(phrase)
    }

    suspend fun deleteSavedPhrase(id: Int) {
        ttsDao.deleteSavedPhraseById(id)
    }

    suspend fun insertSpeechHistory(history: SpeechHistory) {
        ttsDao.insertSpeechHistory(history)
    }

    suspend fun deleteSpeechHistory(id: Int) {
        ttsDao.deleteSpeechHistoryById(id)
    }

    suspend fun clearSpeechHistory() {
        ttsDao.clearSpeechHistory()
    }
}
