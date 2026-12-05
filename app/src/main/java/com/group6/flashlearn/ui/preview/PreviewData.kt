package com.group6.flashlearn.ui.preview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import com.group6.flashlearn.data.ThemeMode
import com.group6.flashlearn.profile.Gender
import com.group6.flashlearn.profile.UserProfile
import com.group6.flashlearn.ui.components.BadgeUi
import com.group6.flashlearn.ui.screens.HomeCardHitUi
import com.group6.flashlearn.ui.screens.HomeDeckUi
import com.group6.flashlearn.ui.screens.HomeUiState
import com.group6.flashlearn.ui.screens.PersonalInfoUiState
import com.group6.flashlearn.ui.screens.ProfileUiState
import com.group6.flashlearn.ui.screens.SettingsUiState
import com.group6.flashlearn.ui.theme.FlashLearnTheme

/** App theme for previews; follows the preview's light/dark mode. */
@Composable
fun PreviewTheme(content: @Composable () -> Unit) {
    FlashLearnTheme(darkTheme = isSystemInDarkTheme()) {
        Surface(color = MaterialTheme.colorScheme.background, content = content)
    }
}

/** Fake data for Compose previews only. */
object PreviewData {
    val profile = UserProfile(name = "Abdullah Alhamadi", age = 21, gender = Gender.MALE)
    val emptyProfile = UserProfile()

    /** 4 of 8 unlocked, matching the app's real badge list. */
    val badges = listOf(
        BadgeUi("First Steps", "Review your first card", true, "1 / 1 cards"),
        BadgeUi("On Fire", "Reach a 7-day streak", true, "7 / 7 days"),
        BadgeUi("Unstoppable", "Reach a 30-day streak", false, "12 / 30 days"),
        BadgeUi("Goal Getter", "Hit today's daily goal", false, "9 / 20 cards"),
        BadgeUi("Quiz Whiz", "Score 100% on a quiz", true, "Best 100%"),
        BadgeUi("Deck Builder", "Own 5 or more decks", false, "4 / 5 decks"),
        BadgeUi("Centurion", "Review 1,000 cards", true, "1,000 / 1,000 cards"),
        BadgeUi("Scholar", "Reach level 5", false, "Level 3 / 5"),
    )

    // Stored colors from FlashViewModel's palette.
    val decks = listOf(
        HomeDeckUi(1, "Android Basics", 0xFF3B47D6, cardCount = 6, due = 0, mastery = 0.5f),
        HomeDeckUi(2, "Data Structures", 0xFF1F8A5B, cardCount = 6, due = 3, mastery = 0.33f),
        HomeDeckUi(3, "Cell Biology", 0xFFC2412D, cardCount = 5, due = 3, mastery = 0.2f),
    )

    fun home(profile: UserProfile, hour: Int, due: Int = 12, reviewed: Int = 9) = HomeUiState(
        profile = profile,
        hour = hour,
        dateText = "Saturday, 5 December",
        level = 3,
        streak = 11,
        dueCount = due,
        reviewedToday = reviewed,
        dailyGoal = 20,
        nextReviewText = "Next review tomorrow",
        decks = decks,
    )

    val homeSearch = home(profile, hour = 9).copy(
        query = "queue",
        cardHits = listOf(
            HomeCardHitUi(10, 2, "Which data structure is First-In-First-Out?", "Queue", "Data Structures", 0xFF1F8A5B),
        ),
    )

    fun profileState(profile: UserProfile) = ProfileUiState(
        profile = profile,
        studyingSince = "Nov 2026",
        level = 3,
        xpIntoLevel = 100,
        xpPerLevel = 250,
        streak = 11,
        totalReviews = 1257,
        badges = badges,
    )

    fun settings(profile: UserProfile) = SettingsUiState(
        profile = profile,
        themeMode = ThemeMode.SYSTEM,
        dailyGoal = 20,
        timedQuizzes = false,
        reminderOn = true,
        reminderTimeText = "8:00 PM",
    )

    val personalInfoEmpty = PersonalInfoUiState()

    val personalInfoFilled = PersonalInfoUiState(
        name = "Abdullah Alhamadi",
        age = "21",
        gender = Gender.MALE,
        hasChanges = true,
    )

    val personalInfoError = PersonalInfoUiState(
        name = "",
        age = "7",
        nameError = "Please enter your name",
        ageError = "Enter an age between 10 and 99",
        hasChanges = true,
    )
}
