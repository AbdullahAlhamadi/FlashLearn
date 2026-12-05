package com.group6.flashlearn.profile

import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith

/** Saves a profile to DataStore and reads it back. */
@RunWith(AndroidJUnit4::class)
class ProfileRepositoryTest {

    private val repository = ProfileRepository(ApplicationProvider.getApplicationContext())

    @After
    fun reset() = runBlocking { repository.save(UserProfile()) }

    @Test
    fun save_thenRead_returnsTheSameProfile() = runBlocking {
        val profile = UserProfile(name = "Abdullah Alhamadi", age = 21, gender = Gender.MALE)
        repository.save(profile)
        assertEquals(profile, repository.profile.first())
    }

    @Test
    fun save_trimsNameAndClearsAge() = runBlocking {
        repository.save(UserProfile(name = "Sara", age = 30, gender = Gender.FEMALE))
        repository.save(UserProfile(name = "  Sara  ", age = null, gender = Gender.FEMALE))
        assertEquals(UserProfile(name = "Sara", age = null, gender = Gender.FEMALE), repository.profile.first())
    }
}
