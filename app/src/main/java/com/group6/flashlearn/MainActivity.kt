package com.group6.flashlearn

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.group6.flashlearn.data.ThemeMode
import com.group6.flashlearn.ui.FlashLearnApp
import com.group6.flashlearn.ui.theme.FlashLearnTheme

class MainActivity : ComponentActivity() {
    /** A share, an opened file or a notification tap waiting to be handled by the UI. */
    private var incoming by mutableStateOf<IncomingAction?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // After a rotation, or when reopened from Recents, the intent was already handled.
        val fromRecents = intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0
        if (savedInstanceState == null && !fromRecents) incoming = IncomingIntent.parse(this, intent)
        setContent {
            val vm: FlashViewModel = viewModel()
            // Room loads in well under a second; until then the window background shows.
            if (!vm.isLoaded) return@setContent
            val systemDark = isSystemInDarkTheme()
            val darkTheme = when (vm.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            FlashLearnTheme(darkTheme = darkTheme) {
                // themes.xml starts with a light status bar; repaint it whenever the app theme changes.
                val barColor = MaterialTheme.colorScheme.background.toArgb()
                SideEffect {
                    @Suppress("DEPRECATION")
                    window.statusBarColor = barColor
                    WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = !darkTheme
                }
                FlashLearnApp(vm, incoming = incoming, onIncomingHandled = { incoming = null })
            }
        }
    }

    /** launchMode="singleTop": a share or notification tap while the app is open arrives here. */
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        incoming = IncomingIntent.parse(this, intent)
    }
}
