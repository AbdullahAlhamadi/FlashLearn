package com.group6.flashlearn.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

/**
 * small 8dp: chips and tags · medium 12dp: fields, quiz options, tiles, list items ·
 * large 20dp: cards and the flashcard · extraLarge 28dp: sheets and dialogs.
 * Buttons use CircleShape (see FLButton).
 */
val FlashShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

/** Heatmap cells and other tiny marks. */
val CellShape = RoundedCornerShape(4.dp)
