package com.group6.flashlearn.profile

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UserProfileTest {

    @Test
    fun initials_useFirstAndLastWord_orFirstLetter() {
        assertEquals("AA", profileInitials("Abdullah Alhamadi"))
        assertEquals("AA", profileInitials("  abdullah   ali  alhamadi "))
        assertEquals("A", profileInitials("Abdullah"))
        assertEquals("", profileInitials("   "))
    }

    @Test
    fun firstName_isTheFirstWord() {
        assertEquals("Abdullah", UserProfile(name = " Abdullah Alhamadi").firstName)
        assertEquals("", UserProfile().firstName)
    }

    @Test
    fun greetingTitle_dependsOnTimeOfDay() {
        assertEquals("Good morning, Abdullah", greetingTitle(5, "Abdullah"))
        assertEquals("Good morning, Abdullah", greetingTitle(11, "Abdullah"))
        assertEquals("Good afternoon, Abdullah", greetingTitle(12, "Abdullah"))
        assertEquals("Good afternoon, Abdullah", greetingTitle(17, "Abdullah"))
        assertEquals("Good evening, Abdullah", greetingTitle(18, "Abdullah"))
        assertEquals("Good evening, Abdullah", greetingTitle(4, "Abdullah"))
    }

    @Test
    fun greetingTitle_withoutName_welcomes() {
        assertEquals("Welcome to FlashLearn", greetingTitle(9, ""))
    }

    @Test
    fun greetingSubtitle_followsStudyState() {
        assertEquals("12 cards are waiting for you", greetingSubtitle(due = 12, reviewedToday = 0, dailyGoal = 20))
        assertEquals("1 card is waiting for you", greetingSubtitle(due = 1, reviewedToday = 0, dailyGoal = 20))
        assertEquals("You're 5 cards away from today's goal", greetingSubtitle(due = 0, reviewedToday = 15, dailyGoal = 20))
        assertEquals("All caught up, nice work!", greetingSubtitle(due = 0, reviewedToday = 20, dailyGoal = 20))
        assertEquals("All caught up, nice work!", greetingSubtitle(due = 0, reviewedToday = 0, dailyGoal = 20))
    }

    @Test
    fun nameError_onlyAfterTheFieldWasTouched() {
        assertNull(ProfileRules.nameError("", touched = false))
        assertNotNull(ProfileRules.nameError(" ", touched = true))
        assertNull(ProfileRules.nameError("Abdullah", touched = true))
    }

    @Test
    fun ageError_acceptsEmptyOr10to99() {
        assertNull(ProfileRules.ageError(""))
        assertNull(ProfileRules.ageError("10"))
        assertNull(ProfileRules.ageError("99"))
        assertNotNull(ProfileRules.ageError("9"))
        assertNotNull(ProfileRules.ageError("100"))
        assertNotNull(ProfileRules.ageError("abc"))
    }
}
