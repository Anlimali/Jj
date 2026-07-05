package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_phrases")
data class SavedPhrase(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val label: String,
    val createdAt: Long = System.currentTimeMillis()
)
