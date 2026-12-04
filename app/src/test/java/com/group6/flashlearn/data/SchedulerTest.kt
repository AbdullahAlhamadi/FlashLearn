package com.group6.flashlearn.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SchedulerTest {

    private fun freshCard() = Card(id = 1, deckId = 1, front = "Q", back = "A")

    @Test
    fun again_resetsRepsAndIsDueImmediately() {
        val card = freshCard().copy(interval = 10, reps = 4, ease = 2.0)
        val result = Scheduler.review(card, Rating.AGAIN, today = 100)

        assertEquals(0, result.reps)
        assertEquals(0, result.interval)
        assertEquals(100, result.dueDay)
        assertTrue("ease should drop but not go below 1.3", result.ease < card.ease && result.ease >= 1.3)
    }

    @Test
    fun good_firstReviewIsDueTomorrow() {
        val result = Scheduler.review(freshCard(), Rating.GOOD, today = 100)

        assertEquals(1, result.reps)
        assertEquals(1, result.interval)
        assertEquals(101, result.dueDay)
    }

    @Test
    fun good_secondReviewIsDueInThreeDays() {
        val afterFirst = Scheduler.review(freshCard(), Rating.GOOD, today = 100)
        val afterSecond = Scheduler.review(afterFirst, Rating.GOOD, today = 101)

        assertEquals(2, afterSecond.reps)
        assertEquals(3, afterSecond.interval)
    }

    @Test
    fun good_laterReviewsGrowByEase() {
        val card = freshCard().copy(interval = 10, reps = 3, ease = 2.5)
        val result = Scheduler.review(card, Rating.GOOD, today = 100)

        assertEquals(4, result.reps)
        assertEquals(25, result.interval) // round(10 * 2.5)
    }

    @Test
    fun easy_growsIntervalFasterThanGood() {
        val card = freshCard().copy(interval = 10, reps = 3, ease = 2.5)
        val good = Scheduler.review(card, Rating.GOOD, today = 100)
        val easy = Scheduler.review(card, Rating.EASY, today = 100)

        assertTrue(easy.interval > good.interval)
        assertTrue("easy rating should raise the ease factor", easy.ease > card.ease)
    }

    @Test
    fun hard_shrinksEaseAndGrowsIntervalSlowly() {
        val card = freshCard().copy(interval = 10, reps = 3, ease = 2.5)
        val result = Scheduler.review(card, Rating.HARD, today = 100)

        assertEquals(2.35, result.ease, 0.0001)
        assertEquals(12, result.interval) // round(10 * 1.2)
    }
}
