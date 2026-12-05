package com.group6.flashlearn

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith

/** How MainActivity reads the intents other apps and the reminder send it. */
@RunWith(AndroidJUnit4::class)
class IncomingIntentTest {

    private val context: Context = ApplicationProvider.getApplicationContext()

    @Test
    fun sharedText_becomesAnImport() {
        val deck = "FLASHLEARN DECK\nShared\nQ\tA"
        val intent = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, deck)
        assertEquals(IncomingAction.ImportDeck(deck), IncomingIntent.parse(context, intent))
    }

    @Test
    fun reminderTap_startsTheReview() {
        val intent = Intent(context, MainActivity::class.java).putExtra(IncomingIntent.EXTRA_START_REVIEW, true)
        assertEquals(IncomingAction.StartReview, IncomingIntent.parse(context, intent))
    }

    @Test
    fun unreadableFile_isReportedNotThrown() {
        val intent = Intent(Intent.ACTION_VIEW).setDataAndType(
            android.net.Uri.parse("content://com.group6.flashlearn.missing/deck.txt"),
            "text/plain",
        )
        assertEquals(IncomingAction.ImportDeck(null), IncomingIntent.parse(context, intent))
    }

    @Test
    fun normalLaunch_doesNothing() {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        assertNull(IncomingIntent.parse(context, intent))
    }
}
