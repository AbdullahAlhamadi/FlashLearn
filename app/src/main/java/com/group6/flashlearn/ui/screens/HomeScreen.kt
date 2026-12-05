package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CreateNewFolder
import androidx.compose.material.icons.outlined.FileDownload
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.profile.ProfileViewModel
import com.group6.flashlearn.profile.UserProfile
import com.group6.flashlearn.profile.greetingTitle
import com.group6.flashlearn.ui.components.DeckAvatar
import com.group6.flashlearn.ui.components.DeckRow
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLLinearProgress
import com.group6.flashlearn.ui.components.GlassCard
import com.group6.flashlearn.ui.components.LocalBottomBarClearance
import com.group6.flashlearn.ui.components.ProfileAvatarButton
import com.group6.flashlearn.ui.components.ProgressRingTile
import com.group6.flashlearn.ui.components.ScreenTitle
import com.group6.flashlearn.ui.components.SearchField
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatusChip
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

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
    /** The line under the title, e.g. "Saturday, 5 December". */
    val dateText: String = "",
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
    data object SeeAllDecks : HomeEvent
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
    onSeeAllDecks: () -> Unit,
) {
    val profile by profileVm.profile.collectAsStateWithLifecycle()
    var query by rememberSaveable { mutableStateOf("") }
    val (deckHits, cardHits) = if (query.isBlank()) emptyList<Deck>() to emptyList() else vm.search(query)

    val state = HomeUiState(
        profile = profile ?: UserProfile(),
        profileLoaded = profile != null,
        hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY),
        dateText = SimpleDateFormat("EEEE, d MMMM", Locale.getDefault()).format(Date()),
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
            HomeEvent.SeeAllDecks -> onSeeAllDecks()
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

internal fun Deck.toUi(vm: FlashViewModel) = HomeDeckUi(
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
    val clearance = LocalBottomBarClearance.current

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            // Room at the bottom for the floating bar and the add button above it.
            contentPadding = PaddingValues(
                start = Spacing.screen,
                end = Spacing.screen,
                top = Spacing.lg,
                bottom = clearance + FabSize + Spacing.lg,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            item(key = "header") {
                ScreenTitle(
                    title = greetingTitle(state.hour, state.profile.firstName),
                    subtitle = state.dateText.ifEmpty { null },
                    actions = {
                        ProfileAvatarButton(
                            name = state.profile.name,
                            level = state.level,
                            onClick = { onEvent(HomeEvent.OpenProfile) },
                        )
                    },
                    below = if (state.profileLoaded && !hasName) {
                        {
                            TextButton(
                                onClick = { onEvent(HomeEvent.OpenPersonalInfo) },
                                contentPadding = PaddingValues(horizontal = 0.dp),
                                modifier = Modifier.heightIn(min = Sizes.touchTarget),
                            ) {
                                Text("Add your name", style = MaterialTheme.typography.labelLarge, color = FlashTheme.colors.link)
                            }
                        }
                    } else null,
                )
            }
            item(key = "today") { TodayProgressCard(state) { onEvent(HomeEvent.StudyAll) } }
            item(key = "search") {
                SearchField(state.query, { onEvent(HomeEvent.QueryChange(it)) }, placeholder = "Search decks and cards")
            }

            if (state.query.isBlank()) {
                item(key = "decks-header") {
                    SectionHeader(
                        "Decks",
                        Modifier.padding(top = Spacing.lg),
                        count = state.decks.size,
                        onSeeAll = if (state.decks.isNotEmpty()) ({ onEvent(HomeEvent.SeeAllDecks) }) else null,
                    )
                }
                item(key = "decks") {
                    if (state.decks.isEmpty()) {
                        GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                            EmptyState(
                                icon = Icons.Outlined.Style,
                                title = "No decks yet",
                                message = "Create a deck or import one from a friend.",
                                primaryAction = "Create deck" to { showNewDeck = true },
                                secondaryAction = "Import" to { showImport = true },
                            )
                        }
                    } else {
                        DeckCarousel(state.decks) { onEvent(HomeEvent.OpenDeck(it)) }
                    }
                }
            } else {
                searchResults(state, onEvent)
            }
        }

        AddDeckButton(
            onNewDeck = { showNewDeck = true },
            onImport = { showImport = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Spacing.screen, bottom = clearance),
        )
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

private val FabSize = 60.dp

/** "Today's progress": three rings (Due cards · Daily goal · Streak) and the main study button. */
@Composable
private fun TodayProgressCard(state: HomeUiState, onStudyAll: () -> Unit) {
    val due = state.dueCount
    val done = state.reviewedToday
    val goal = state.dailyGoal.coerceAtLeast(1)
    val streak = state.streak
    val ext = FlashTheme.colors

    val tiles: List<@Composable (Modifier) -> Unit> = listOf(
        { m ->
            ProgressRingTile(
                value = "$due",
                title = "Due cards",
                caption = if (due > 0) "$due left to review" else "No cards due today",
                progress = if (done + due == 0) 0f else done.toFloat() / (done + due),
                modifier = m,
            )
        },
        { m ->
            ProgressRingTile(
                value = "${(minOf(done, goal) * 100) / goal}%",
                title = "Daily goal",
                caption = "${minOf(done, goal)} of $goal reviewed",
                progress = done.toFloat() / goal,
                modifier = m,
                color = ext.success,
            )
        },
        { m ->
            ProgressRingTile(
                value = "$streak",
                title = "Streak",
                caption = when {
                    streak == 0 -> "Study today to start one"
                    streak == 1 -> "1 day"
                    else -> "$streak days"
                },
                progress = minOf(streak, 7) / 7f,
                modifier = m,
                color = ext.accent,
            )
        },
    )

    GlassCard(Modifier.fillMaxWidth()) {
        Text("Today's progress", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(Spacing.lg))
        if (LocalDensity.current.fontScale >= 1.5f) {
            // Three rings don't fit side by side with large text: swipe between them instead.
            val pager = rememberPagerState { tiles.size }
            HorizontalPager(pager, Modifier.fillMaxWidth()) { page ->
                tiles[page](Modifier.fillMaxWidth())
            }
            Spacer(Modifier.height(Spacing.md))
            PagerDots(count = tiles.size, current = pager.currentPage, modifier = Modifier.align(Alignment.CenterHorizontally))
        } else {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                tiles.forEach { it(Modifier.weight(1f)) }
            }
        }
        Spacer(Modifier.height(Spacing.xl))
        if (due > 0) {
            FLButton("Start review", onClick = onStudyAll, modifier = Modifier.fillMaxWidth())
        } else {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.semantics(mergeDescendants = true) {}) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = ext.success, modifier = Modifier.size(Sizes.icon))
                Spacer(Modifier.width(Spacing.sm))
                Column {
                    Text("All caught up", style = MaterialTheme.typography.labelLarge)
                    Text(state.nextReviewText, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun PagerDots(count: Int, current: Int, modifier: Modifier = Modifier) {
    Row(modifier.clearAndSetSemantics { contentDescription = "Page ${current + 1} of $count" }, horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        repeat(count) { i ->
            Box(
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(
                        if (i == current) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    ),
            )
        }
    }
}

/** Horizontal row of square glass deck cards. */
@Composable
private fun DeckCarousel(decks: List<HomeDeckUi>, onOpen: (Long) -> Unit) {
    LazyRow(
        // Bleed to the screen edges while keeping the first card aligned with the content.
        modifier = Modifier
            .fillMaxWidth()
            .layout { measurable, constraints ->
                val extra = Spacing.screen.roundToPx() * 2
                val placeable = measurable.measure(
                    constraints.copy(minWidth = constraints.maxWidth + extra, maxWidth = constraints.maxWidth + extra),
                )
                layout(constraints.maxWidth, placeable.height) { placeable.place(-extra / 2, 0) }
            },
        contentPadding = PaddingValues(horizontal = Spacing.screen),
        horizontalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        items(decks, key = { it.id }) { deck -> DeckSquare(deck) { onOpen(deck.id) } }
    }
}

@Composable
private fun DeckSquare(deck: HomeDeckUi, onClick: () -> Unit) {
    val tone = FlashTheme.deckTone(deck.color, deck.id)
    val pct = (deck.mastery * 100).toInt()
    // Wider with large text so two-word names still fit on two lines.
    val width = if (LocalDensity.current.fontScale >= 1.5f) DeckSquareSize + 64.dp else DeckSquareSize
    GlassCard(
        modifier = Modifier
            .width(width)
            .heightIn(min = DeckSquareSize)
            .semantics(mergeDescendants = true) {},
        onClick = onClick,
        onClickLabel = "Open deck",
        padding = PaddingValues(Spacing.lg),
    ) {
        DeckAvatar(deck.name, tone)
        Spacer(Modifier.height(Spacing.md))
        Text(deck.name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
        Text(
            when {
                deck.due > 0 -> "${deck.due} due"
                deck.cardCount == 0 -> "No cards yet"
                else -> "Nothing due"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = if (deck.due > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(Spacing.sm))
        FLLinearProgress(
            progress = deck.mastery,
            height = Sizes.progressDeck,
            color = tone.color,
            description = "${deck.name}, $pct% mastered",
        )
    }
}

private val DeckSquareSize = 156.dp

/** Primary round button above the floating bar; opens "New deck" / "Import deck". */
@Composable
private fun AddDeckButton(onNewDeck: () -> Unit, onImport: () -> Unit, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        FloatingActionButton(
            onClick = { open = true },
            modifier = Modifier.size(FabSize),
            shape = CircleShape,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
            elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Add a deck", modifier = Modifier.size(28.dp))
        }
        DropdownMenu(
            expanded = open,
            onDismissRequest = { open = false },
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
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
internal fun HomeDeckRow(deck: HomeDeckUi, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val count = deck.cardCount
    DeckRow(
        name = deck.name,
        subtitle = "$count ${if (count == 1) "card" else "cards"}",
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
            GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(0.dp)) {
                EmptyState(
                    icon = Icons.Outlined.SearchOff,
                    title = "No matches for '${query.trim()}'",
                    message = "Try a different word, or check the spelling.",
                )
            }
        }
        return
    }
    if (decks.isNotEmpty()) {
        item(key = "h-decks") { SectionHeader("Decks", Modifier.padding(top = Spacing.lg), count = decks.size) }
        items(decks, key = { "d${it.id}" }) { deck ->
            HomeDeckRow(deck, Modifier.animateItem()) { onEvent(HomeEvent.OpenDeck(deck.id)) }
        }
    }
    if (cards.isNotEmpty()) {
        item(key = "h-cards") { SectionHeader("Cards", Modifier.padding(top = Spacing.lg), count = cards.size) }
        items(cards, key = { "c${it.id}" }) { card ->
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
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

/** Marks every match of [query] in [text] (SemiBold + link color). */
@Composable
private fun highlight(text: String, query: String): AnnotatedString {
    val q = query.trim()
    val style = SpanStyle(fontWeight = FontWeight.SemiBold, color = FlashTheme.colors.link)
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

@PreviewLightDark
@Composable
private fun HomeAllCaughtUpPreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 21, due = 0, reviewed = 25), onEvent = {}) }
}

@Preview(name = "Home, no decks")
@Composable
private fun HomeEmptyPreview() {
    PreviewTheme { HomeScreen(PreviewData.home(PreviewData.profile, hour = 14).copy(decks = emptyList()), onEvent = {}) }
}
