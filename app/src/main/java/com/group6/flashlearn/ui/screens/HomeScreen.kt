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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.profile.ProfileViewModel
import com.group6.flashlearn.profile.UserProfile
import com.group6.flashlearn.profile.greetingSubtitle
import com.group6.flashlearn.profile.greetingTitle
import com.group6.flashlearn.ui.components.DeckRow
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLCard
import com.group6.flashlearn.ui.components.FLLinearProgress
import com.group6.flashlearn.ui.components.GreetingHeader
import com.group6.flashlearn.ui.components.SearchField
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatusChip
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Spacing
import java.util.Calendar

// ---------- State ----------

data class HomeDeckUi(
    val id: Long,
    val name: String,
    val color: Long,
    val cardCount: Int,
    val due: Int,
    val mastery: Float,
)

data class HomeCardHitUi(
    val id: Long,
    val deckId: Long,
    val front: String,
    val back: String,
    val deckName: String?,
    val deckColor: Long,
)

data class HomeUiState(
    val profile: UserProfile = UserProfile(),
    /** False until the saved profile has been read; hides the "Add your name" link meanwhile. */
    val profileLoaded: Boolean = true,
    /** 0–23, passed in so the greeting can be previewed for any time of day. */
    val hour: Int = 9,
    val level: Int = 1,
    val streak: Int = 0,
    val dueCount: Int = 0,
    val reviewedToday: Int = 0,
    val dailyGoal: Int = 20,
    val nextReviewText: String = "",
    val decks: List<HomeDeckUi> = emptyList(),
    val query: String = "",
    val deckHits: List<HomeDeckUi> = emptyList(),
    val cardHits: List<HomeCardHitUi> = emptyList(),
)

sealed interface HomeEvent {
    data class OpenDeck(val id: Long) : HomeEvent
    data object StudyAll : HomeEvent
    data object OpenProfile : HomeEvent
    data object OpenPersonalInfo : HomeEvent
    data class QueryChange(val query: String) : HomeEvent
    data class CreateDeck(val name: String, val description: String) : HomeEvent
    /** [onResult] is called right away with whether the text could be imported. */
    data class ImportDeck(val text: String, val onResult: (Boolean) -> Unit) : HomeEvent
}

// ---------- Route (stateful) ----------

@Composable
fun HomeRoute(
    vm: FlashViewModel,
    profileVm: ProfileViewModel,
    onOpenDeck: (Long) -> Unit,
    onStudyAll: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenPersonalInfo: () -> Unit,
) {
    val profile by profileVm.profile.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val (deckHits, cardHits) = if (query.isBlank()) emptyList<Deck>() to emptyList() else vm.search(query)

    val state = HomeUiState(
        profile = profile ?: UserProfile(),
        profileLoaded = profile != null,
        hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        level = vm.level,
        streak = vm.streak(),
        dueCount = vm.dueCards().size,
        reviewedToday = vm.reviewedToday(),
        dailyGoal = vm.dailyGoal,
        nextReviewText = nextReviewText(vm),
        decks = vm.decks.map { it.toUi(vm) },
        query = query,
        deckHits = deckHits.map { it.toUi(vm) },
        cardHits = cardHits.map { c ->
            val deck = vm.deck(c.deckId)
            HomeCardHitUi(c.id, c.deckId, c.front, c.back, deck?.name, deck?.color ?: 0L)
        },
    )

    HomeScreen(state) { event ->
        when (event) {
            is HomeEvent.OpenDeck -> onOpenDeck(event.id)
            HomeEvent.StudyAll -> onStudyAll()
            HomeEvent.OpenProfile -> onOpenProfile()
            HomeEvent.OpenPersonalInfo -> onOpenPersonalInfo()
            is HomeEvent.QueryChange -> query = event.query
            is HomeEvent.CreateDeck -> onOpenDeck(vm.addDeck(event.name, event.description))
            is HomeEvent.ImportDeck -> {
                val id = vm.importDeck(event.text)
                event.onResult(id != null)
                if (id != null) onOpenDeck(id)
            }
        }
    }
}

private fun Deck.toUi(vm: FlashViewModel) = HomeDeckUi(
    id = id,
    name = name,
    color = color,
    cardCount = vm.cardsOf(id).size,
    due = vm.dueCards(id).size,
    mastery = vm.mastery(id),
)

private fun nextReviewText(vm: FlashViewModel): String {
    val next = vm.nextDueDay() ?: return if (vm.cards.isEmpty()) "Add some cards to start studying" else "Nothing scheduled"
    return when (val days = next - vm.today) {
        1 -> "Next review tomorrow"
        else -> "Next review in $days days"
    }
}

// ---------- Screen (stateless) ----------

@Composable
fun HomeScreen(state: HomeUiState, onEvent: (HomeEvent) -> Unit) {
    var showNewDeck by remember { mutableStateOf(false) }
    var showImport by remember { mutableStateOf(false) }
    val hasName = state.profile.hasName

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.screen, vertical = Spacing.lg),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        item(key = "header") {
            GreetingHeader(
                title = greetingTitle(state.hour, state.profile.firstName),
                // No saved name: the second line becomes the "Add your name" link.
                subtitle = if (hasName || !state.profileLoaded) {
                    greetingSubtitle(state.dueCount, state.reviewedToday, state.dailyGoal)
                } else null,
                name = state.profile.name,
                level = state.level,
                streak = state.streak,
                onAvatarClick = { onEvent(HomeEvent.OpenProfile) },
                onAddNameClick = { onEvent(HomeEvent.OpenPersonalInfo) },
            )
        }
        item(key = "hero") { HeroCard(state) { onEvent(HomeEvent.StudyAll) } }
        item(key = "search") {
            SearchField(
                state.query,
                { onEvent(HomeEvent.QueryChange(it)) },
                placeholder = "Search decks and cards",
                modifier = Modifier.padding(top = Spacing.md),
            )
        }

        if (state.query.isBlank()) {
            item(key = "decks-header") {
                SectionHeader("Your decks", Modifier.padding(top = Spacing.md)) {
                    AddMenu(onNewDeck = { showNewDeck = true }, onImport = { showImport = true })
                }
            }
            if (state.decks.isEmpty()) {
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
            items(state.decks, key = { it.id }) { deck ->
                HomeDeckRow(deck, Modifier.animateItem()) { onEvent(HomeEvent.OpenDeck(deck.id)) }
            }
        } else {
            searchResults(state, onEvent)
        }
    }

    if (showNewDeck) {
        DeckSheet(
            initial = null,
            onDismiss = { showNewDeck = false },
            onSave = { name, desc ->
                showNewDeck = false
                onEvent(HomeEvent.CreateDeck(name, desc))
            },
        )
    }

    if (showImport) {
        ImportSheet(
            onDismiss = { showImport = false },
            onImport = { text ->
                var ok = false
                onEvent(HomeEvent.ImportDeck(text) { ok = it })
                if (ok) showImport = false
                ok
            },
        )
    }
}

@Composable
private fun HeroCard(state: HomeUiState, onStudyAll: () -> Unit) {
    val due = state.dueCount
    val done = state.reviewedToday
    val goal = state.dailyGoal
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
            Text("Daily goal · ${minOf(done, goal)} of $goal", style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(Spacing.sm))
            FLLinearProgress(
                progress = done.toFloat() / goal,
                color = content,
                trackColor = content.copy(alpha = 0.25f),
                description = "Daily goal, $done of $goal cards",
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
                    Text(state.nextReviewText, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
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
private fun HomeDeckRow(deck: HomeDeckUi, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val count = deck.cardCount
    DeckRow(
        name = deck.name,
        subtitle = "$count ${if (count == 1) "card" else "cards"} · ${(deck.mastery * 100).toInt()}% mastered",
        due = deck.due,
        mastery = deck.mastery,
        tone = FlashTheme.deckTone(deck.color, deck.id),
        onClick = onClick,
        modifier = modifier,
    )
}

private fun LazyListScope.searchResults(state: HomeUiState, onEvent: (HomeEvent) -> Unit) {
    val query = state.query
    val decks = state.deckHits
    val cards = state.cardHits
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
            HomeDeckRow(deck, Modifier.animateItem()) { onEvent(HomeEvent.OpenDeck(deck.id)) }
        }
    }
    if (cards.isNotEmpty()) {
        item(key = "h-cards") { SectionHeader("Cards · ${cards.size}", Modifier.padding(top = Spacing.md)) }
        items(cards, key = { "c${it.id}" }) { card ->
            FLCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                shape = MaterialTheme.shapes.medium,
                onClick = { onEvent(HomeEvent.OpenDeck(card.deckId)) },
                onClickLabel = "Open deck",
            ) {
                Text(highlight(card.front, query), style = MaterialTheme.typography.bodyLarge)
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    highlight(card.back, query),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                if (card.deckName != null) {
                    Spacer(Modifier.height(Spacing.sm))
                    val tone = FlashTheme.deckTone(card.deckColor, card.deckId)
                    StatusChip(card.deckName, container = tone.container, content = tone.color)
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

// ---------- Previews ----------

@PreviewLightDark
@Composable
private fun HomeWithNamePreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 9), onEvent = {}) }
}

@PreviewLightDark
@Composable
private fun HomeNoNamePreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.emptyProfile, hour = 9), onEvent = {}) }
}

@Preview(name = "Home 200% font", fontScale = 2f)
@Composable
private fun HomeLargeFontPreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 9), onEvent = {}) }
}

@Preview(name = "Morning (9:00)")
@Composable
private fun HomeMorningPreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 9), onEvent = {}) }
}

@Preview(name = "Afternoon (14:00)")
@Composable
private fun HomeAfternoonPreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 14, due = 0, reviewed = 15), onEvent = {}) }
}

@Preview(name = "Evening (21:00)")
@Composable
private fun HomeEveningPreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 21, due = 0, reviewed = 25), onEvent = {}) }
}
