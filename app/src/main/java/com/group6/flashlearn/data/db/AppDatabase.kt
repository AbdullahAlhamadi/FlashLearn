package com.group6.flashlearn.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.Deck

@Database(
    entities = [Deck::class, Card::class, DayLogEntity::class, BestScoreEntity::class, UserStateEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun deckDao(): DeckDao
    abstract fun cardDao(): CardDao
    abstract fun dayLogDao(): DayLogDao
    abstract fun bestScoreDao(): BestScoreDao
    abstract fun userStateDao(): UserStateDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context, AppDatabase::class.java, "flashlearn.db")
                    .build()
                    .also { instance = it }
            }
    }
}
