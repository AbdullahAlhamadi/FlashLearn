package com.group6.flashlearn.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/** A study deck, e.g. "Android Basics". */
@Entity(tableName = "decks")
data class Deck(
    @PrimaryKey val id: Long,
    val name: String,
    val description: String,
    val color: Long,
)

/**
 * A flashcard. The scheduling fields (interval, ease, reps, dueDay) are
 * updated by [Scheduler] every time the user rates the card.
 */
@Entity(
    tableName = "cards",
    foreignKeys = [ForeignKey(
        entity = Deck::class,
        parentColumns = ["id"],
        childColumns = ["deckId"],
        onDelete = ForeignKey.CASCADE,
    )],
    indices = [Index("deckId")],
)
data class Card(
    @PrimaryKey val id: Long,
    val deckId: Long,
    val front: String,
    val back: String,
    val interval: Int = 0,      // days until the next review
    val ease: Double = 2.5,     // SM-2 ease factor
    val reps: Int = 0,          // successful reviews in a row
    val dueDay: Int = 0,        // epoch day when the card is due
)

enum class Rating(val label: String) {
    AGAIN("Again"), HARD("Hard"), GOOD("Good"), EASY("Easy")
}

enum class ThemeMode(val label: String) {
    SYSTEM("Follow system"), LIGHT("Light"), DARK("Dark")
}

/** How much the user studied on a given day (used for charts and streaks). */
data class DayLog(val reviewed: Int, val correct: Int)

data class Achievement(
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progress: String = "",   // e.g. "12 / 30 days", shown on locked badges
)
