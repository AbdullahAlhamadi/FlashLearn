package com.group6.flashlearn.data

import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Simplified SM-2 spaced repetition algorithm.
 * Hard cards come back soon, easy cards are pushed further into the future.
 */
object Scheduler {

    fun review(card: Card, rating: Rating, today: Int): Card {
        var ease = card.ease
        var reps = card.reps
        val interval = when (rating) {
            Rating.AGAIN -> {
                reps = 0
                ease = max(1.3, ease - 0.2)
                0
            }
            Rating.HARD -> {
                reps += 1
                ease = max(1.3, ease - 0.15)
                max(1, (card.interval * 1.2).roundToInt())
            }
            Rating.GOOD -> {
                reps += 1
                when (reps) {
                    1 -> 1
                    2 -> 3
                    else -> max(1, (card.interval * ease).roundToInt())
                }
            }
            Rating.EASY -> {
                reps += 1
                ease += 0.15
                if (reps == 1) 4 else max(4, (card.interval * ease * 1.3).roundToInt())
            }
        }
        return card.copy(interval = interval, ease = ease, reps = reps, dueDay = today + interval)
    }

    /** Text shown under each rating button, e.g. "3d". */
    fun previewLabel(card: Card, rating: Rating): String {
        val days = review(card, rating, 0).interval
        return when {
            days == 0 -> "<10m"
            days < 30 -> "${days}d"
            else -> "${days / 30}mo"
        }
    }
}
