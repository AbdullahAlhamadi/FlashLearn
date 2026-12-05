package com.group6.flashlearn.profile

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.profileDataStore: DataStore<Preferences> by preferencesDataStore(name = "profile")

/** Reads and writes the user's name, age and gender (DataStore Preferences). */
class ProfileRepository(context: Context) {
    private val store = context.applicationContext.profileDataStore

    private object Keys {
        val NAME = stringPreferencesKey("name")
        val AGE = intPreferencesKey("age")
        val GENDER = stringPreferencesKey("gender")
    }

    val profile: Flow<UserProfile> = store.data
        .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
        .map { p ->
            UserProfile(
                name = p[Keys.NAME].orEmpty(),
                age = p[Keys.AGE],
                gender = Gender.entries.firstOrNull { it.name == p[Keys.GENDER] } ?: Gender.PREFER_NOT_TO_SAY,
            )
        }

    suspend fun save(profile: UserProfile) {
        store.edit { p ->
            p[Keys.NAME] = profile.name.trim()
            if (profile.age != null) p[Keys.AGE] = profile.age else p.remove(Keys.AGE)
            p[Keys.GENDER] = profile.gender.name
        }
    }
}
