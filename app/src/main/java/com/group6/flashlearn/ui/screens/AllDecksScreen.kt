package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLTopBar
import com.group6.flashlearn.ui.components.GlassCard
import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.components.ScreenTitle
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.Spacing

// ---------- State ----------

data class AllDecksUiState(val decks: List<HomeDeckUi> = emptyList()) {
    val dueTotal: Int get() = decks.sumOf { it.due }
}

sealed interface AllDecksEvent {
    data object Back : AllDecksEvent
    data class OpenDeck(val id: Long) : AllDecksEvent
}

// ---------- Route ----------

@Composable
fun AllDecksRoute(vm: FlashViewModel, onBack: () -> Unit, onOpenDeck: (Long) -> Unit) {
    AllDecksScreen(AllDecksUiState(vm.decks.map { it.toUi(vm) })) { event ->
        when (event) {
            AllDecksEvent.Back -> onBack()
            is AllDecksEvent.OpenDeck -> onOpenDeck(event.id)
        }
    }
}

// ---------- Screen ----------

/** The full deck list behind Home's "See all". */
@Composable
fun AllDecksScreen(state: AllDecksUiState, onEvent: (AllDecksEvent) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { FLTopBar(title = "", navIcon = NavIcon.Back, onNav = { onEvent(AllDecksEvent.Back) }) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = Spacing.screen, end = Spacing.screen, bottom = Spacing.xxl),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item(key = "title") {
                val n = state.decks.size
                ScreenTitle(
                    title = "Decks",
                    subtitle = when {
                        n == 0 -> "No decks yet"
                        state.dueTotal == 0 -> "$n ${if (n == 1) "deck" else "decks"} · nothing due"
                        else -> "$n ${if (n == 1) "deck" else "decks"} · ${state.dueTotal} cards due"
                    },
                )
            }
            if (state.decks.isEmpty()) {
                item(key = "empty") {
                    GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues()) {
                        EmptyState(
                            icon = Icons.Outlined.Style,
                            title = "No decks yet",
                            message = "Go back and tap + to create or import a deck.",
                        )
                    }
                }
            }
            items(state.decks, key = { it.id }) { deck ->
                HomeDeckRow(deck, Modifier.animateItem()) { onEvent(AllDecksEvent.OpenDeck(deck.id)) }
            }
        }
    }
}

// ---------- Previews ----------

@PreviewLightDark
@Composable
private fun AllDecksPreview() {
    PreviewTheme { AllDecksScreen(AllDecksUiState(PreviewData.decks), onEvent = {}) }
}

@Preview(name = "All decks 200%", fontScale = 2f)
@Composable
private fun AllDecksLargeFontPreview() {
    PreviewTheme { AllDecksScreen(AllDecksUiState(PreviewData.decks), onEvent = {}) }
}
