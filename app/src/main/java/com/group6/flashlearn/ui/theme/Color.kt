package com.group6.flashlearn.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// ---------- Material color scheme (fixed; no dynamic color) ----------

internal val LightColors = lightColorScheme(
    primary = Color(0xFF3D47D1),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE3E5FF),
    onPrimaryContainer = Color(0xFF151A6B),
    // Tertiary is only used by stock M3 widgets (e.g. TimePicker); keep it on the amber accent.
    tertiary = Color(0xFF8C5708),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFF0D6),
    onTertiaryContainer = Color(0xFF3D2A00),
    secondary = Color(0xFF3D47D1),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFE3E5FF),
    onSecondaryContainer = Color(0xFF151A6B),
    background = Color(0xFFF7F8FC),
    onBackground = Color(0xFF161826),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF161826),
    surfaceVariant = Color(0xFFEEF0F7),
    onSurfaceVariant = Color(0xFF5B6075),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFFFFF),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEEF0F7),
    surfaceContainerHighest = Color(0xFFE6E8F1),
    outline = Color(0xFF8D92A6),
    outlineVariant = Color(0xFFE2E4EE),
    error = Color(0xFFC8372B),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFDE3E0),
    onErrorContainer = Color(0xFF5F120B),
    inverseSurface = Color(0xFF2A2D3A),
    inverseOnSurface = Color(0xFFF1F2F8),
    inversePrimary = Color(0xFFB9BDFF),
    scrim = Color(0xFF000000),
)

internal val DarkColors = darkColorScheme(
    primary = Color(0xFFB9BDFF),
    onPrimary = Color(0xFF1B2070),
    primaryContainer = Color(0xFF2C3294),
    onPrimaryContainer = Color(0xFFE3E5FF),
    tertiary = Color(0xFFF6BE68),
    onTertiary = Color(0xFF3D2A00),
    tertiaryContainer = Color(0xFF4A3510),
    onTertiaryContainer = Color(0xFFFFE2B3),
    secondary = Color(0xFFB9BDFF),
    onSecondary = Color(0xFF1B2070),
    secondaryContainer = Color(0xFF2C3294),
    onSecondaryContainer = Color(0xFFE3E5FF),
    background = Color(0xFF11131A),
    onBackground = Color(0xFFE6E8F0),
    surface = Color(0xFF1A1D27),
    onSurface = Color(0xFFE6E8F0),
    surfaceVariant = Color(0xFF232734),
    onSurfaceVariant = Color(0xFFA3A8BA),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFF11131A),
    surfaceContainerLow = Color(0xFF1A1D27),
    surfaceContainer = Color(0xFF1A1D27),
    surfaceContainerHigh = Color(0xFF232734),
    surfaceContainerHighest = Color(0xFF2B2F3D),
    outline = Color(0xFF6C7186),
    outlineVariant = Color(0xFF2E3242),
    error = Color(0xFFFF8A80),
    onError = Color(0xFF4A1E1B),
    errorContainer = Color(0xFF4A1E1B),
    onErrorContainer = Color(0xFFFFDAD6),
    inverseSurface = Color(0xFFE6E8F0),
    inverseOnSurface = Color(0xFF1A1D27),
    inversePrimary = Color(0xFF3D47D1),
    scrim = Color(0xFF000000),
)

// ---------- Extra roles Material doesn't have ----------

/** Accent is only for streak and XP. Success is for correct answers and "Easy". */
@Immutable
data class ExtendedColors(
    val accent: Color,
    val onAccent: Color,
    val accentContainer: Color,
    val onAccentContainer: Color,
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val cardBorder: Color?,   // dark mode only: cards get a 1dp border instead of a shadow
)

internal val LightExtended = ExtendedColors(
    accent = Color(0xFFF2A93B),
    onAccent = Color(0xFF3D2A00),
    accentContainer = Color(0xFFFFF0D6),
    onAccentContainer = Color(0xFF3D2A00),
    success = Color(0xFF1E8E5A),
    successContainer = Color(0xFFDDF5E8),
    onSuccessContainer = Color(0xFF0B4D2F),
    cardBorder = null,
)

internal val DarkExtended = ExtendedColors(
    accent = Color(0xFFF6BE68),
    onAccent = Color(0xFF3D2A00),
    accentContainer = Color(0xFF4A3510),
    onAccentContainer = Color(0xFFFFE2B3),
    success = Color(0xFF6FD3A0),
    successContainer = Color(0xFF173A2A),
    onSuccessContainer = Color(0xFFBDF0D4),
    cardBorder = Color(0xFF2E3242),
)

// ---------- Deck tones ----------

/** One muted tone per deck: [color] for the avatar letters and progress bar, [container] behind the avatar. */
@Immutable
data class DeckTone(val color: Color, val container: Color)

private val LightDeckTones = listOf(
    DeckTone(Color(0xFF4652CC), Color(0xFFE4E6FB)), // indigo
    DeckTone(Color(0xFF16726A), Color(0xFFD9F2EE)), // teal
    DeckTone(Color(0xFFA93568), Color(0xFFFBE2EC)), // rose
    DeckTone(Color(0xFF8C5708), Color(0xFFFBEBD0)), // amber
    DeckTone(Color(0xFF7A4CC2), Color(0xFFEDE3FA)), // violet
    DeckTone(Color(0xFF52627A), Color(0xFFE3E8EF)), // slate
)

private val DarkDeckTones = listOf(
    DeckTone(Color(0xFFB9BDFF), Color(0xFF2C3294)),
    DeckTone(Color(0xFF73D3C4), Color(0xFF17403A)),
    DeckTone(Color(0xFFF29BBE), Color(0xFF4A1E31)),
    DeckTone(Color(0xFFF6BE68), Color(0xFF4A3510)),
    DeckTone(Color(0xFFC9A8F5), Color(0xFF352452)),
    DeckTone(Color(0xFFA9B6CB), Color(0xFF2A3240)),
)

/** The colors the app has always stored for decks, in palette order; each maps to the tone at the same index. */
private val StoredDeckColors = listOf(0xFF3B47D6, 0xFF1F8A5B, 0xFFC2412D, 0xFF8A5A00, 0xFF7B3FC4, 0xFF0F7C8C)

internal fun deckTone(storedColor: Long, deckId: Long, dark: Boolean): DeckTone {
    val tones = if (dark) DarkDeckTones else LightDeckTones
    val index = StoredDeckColors.indexOf(storedColor).takeIf { it >= 0 } ?: Math.floorMod(deckId, tones.size.toLong()).toInt()
    return tones[index]
}
