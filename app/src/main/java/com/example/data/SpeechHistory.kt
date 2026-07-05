package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "speech_history")
data class SpeechHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val voiceName: String,
    val language: String,
    val pitch: Float,
    val speechRate: Float,
    val spokenAt: Long = System.currentTimeMillis()
)
