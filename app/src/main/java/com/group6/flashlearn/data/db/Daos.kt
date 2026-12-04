package com.group6.flashlearn.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.Deck

@Dao
interface DeckDao {
    @Query("SELECT * FROM decks")
    suspend fun getAll(): List<Deck>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(deck: Deck)

    @Query("DELETE FROM decks WHERE id = :id")
    suspend fun deleteById(id: Long)
}

@Dao
interface CardDao {
    @Query("SELECT * FROM cards")
    suspend fun getAll(): List<Card>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(card: Card)

    @Query("DELETE FROM cards WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM cards WHERE deckId = :deckId")
    suspend fun deleteByDeck(deckId: Long)
}

@Dao
interface DayLogDao {
    @Query("SELECT * FROM day_logs")
    suspend fun getAll(): List<DayLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: DayLogEntity)
}

@Dao
interface BestScoreDao {
    @Query("SELECT * FROM best_scores")
    suspend fun getAll(): List<BestScoreEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: BestScoreEntity)
}

@Dao
interface UserStateDao {
    @Query("SELECT * FROM user_state WHERE id = 0")
    suspend fun get(): UserStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(state: UserStateEntity)
}
