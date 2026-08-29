package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "history_records")
data class HistoryRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val timestamp: Long = System.currentTimeMillis(),
    val modeName: String,
    val operationType: String,
    val levelNumber: Int,
    val score: Int,
    val totalQuestions: Int,
    val starsEarned: Int,
    val durationSeconds: Int = 0
)
