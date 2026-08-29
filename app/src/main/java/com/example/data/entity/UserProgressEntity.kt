package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_progress")
data class UserProgressEntity(
    @PrimaryKey val id: Int = 1,
    val totalStars: Int = 10, // Initial bonus stars for encouragement
    val currentStreak: Int = 1,
    val lastPlayedTimestamp: Long = System.currentTimeMillis(),
    val totalOperationsSolved: Int = 0,
    val totalCorrect: Int = 0,
    val additionLevel: Int = 1,
    val subtractionLevel: Int = 1,
    val multiplicationLevel: Int = 1,
    val additionStars: Int = 0,
    val subtractionStars: Int = 0,
    val multiplicationStars: Int = 0,
    val speedChallengeHighScore: Int = 0,
    val balloonGameHighScore: Int = 0,
    val selectedAvatarId: String = "owl_mathi",
    val unlockedAvatarsList: String = "owl_mathi",
    val unlockedBadgesList: String = "first_step"
)
