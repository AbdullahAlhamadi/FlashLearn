package com.group6.flashlearn.data

import android.content.Context
import androidx.room.withTransaction
import com.group6.flashlearn.data.db.AppDatabase
import com.group6.flashlearn.data.db.BestScoreEntity
import com.group6.flashlearn.data.db.DayLogEntity
import com.group6.flashlearn.data.db.UserStateEntity

/** Thin wrapper around Room so [FlashViewModel] never touches DAOs or SQL directly. */
class FlashRepository(context: Context) {
    private val db = AppDatabase.getInstance(context)

    suspend fun loadDecks(): List<Deck> = db.deckDao().getAll()
    suspend fun loadCards(): List<Card> = db.cardDao().getAll()
    suspend fun loadLogs(): Map<Int, DayLog> =
        db.dayLogDao().getAll().associate { it.day to DayLog(it.reviewed, it.correct) }
    suspend fun loadBestScores(): Map<Long, Int> =
        db.bestScoreDao().getAll().associate { it.deckId to it.pct }
    suspend fun loadUserState(): UserStateEntity? = db.userStateDao().get()

    /** Writes the first-run sample data in a single transaction. */
    suspend fun seed(decks: List<Deck>, cards: List<Card>, logs: Map<Int, DayLog>, state: UserStateEntity) {
        db.withTransaction {
            db.deckDao().upsertAll(decks)
            db.cardDao().upsertAll(cards)
            db.dayLogDao().upsertAll(logs.map { (day, log) -> DayLogEntity(day, log.reviewed, log.correct) })
            db.userStateDao().upsert(state)
        }
    }

    suspend fun saveDeck(deck: Deck) = db.deckDao().upsert(deck)
    suspend fun saveCard(card: Card) = db.cardDao().upsert(card)
    suspend fun deleteCard(id: Long) = db.cardDao().deleteById(id)

    suspend fun deleteDeck(id: Long) {
        db.withTransaction {
            db.cardDao().deleteByDeck(id)
            db.bestScoreDao().deleteByDeck(id)
            db.deckDao().deleteById(id)
        }
    }

    suspend fun saveLog(day: Int, log: DayLog) =
        db.dayLogDao().upsert(DayLogEntity(day, log.reviewed, log.correct))

    suspend fun saveBestScore(deckId: Long, pct: Int) =
        db.bestScoreDao().upsert(BestScoreEntity(deckId, pct))

    suspend fun saveUserState(state: UserStateEntity) = db.userStateDao().upsert(state)
}
