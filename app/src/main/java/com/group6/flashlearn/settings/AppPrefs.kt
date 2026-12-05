package com.group6.flashlearn.settings

import android.content.Context

/**
 * Small user preferences that aren't study data: daily goal, timed quizzes and reminder time.
 * Kept in SharedPreferences so the Room schema stays unchanged.
 */
class AppPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    var dailyGoal: Int
        get() = prefs.getInt(KEY_DAILY_GOAL, 20)
        set(value) = prefs.edit().putInt(KEY_DAILY_GOAL, value).apply()

    var timedQuizzes: Boolean
        get() = prefs.getBoolean(KEY_TIMED_QUIZZES, false)
        set(value) = prefs.edit().putBoolean(KEY_TIMED_QUIZZES, value).apply()

    var quizSeconds: Int
        get() = prefs.getInt(KEY_QUIZ_SECONDS, 20)
        set(value) = prefs.edit().putInt(KEY_QUIZ_SECONDS, value).apply()

    var quizTimerMode: QuizTimerMode
        get() = QuizTimerMode.entries.firstOrNull { it.name == prefs.getString(KEY_QUIZ_TIMER_MODE, null) }
            ?: QuizTimerMode.PER_QUESTION
        set(value) = prefs.edit().putString(KEY_QUIZ_TIMER_MODE, value.name).apply()

    var reminderHour: Int
        get() = prefs.getInt(KEY_REMINDER_HOUR, 20)
        set(value) = prefs.edit().putInt(KEY_REMINDER_HOUR, value).apply()

    var reminderMinute: Int
        get() = prefs.getInt(KEY_REMINDER_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_REMINDER_MINUTE, value).apply()

    companion object {
        val DAILY_GOAL_OPTIONS = listOf(10, 20, 30, 50)
        val QUIZ_SECONDS_OPTIONS = listOf(10, 20, 30, 60)
        private const val KEY_QUIZ_SECONDS = "quiz_seconds"
        private const val KEY_QUIZ_TIMER_MODE = "quiz_timer_mode"
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_TIMED_QUIZZES = "timed_quizzes"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
    }
}

/** How the quiz countdown works when timed quizzes are on. */
enum class QuizTimerMode(val label: String, val description: String) {
    PER_QUESTION("Per question", "Each question gets its own countdown"),
    WHOLE_QUIZ("Whole quiz", "One countdown for all questions"),
}
