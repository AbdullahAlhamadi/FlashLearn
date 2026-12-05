package com.group6.flashlearn.ui.theme

import android.provider.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext

private val LocalExtendedColors = staticCompositionLocalOf { LightExtended }
private val LocalDarkTheme = staticCompositionLocalOf { false }
private val LocalReducedMotion = staticCompositionLocalOf { false }

@Composable
fun FlashLearnTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    val context = LocalContext.current
    // "Remove animations" in system settings sets the animator scale to 0.
    val reducedMotion = remember {
        runCatching {
            Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
        }.getOrDefault(false) // e.g. in Android Studio previews
    }
    CompositionLocalProvider(
        LocalExtendedColors provides if (darkTheme) DarkExtended else LightExtended,
        LocalDarkTheme provides darkTheme,
        LocalReducedMotion provides reducedMotion,
    ) {
        MaterialTheme(
            colorScheme = if (darkTheme) DarkColors else LightColors,
            typography = FlashTypography,
            shapes = FlashShapes,
            content = content,
        )
    }
}

/** App-specific theme values on top of MaterialTheme. */
object FlashTheme {
    val colors: ExtendedColors
        @Composable @ReadOnlyComposable get() = LocalExtendedColors.current

    val isDark: Boolean
        @Composable @ReadOnlyComposable get() = LocalDarkTheme.current

    @Composable
    @ReadOnlyComposable
    fun deckTone(storedColor: Long, deckId: Long): DeckTone = deckTone(storedColor, deckId, LocalDarkTheme.current)

    /** 250ms normally, 0 when the user turned animations off. */
    val motionMillis: Int
        @Composable @ReadOnlyComposable get() = if (LocalReducedMotion.current) 0 else 250
}
