package com.group6.flashlearn.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.group6.flashlearn.R

/** Inter (latin). Characters it doesn't have, such as Arabic, fall back to the system font. */
val Inter = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_medium, FontWeight.Medium),
    Font(R.font.inter_semibold, FontWeight.SemiBold),
)

private fun style(size: Int, weight: FontWeight, lineHeight: Int, tracking: Double = 0.0) = TextStyle(
    fontFamily = Inter,
    fontWeight = weight,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    letterSpacing = tracking.sp,
)

private val headlineMedium = style(28, FontWeight.SemiBold, 34, -0.2)
private val titleLarge = style(22, FontWeight.SemiBold, 28)
private val titleMedium = style(17, FontWeight.SemiBold, 24)
private val bodyLarge = style(16, FontWeight.Normal, 24)
private val bodyMedium = style(14, FontWeight.Normal, 20)
private val labelLarge = style(14, FontWeight.SemiBold, 20, 0.1)
private val labelMedium = style(12, FontWeight.Medium, 16, 0.2)

/**
 * The app uses exactly seven styles. Material's other slots point at the nearest one,
 * so nothing (including Material components) renders below 12sp.
 */
val FlashTypography = Typography(
    displayLarge = headlineMedium,
    displayMedium = headlineMedium,
    displaySmall = headlineMedium,
    headlineLarge = headlineMedium,
    headlineMedium = headlineMedium,
    headlineSmall = titleLarge,
    titleLarge = titleLarge,
    titleMedium = titleMedium,
    titleSmall = titleMedium,
    bodyLarge = bodyLarge,
    bodyMedium = bodyMedium,
    bodySmall = bodyMedium,
    labelLarge = labelLarge,
    labelMedium = labelMedium,
    labelSmall = labelMedium,
)
