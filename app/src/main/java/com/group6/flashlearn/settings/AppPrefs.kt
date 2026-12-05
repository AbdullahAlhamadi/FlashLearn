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

    var reminderHour: Int
        get() = prefs.getInt(KEY_REMINDER_HOUR, 20)
        set(value) = prefs.edit().putInt(KEY_REMINDER_HOUR, value).apply()

    var reminderMinute: Int
        get() = prefs.getInt(KEY_REMINDER_MINUTE, 0)
        set(value) = prefs.edit().putInt(KEY_REMINDER_MINUTE, value).apply()

    companion object {
        val DAILY_GOAL_OPTIONS = listOf(10, 20, 30, 50)
        private const val KEY_DAILY_GOAL = "daily_goal"
        private const val KEY_TIMED_QUIZZES = "timed_quizzes"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
    }
}
