package com.group6.flashlearn.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val Ink = Color(0xFF14182B)
val Brand = Color(0xFF3B47D6)
val Amber = Color(0xFFFFB547)
val Success = Color(0xFF1F8A5B)
val Danger = Color(0xFFC2412D)
val Ground = Color(0xFFF4F6FB)

private val LightColors = lightColorScheme(
    primary = Brand,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3E6FC),
    onPrimaryContainer = Color(0xFF1B2380),
    secondary = Color(0xFF8A5A00),
    secondaryContainer = Color(0xFFFFE7BF),
    onSecondaryContainer = Color(0xFF3D2700),
    background = Ground,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE9ECF5),
    onSurfaceVariant = Color(0xFF555B70),
    surfaceContainer = Color.White,
    error = Danger,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8C93F0),
    onPrimary = Color(0xFF1B2380),
    primaryContainer = Color(0xFF2B2F8C),
    onPrimaryContainer = Color(0xFFE3E6FC),
    secondary = Color(0xFFFFC875),
    secondaryContainer = Color(0xFF5C3D00),
    onSecondaryContainer = Color(0xFFFFE7BF),
    background = Color(0xFF12141C),
    onBackground = Color(0xFFE7E9F3),
    surface = Color(0xFF1B1E2A),
    onSurface = Color(0xFFE7E9F3),
    surfaceVariant = Color(0xFF2A2E3F),
    onSurfaceVariant = Color(0xFFB7BBD0),
    surfaceContainer = Color(0xFF1F2230),
    error = Color(0xFFE2695A),
)

@Composable
fun FlashLearnTheme(darkTheme: Boolean = false, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography(),
        content = content,
    )
}
