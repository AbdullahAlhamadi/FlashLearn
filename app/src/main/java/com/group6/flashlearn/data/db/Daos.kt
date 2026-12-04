package com.group6.flashlearn.data.db

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.Deck

// @Upsert, not @Insert(REPLACE): REPLACE deletes the old row first, which
// would fire the cards table's ON DELETE CASCADE and wipe a deck's cards.

@Dao
interface DeckDao {
    @Query("SELECT * FROM decks")
    suspend fun getAll(): List<Deck>

    @Upsert
    suspend fun upsert(deck: Deck)

    @Upsert
    suspend fun upsertAll(decks: List<Deck>)

    @Query("DELETE FROM decks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CardDao {
    @Query("SELECT * FROM cards")
    suspend fun getAll(): List<Card>

    @Upsert
    suspend fun upsert(card: Card)

    @Upsert
    suspend fun upsertAll(cards: List<Card>)

    @Query("DELETE FROM cards WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cards WHERE deckId = :deckId")
    suspend fun deleteByDeck(deckId: Long)
}

@Dao
interface DayLogDao {
    @Query("SELECT * FROM day_logs")
    suspend fun getAll(): List<DayLogEntity>

    @Upsert
    suspend fun upsert(entry: DayLogEntity)

    @Upsert
    suspend fun upsertAll(entries: List<DayLogEntity>)
}

@Dao
interface BestScoreDao {
    @Query("SELECT * FROM best_scores")
    suspend fun getAll(): List<BestScoreEntity>

    @Upsert
    suspend fun upsert(entry: BestScoreEntity)

    @Query("DELETE FROM best_scores WHERE deckId = :deckId")
    suspend fun deleteByDeck(deckId: Long)
}

@Dao
interface UserStateDao {
    @Query("SELECT * FROM user_state WHERE id = 0")
    suspend fun get(): UserStateEntity?

    @Upsert
    suspend fun upsert(state: UserStateEntity)
}
