package com.group6.flashlearn.notifications

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Runs the daily reminder right away (instead of waiting for 8 PM) and checks that it posts a notification. */
@RunWith(AndroidJUnit4::class)
class ReminderWorkerTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    @Before
    fun setUp() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            InstrumentationRegistry.getInstrumentation().uiAutomation
                .grantRuntimePermission(context.packageName, Manifest.permission.POST_NOTIFICATIONS)
        }
        manager.cancelAll()
    }

    @Test
    fun reminder_postsNotificationOnTheReminderChannel() {
        val worker = TestListenableWorkerBuilder<ReminderWorker>(context).build()

        val result = runBlocking { worker.doWork() }

        assertEquals(ListenableWorker.Result.success(), result)
        // notify() reaches the system asynchronously, so give it up to 2 s to show up.
        var posted = manager.activeNotifications.firstOrNull { it.packageName == context.packageName }
        var waited = 0
        while (posted == null && waited < 2000) {
            Thread.sleep(100)
            waited += 100
            posted = manager.activeNotifications.firstOrNull { it.packageName == context.packageName }
        }
        assertNotNull("No reminder notification was posted", posted)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            assertEquals(ReminderWorker.CHANNEL_ID, posted!!.notification.channelId)
        }
        manager.cancelAll()
    }
}
