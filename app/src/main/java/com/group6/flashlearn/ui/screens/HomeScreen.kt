package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.ui.components.DeckRow
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLCard
import com.group6.flashlearn.ui.components.FLLinearProgress
import com.group6.flashlearn.ui.components.SearchField
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatusChip
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Spacing

@Composable
fun HomeScreen(vm: FlashViewModel, onOpenDeck: (Long) -> Unit, onStudyAll: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var showNewDeck by remember { mutableStateOf(false) }
    var showImport by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(key = "header") { Header(vm.streak()) }
        item(key = "hero") { HeroCard(vm, onStudyAll) }
        item(key = "search") {
            SearchField(query, { query = it }, placeholder = "Search decks and cards", modifier = Modifier.padding(top = Spacing.md))
        }

        if (query.isBlank()) {
            item(key = "decks-header") {
                SectionHeader("Your decks", Modifier.padding(top = Spacing.md)) {
                    AddMenu(onNewDeck = { showNewDeck = true }, onImport = { showImport = true })
                }
            }
            if (vm.decks.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Outlined.Style,
                        title = "No decks yet",
                        message = "Create a deck or import one from a friend.",
                        primaryAction = "Create deck" to { showNewDeck = true },
                        secondaryAction = "Import" to { showImport = true },
                    )
                }
            }
            items(vm.decks, key = { it.id }) { deck ->
                HomeDeckRow(vm, deck, Modifier.animateItem()) { onOpenDeck(deck.id) }
            }
        } else {
            searchResults(vm, query, onOpenDeck)
        }
    }

    if (showNewDeck) {
        DeckSheet(
            initial = null,
            onDismiss = { showNewDeck = false },
            onSave = { name, desc ->
                showNewDeck = false
                onOpenDeck(vm.addDeck(name, desc))
            },
        )
    }

    if (showImport) {
        ImportSheet(
            onDismiss = { showImport = false },
            onImport = { text ->
                val id = vm.importDeck(text)
                if (id != null) {
                    showImport = false
                    onOpenDeck(id)
                }
                id != null
            },
        )
    }
}

@Composable
private fun Header(streak: Int) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text("FlashLearn", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Ready for today's review?",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        StatusChip(
            text = "$streak",
            icon = Icons.Rounded.LocalFireDepartment,
            container = FlashTheme.colors.accentContainer,
            content = FlashTheme.colors.onAccentContainer,
            modifier = Modifier.semantics(mergeDescendants = true) { contentDescription = "$streak-day streak" },
        )
    }
}

@Composable
private fun HeroCard(vm: FlashViewModel, onStudyAll: () -> Unit) {
    val due = vm.dueCards().size
    val done = vm.reviewedToday()
    // Light: solid primary. Dark: primaryContainer, so text never sits white-on-lavender.
    val dark = FlashTheme.isDark
    val container = if (dark) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.primary
    val content = if (dark) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onPrimary

    FLCard(
        color = container,
        contentColor = content,
        modifier = Modifier.fillMaxWidth(),
        padding = PaddingValues(Spacing.lg + Spacing.xs),
    ) {
        if (due > 0) {
            Text("$due cards due today", style = MaterialTheme.typography.titleLarge)
            Spacer(Modifier.height(Spacing.lg))
            Text(
                "Daily goal · ${minOf(done, vm.dailyGoal)} of ${vm.dailyGoal}",
                style = MaterialTheme.typography.labelMedium,
            )
            Spacer(Modifier.height(Spacing.sm))
            FLLinearProgress(
                progress = done.toFloat() / vm.dailyGoal,
                color = content,
                trackColor = content.copy(alpha = 0.25f),
                description = "Daily goal, $done of ${vm.dailyGoal} cards",
            )
            Spacer(Modifier.height(Spacing.lg + Spacing.xs))
            FLButton(
                "Start review",
                onClick = onStudyAll,
                modifier = Modifier.fillMaxWidth(),
                containerColor = content,
                contentColor = container,
            )
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(Spacing.xxl))
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text("All caught up!", style = MaterialTheme.typography.titleLarge)
                    Text(nextReviewText(vm), style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}

private fun nextReviewText(vm: FlashViewModel): String {
    val next = vm.nextDueDay() ?: return if (vm.cards.isEmpty()) "Add some cards to start studying" else "Nothing scheduled"
    return when (val days = next - vm.today) {
        1 -> "Next review tomorrow"
        else -> "Next review in $days days"
    }
}

@Composable
private fun AddMenu(onNewDeck: () -> Unit, onImport: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        IconButton(onClick = { open = true }) {
            Icon(Icons.Outlined.Add, contentDescription = "Add a deck")
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = MaterialTheme.shapes.medium,
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            DropdownMenuItem(
                text = { Text("New deck", style = MaterialTheme.typography.bodyLarge) },
                leadingIcon = { Icon(Icons.Outlined.CreateNewFolder, contentDescription = null) },
                onClick = { open = false; onNewDeck() },
            )
            DropdownMenuItem(
                text = { Text("Import deck", style = MaterialTheme.typography.bodyLarge) },
                leadingIcon = { Icon(Icons.Outlined.FileDownload, contentDescription = null) },
                onClick = { open = false; onImport() },
            )
        }
    }
}

@Composable
private fun HomeDeckRow(vm: FlashViewModel, deck: Deck, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val count = vm.cardsOf(deck.id).size
    val mastery = vm.mastery(deck.id)
    DeckRow(
        name = deck.name,
        subtitle = "$count ${if (count == 1) "card" else "cards"} · ${(mastery * 100).toInt()}% mastered",
        due = vm.dueCards(deck.id).size,
        mastery = mastery,
        tone = FlashTheme.deckTone(deck.color, deck.id),
        onClick = onClick,
        modifier = modifier,
    )
}

private fun LazyListScope.searchResults(
    vm: FlashViewModel,
    query: String,
    onOpenDeck: (Long) -> Unit,
) {
    val (decks, cards) = vm.search(query)
    if (decks.isEmpty() && cards.isEmpty()) {
        item(key = "no-results") {
            EmptyState(
                icon = Icons.Outlined.SearchOff,
                title = "No matches for '${query.trim()}'",
                message = "Try a different word, or check the spelling.",
            )
        }
        return
    }
    if (decks.isNotEmpty()) {
        item(key = "h-decks") { SectionHeader("Decks · ${decks.size}", Modifier.padding(top = Spacing.md)) }
        items(decks, key = { "d${it.id}" }) { deck ->
            HomeDeckRow(vm, deck, Modifier.animateItem()) { onOpenDeck(deck.id) }
        }
    }
    if (cards.isNotEmpty()) {
        item(key = "h-cards") { SectionHeader("Cards · ${cards.size}", Modifier.padding(top = Spacing.md)) }
        items(cards, key = { "c${it.id}" }) { card ->
            val deck = vm.deck(card.deckId)
            FLCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                shape = MaterialTheme.shapes.medium,
                onClick = { onOpenDeck(card.deckId) },
                onClickLabel = "Open deck",
            ) {
                Text(highlight(card.front, query), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    highlight(card.back, query),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (deck != null) {
                    Spacer(Modifier.height(Spacing.sm))
                    val tone = FlashTheme.deckTone(deck.color, deck.id)
                    StatusChip(deck.name, container = tone.container, content = tone.color)
                }
            }
        }
    }
}

/** Marks every match of [query] in [text] (SemiBold + primary). */
@Composable
private fun highlight(text: String, query: String): AnnotatedString {
    val q = query.trim()
    val style = SpanStyle(fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
    if (q.isEmpty()) return AnnotatedString(text)
    return buildAnnotatedString {
        var start = 0
        while (true) {
            val i = text.indexOf(q, start, ignoreCase = true)
            if (i < 0) break
            append(text.substring(start, i))
            withStyle(style) { append(text.substring(i, i + q.length)) }
            start = i + q.length
        }
        append(text.substring(start))
    }
}
