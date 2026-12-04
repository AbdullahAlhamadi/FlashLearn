package com.group6.flashlearn

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.group6.flashlearn.notifications.ReminderWorker

class FlashLearnApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderWorker.CHANNEL_ID,
                "Daily study reminder",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply { description = "Reminds you to review your flashcards" }
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }
}
