package com.group6.flashlearn

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build

/** Something another app (or our own notification) asked MainActivity to do. */
sealed interface IncomingAction {
    /** Deck text that arrived through a share or by opening a file; null text means it couldn't be read. */
    data class ImportDeck(val text: String?) : IncomingAction

    /** The daily reminder was tapped: go straight to the due cards. */
    data object StartReview : IncomingAction
}

object IncomingIntent {
    /** Extra put on the reminder notification's intent. */
    const val EXTRA_START_REVIEW = "com.group6.flashlearn.START_REVIEW"

    /** Decks are a few KB; anything far bigger is not a deck, so don't read it into memory. */
    private const val MAX_BYTES = 1_000_000

    /**
     * Turns the intent MainActivity was started (or re-started) with into an action, or null for a
     * normal launch. Handles ACTION_SEND (shared text or a shared .txt file) and ACTION_VIEW (a
     * .txt file opened from Files or Downloads).
     */
    fun parse(context: Context, intent: Intent?): IncomingAction? {
        intent ?: return null
        if (intent.getBooleanExtra(EXTRA_START_REVIEW, false)) return IncomingAction.StartReview
        return when (intent.action) {
            Intent.ACTION_SEND -> {
                val text = intent.getStringExtra(Intent.EXTRA_TEXT)
                val stream = intent.streamUri()
                when {
                    text != null -> IncomingAction.ImportDeck(text)
                    stream != null -> IncomingAction.ImportDeck(readText(context, stream))
                    else -> null
                }
            }
            Intent.ACTION_VIEW -> intent.data?.let { IncomingAction.ImportDeck(readText(context, it)) }
            else -> null
        }
    }

    private fun Intent.streamUri(): Uri? =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            getParcelableExtra(Intent.EXTRA_STREAM)
        }

    private fun readText(context: Context, uri: Uri): String? = try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            val bytes = input.readNBytesCompat(MAX_BYTES + 1)
            if (bytes.size > MAX_BYTES) null else bytes.toString(Charsets.UTF_8)
        }
    } catch (e: Exception) {
        // Revoked permission, missing file, etc. The app shows "couldn't read" instead of crashing.
        null
    }

    private fun java.io.InputStream.readNBytesCompat(limit: Int): ByteArray {
        val out = java.io.ByteArrayOutputStream()
        val buf = ByteArray(8 * 1024)
        while (out.size() < limit) {
            val n = read(buf, 0, minOf(buf.size, limit - out.size()))
            if (n < 0) break
            out.write(buf, 0, n)
        }
        return out.toByteArray()
    }
}
