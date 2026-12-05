package com.group6.flashlearn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.group6.flashlearn.R

/**
 * Nunito (bundled static weights, latin). Characters it doesn't have, such as Arabic,
 * fall back to the system font.
 */
val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

private fun style(size: Int, weight: FontWeight, lineHeight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = Nunito,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp,
)

private val screenTitle = style(32, FontWeight.ExtraBold, 38, -0.3)   // big title at the top of a screen
private val sectionTitle = style(22, FontWeight.Bold, 28)             // section headers, top bars
private val cardTitle = style(17, FontWeight.Bold, 22)                // titles inside cards
private val bodyLarge = style(16, FontWeight.Normal, 24)
private val bodyMedium = style(15, FontWeight.Normal, 21)
private val button = style(15, FontWeight.SemiBold, 20, 0.1)          // buttons
private val label = style(12, FontWeight.SemiBold, 16, 0.2)           // small labels, nav labels, chips

/**
 * The app uses exactly seven styles. Material's other slots point at the nearest one,
 * so nothing (including Material components) renders below 12sp.
 */
val FlashTypography = Typography(
    displayLarge = screenTitle,
    displayMedium = screenTitle,
    displaySmall = screenTitle,
    headlineLarge = screenTitle,
    headlineMedium = screenTitle,
    headlineSmall = sectionTitle,
    titleLarge = sectionTitle,
    titleMedium = cardTitle,
    titleSmall = cardTitle,
    bodyLarge = bodyLarge,
    bodyMedium = bodyMedium,
    bodySmall = bodyMedium,
    labelLarge = button,
    labelMedium = label,
    labelSmall = label,
)
