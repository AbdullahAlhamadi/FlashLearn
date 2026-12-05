package com.group6.flashlearn.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * Glass look: small 10dp chips · medium 16dp inner elements (fields, quiz options, avatars) ·
 * large 24dp cards, tiles and the search field · extraLarge 28dp sheets and dialogs.
 * Buttons and the bottom bar use CircleShape.
 */
val FlashShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Heatmap cells and other tiny marks. */
val CellShape = RoundedCornerShape(4.dp)
