package com.group6.flashlearn.ui.theme

import androidx.compose.ui.unit.dp

/** 8dp grid. Screens use [screen] side padding, cards use [lg] inside, lists use [md] between items. */
object Spacing {
    val xs = 4.dp
    val sm = 8.dp
    val md = 12.dp
    val lg = 16.dp
    val xl = 24.dp
    val xxl = 32.dp

    val screen = lg
    val section = xl
}

/** Fixed sizes used across components. */
object Sizes {
    val buttonPrimary = 52.dp
    val buttonSecondary = 44.dp
    val touchTarget = 48.dp
    val icon = 24.dp
    val iconSmall = 18.dp
    val avatar = 44.dp
    val listBottomPaddingForFab = 88.dp
    val ratingButton = 64.dp
    val quizOption = 56.dp
    val trueFalseButton = 72.dp
    val progressThin = 6.dp
    val progressDeck = 4.dp
    val progressRetention = 8.dp
    val searchField = 48.dp
}
