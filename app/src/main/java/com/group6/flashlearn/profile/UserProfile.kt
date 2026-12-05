package com.group6.flashlearn.profile

enum class Gender(val label: String) {
    MALE("Male"),
    FEMALE("Female"),
    PREFER_NOT_TO_SAY("Prefer not to say"),
}

/** What the user enters in Settings > Personal info. Stays on the device (DataStore). */
data class UserProfile(
    val name: String = "",
    val age: Int? = null,
    val gender: Gender = Gender.PREFER_NOT_TO_SAY,
) {
    val hasName: Boolean get() = name.isNotBlank()

    /** For display only: each word starts with a capital ("abdullah alhamadi" → "Abdullah Alhamadi"). The saved name is unchanged. */
    val displayName: String get() = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        .joinToString(" ") { w -> w.replaceFirstChar { it.titlecase() } }

    /** "abdullah alhamadi" → "Abdullah". */
    val firstName: String get() = displayName.split(" ").firstOrNull().orEmpty()
}

/** Validation rules for the Personal info form. */
object ProfileRules {
    const val NAME_MAX = 30
    val AGE_RANGE = 10..99

    fun nameError(name: String, touched: Boolean): String? =
        if (touched && name.isBlank()) "Please enter your name" else null

    /** Age is optional; when filled in it must be a whole number in [AGE_RANGE]. */
    fun ageError(age: String): String? {
        if (age.isEmpty()) return null
        val n = age.toIntOrNull()
        return if (n == null || n !in AGE_RANGE) "Enter an age between ${AGE_RANGE.first} and ${AGE_RANGE.last}" else null
    }
}

/** "Abdullah Alhamadi" → "AA", one word → its first letter, no name → "". */
fun profileInitials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> ""
        words.size == 1 -> words[0].take(1)
        else -> "${words.first().first()}${words.last().first()}"
    }.uppercase()
}

/** Home greeting, line 1. [hour] is 0–23. */
fun greetingTitle(hour: Int, firstName: String): String {
    if (firstName.isBlank()) return "Welcome to FlashLearn"
    val part = when (hour) {
        in 5..11 -> "Good morning"
        in 12..17 -> "Good afternoon"
        else -> "Good evening"
    }
    return "$part, $firstName"
}

/** Home greeting, line 2: what to do next. */
fun greetingSubtitle(due: Int, reviewedToday: Int, dailyGoal: Int): String = when {
    due == 1 -> "1 card is waiting for you"
    due > 1 -> "$due cards are waiting for you"
    reviewedToday in 1 until dailyGoal -> {
        val left = dailyGoal - reviewedToday
        "You're $left ${if (left == 1) "card" else "cards"} away from today's goal"
    }
    else -> "All caught up, nice work!"
}
