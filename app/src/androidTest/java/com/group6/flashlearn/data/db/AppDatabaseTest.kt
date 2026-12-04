package com.group6.flashlearn.data.db

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.Deck
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AppDatabaseTest {
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java,
        ).allowMainThreadQueries().build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun deckAndCard_roundTripThroughDao() = runBlocking {
        db.deckDao().upsert(Deck(1, "Android Basics", "desc", 0xFF000000))
        db.cardDao().upsert(Card(100, 1, "front", "back"))

        val decks = db.deckDao().getAll()
        val cards = db.cardDao().getAll()

        assertEquals(1, decks.size)
        assertEquals("Android Basics", decks[0].name)
        assertEquals(1, cards.size)
        assertEquals(1L, cards[0].deckId)
    }

    @Test
    fun editingDeck_keepsItsCards() = runBlocking {
        db.deckDao().upsert(Deck(1, "Old name", "", 0))
        db.cardDao().upsert(Card(100, 1, "front", "back"))

        db.deckDao().upsert(Deck(1, "New name", "new desc", 0))

        assertEquals("New name", db.deckDao().getAll().single().name)
        assertEquals(1, db.cardDao().getAll().size)
    }

    @Test
    fun deletingDeck_alsoRemovesItsCards() = runBlocking {
        db.deckDao().upsert(Deck(1, "Deck", "", 0))
        db.cardDao().upsert(Card(100, 1, "front1", "back1"))
        db.cardDao().upsert(Card(101, 1, "front2", "back2"))

        // Mirrors FlashRepository.deleteDeck: cards are removed explicitly,
        // not relied on to cascade.
        db.cardDao().deleteByDeck(1)
        db.deckDao().deleteById(1)

        assertTrue(db.deckDao().getAll().isEmpty())
        assertTrue(db.cardDao().getAll().isEmpty())
    }

    @Test
    fun dayLog_upsertReplacesExistingDay() = runBlocking {
        db.dayLogDao().upsert(DayLogEntity(day = 5, reviewed = 3, correct = 2))
        db.dayLogDao().upsert(DayLogEntity(day = 5, reviewed = 10, correct = 9))

        val logs = db.dayLogDao().getAll()
        assertEquals(1, logs.size)
        assertEquals(10, logs[0].reviewed)
    }

    @Test
    fun bestScore_keepsOneRowPerDeck() = runBlocking {
        db.bestScoreDao().upsert(BestScoreEntity(deckId = 1, pct = 60))
        db.bestScoreDao().upsert(BestScoreEntity(deckId = 1, pct = 90))

        val scores = db.bestScoreDao().getAll()
        assertEquals(1, scores.size)
        assertEquals(90, scores[0].pct)
    }

    @Test
    fun userState_singletonRowUpsert() = runBlocking {
        assertNull(db.userStateDao().get())

        db.userStateDao().upsert(
            UserStateEntity(xp = 100, quizzesTaken = 2, reminderOn = true, themeMode = "SYSTEM", nextId = 1000)
        )
        db.userStateDao().upsert(
            UserStateEntity(xp = 250, quizzesTaken = 3, reminderOn = false, themeMode = "DARK", nextId = 1010)
        )

        val state = db.userStateDao().get()
        assertEquals(250, state?.xp)
        assertEquals("DARK", state?.themeMode)
    }
}
