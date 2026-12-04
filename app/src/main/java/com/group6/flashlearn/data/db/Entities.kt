package com.group6.flashlearn.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One row per calendar day the user studied; day is an epoch day. */
@Entity(tableName = "day_logs")
data class DayLogEntity(
    @PrimaryKey val day: Int,
    val reviewed: Int,
    val correct: Int,
)

/** Best quiz score (percent) reached so far for a deck. */
@Entity(tableName = "best_scores")
data class BestScoreEntity(
    @PrimaryKey val deckId: Long,
    val pct: Int,
)

/** Single-row table holding app-wide state that isn't tied to a deck or day. */
@Entity(tableName = "user_state")
data class UserStateEntity(
    @PrimaryKey val id: Int = 0,
    val xp: Int,
    val quizzesTaken: Int,
    val reminderOn: Boolean,
    val themeMode: String,
    val nextId: Long,
)
