package com.group6.flashlearn.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.key
import kotlinx.coroutines.launch
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Rating
import com.group6.flashlearn.data.Scheduler
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.FLDivider
import com.group6.flashlearn.ui.components.FLLinearProgress
import com.group6.flashlearn.ui.components.FLTopBar
import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.components.RatingButton
import com.group6.flashlearn.ui.components.StatTile
import com.group6.flashlearn.ui.components.StatusChip
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Spacing
import com.group6.flashlearn.data.Card as FlashCard

/**
 * Active recall: see the question, try to remember, flip, then rate. The rating feeds the spaced
 * repetition scheduler. [studyAll] studies every card in the deck, not only the due ones.
 */
@Composable
fun StudyScreen(vm: FlashViewModel, deckId: Long?, studyAll: Boolean = false, onDone: () -> Unit) {
    var session by remember { mutableIntStateOf(0) }
    val queue = remember(session) {
        val source = if (studyAll && session == 0 && deckId != null) vm.cardsOf(deckId) else vm.dueCards(deckId)
        mutableStateListOf<FlashCard>().apply { addAll(source.shuffled()) }
    }
    var revealed by remember(session) { mutableStateOf(false) }
    var flippedOnce by remember { mutableStateOf(false) }
    var reviewed by remember(session) { mutableIntStateOf(0) }
    var correct by remember(session) { mutableIntStateOf(0) }
    val xpStart = remember(session) { vm.xp }
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val animate = FlashTheme.motionMillis > 0
    // Rating animation: the rated card flies off (left for Again/Hard, right for Good/Easy) with a
    // coloured stamp, then the next card grows in. Skipped when animations are turned off.
    var leaving by remember(session) { mutableStateOf<Rating?>(null) }
    val exit = remember { Animatable(0f) }
    val enter = remember { Animatable(1f) }
    val title = deckId?.let { vm.deck(it)?.name } ?: "Daily review"
    val total = reviewed + queue.size

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FLTopBar(title = title, navIcon = NavIcon.Close, onNav = onDone, navDescription = "End session") {
                if (queue.isNotEmpty()) {
                    Text(
                        "${reviewed + 1} / $total",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .padding(end = Spacing.lg)
                            .semantics { contentDescription = "Card ${reviewed + 1} of $total" },
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = Spacing.screen)
                .padding(bottom = Spacing.lg),
        ) {
            if (queue.isEmpty()) {
                if (reviewed == 0) {
                    Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        EmptyState(Icons.Rounded.TaskAlt, "All caught up!", "No cards are due right now.")
                    }
                    FLButton("Done", onClick = onDone, modifier = Modifier.fillMaxWidth())
                } else {
                    SessionComplete(
                        reviewed = reviewed,
                        correct = correct,
                        xpGained = vm.xp - xpStart,
                        moreDue = vm.dueCards(deckId).isNotEmpty(),
                        onDone = onDone,
                        onReviewMore = { session++ },
                    )
                }
                return@Column
            }
            val card = queue.first()

            FLLinearProgress(
                progress = reviewed.toFloat() / total,
                modifier = Modifier.padding(bottom = Spacing.lg),
                description = "$reviewed of $total reviewed",
            )

            val (dx, dy) = leaving?.flyDirection() ?: (0f to 0f)
            Box(
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .graphicsLayer {
                        val e = exit.value
                        translationX = dx * size.width * 1.15f * e
                        translationY = dy * size.height * 0.35f * e
                        rotationZ = dx * 12f * e
                        val grow = 0.92f + 0.08f * enter.value
                        scaleX = grow
                        scaleY = grow
                        alpha = enter.value * (1f - 0.4f * e)
                    },
            ) {
                // A new key per review so the next card starts on its question side instead of
                // turning back from the answer (which used to flash the next card's answer).
                key(reviewed) {
                    FlipCard(
                        front = card.front,
                        back = card.back,
                        revealed = revealed,
                        showHint = !flippedOnce,
                        onFlip = {
                            if (leaving == null) {
                                revealed = !revealed
                                flippedOnce = true
                            }
                        },
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                leaving?.let { rating ->
                    val (container, content) = ratingColors(rating)
                    val stamp = (exit.value * 3f).coerceAtMost(1f)
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(MaterialTheme.shapes.large)
                            .background(container.copy(alpha = 0.45f * stamp)),
                    )
                    Text(
                        rating.label,
                        style = MaterialTheme.typography.headlineMedium,
                        color = content,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .graphicsLayer {
                                alpha = stamp
                                rotationZ = -dx * 10f
                                val pop = 0.7f + 0.3f * stamp
                                scaleX = pop
                                scaleY = pop
                            }
                            .clip(CircleShape)
                            .background(container)
                            .padding(horizontal = Spacing.xl, vertical = Spacing.md),
                    )
                }
            }

            Spacer(Modifier.height(Spacing.lg))

            if (!revealed) {
                FLButton(
                    "Show answer",
                    onClick = { revealed = true; flippedOnce = true },
                    modifier = Modifier.fillMaxWidth(),
                )
            } else {
                Text(
                    "How well did you remember it?",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = Spacing.sm),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Rating.entries.forEach { rating ->
                        val (container, content) = ratingColors(rating)
                        RatingButton(
                            label = rating.label,
                            hint = Scheduler.previewLabel(card, rating),
                            container = container,
                            content = content,
                            modifier = Modifier.weight(1f),
                            onClick = onClick@{
                                if (leaving != null) return@onClick // already animating this card away
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                fun commit() {
                                    val updated = vm.rate(card, rating)
                                    reviewed++
                                    if (rating != Rating.AGAIN) correct++
                                    queue.removeAt(0)
                                    if (rating == Rating.AGAIN) queue.add(updated) // see it again this session
                                    revealed = false
                                }
                                if (!animate) {
                                    commit()
                                    return@onClick
                                }
                                leaving = rating
                                scope.launch {
                                    exit.animateTo(1f, tween(320, easing = FastOutLinearInEasing))
                                    commit()
                                    leaving = null
                                    exit.snapTo(0f)
                                    enter.snapTo(0f)
                                    enter.animateTo(1f, tween(240, easing = LinearOutSlowInEasing))
                                }
                            },
                        )
                    }
                }
            }
        }
    }
}

/** Where a rated card flies: left when you struggled, right when you knew it. */
private fun Rating.flyDirection(): Pair<Float, Float> = when (this) {
    Rating.AGAIN -> -1f to 0f
    Rating.HARD -> -1f to 0.6f
    Rating.GOOD -> 1f to 0f
    Rating.EASY -> 1f to -0.6f
}

@Composable
private fun ratingColors(rating: Rating) = when (rating) {
    Rating.AGAIN -> MaterialTheme.colorScheme.errorContainer to MaterialTheme.colorScheme.onErrorContainer
    Rating.HARD -> FlashTheme.colors.accentContainer to FlashTheme.colors.onAccentContainer
    Rating.GOOD -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
    Rating.EASY -> FlashTheme.colors.successContainer to FlashTheme.colors.onSuccessContainer
}

@Composable
private fun FlipCard(
    front: String,
    back: String,
    revealed: Boolean,
    showHint: Boolean,
    onFlip: () -> Unit,
    modifier: Modifier,
) {
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = tween(if (FlashTheme.motionMillis == 0) 0 else 300, easing = FastOutSlowInEasing),
        label = "flip",
    )
    // No ripple on the big card: a slight press scale instead.
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.98f else 1f, tween(120), label = "press")
    val border = FlashTheme.colors.hairline

    Box(
        modifier
            .scale(scale)
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, border, MaterialTheme.shapes.large)
            .clickable(interactionSource = interaction, indication = null, onClick = onFlip)
            .semantics(mergeDescendants = true) {
                contentDescription = if (revealed) "Answer: $back" else "Question: $front"
                onClick(label = if (revealed) "Show question" else "Show answer") { onFlip(); true }
            },
    ) {
        if (rotation <= 90f) {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusChip("Question")
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    AutoShrinkText(front, MaterialTheme.typography.titleLarge)
                }
                if (showHint) {
                    Text(
                        "Tap to flip",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            Column(
                Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
                    .padding(Spacing.xl),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                StatusChip(
                    "Answer",
                    container = FlashTheme.colors.successContainer,
                    content = FlashTheme.colors.onSuccessContainer,
                )
                Spacer(Modifier.height(Spacing.md))
                Text(
                    front,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(Spacing.lg))
                FLDivider()
                // Answer centred in the space left; scrolls if it is very long.
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .heightIn(min = maxHeight),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            back,
                            style = MaterialTheme.typography.titleLarge,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = Spacing.lg),
                        )
                    }
                }
            }
        }
    }
}

/** Up to 6 lines; shrinks the text (down to 16sp) instead of cutting long questions off. */
@Composable
private fun AutoShrinkText(text: String, style: TextStyle) {
    var fontSize by remember(text) { mutableStateOf(style.fontSize) }
    Text(
        text,
        style = style.copy(fontSize = fontSize, lineHeight = fontSize * 1.27f),
        textAlign = TextAlign.Center,
        maxLines = 6,
        onTextLayout = { result ->
            if (result.hasVisualOverflow && fontSize.value > 16f) fontSize = (fontSize.value - 1f).sp
        },
    )
}

@Composable
private fun SessionComplete(
    reviewed: Int,
    correct: Int,
    xpGained: Int,
    moreDue: Boolean,
    onDone: () -> Unit,
    onReviewMore: () -> Unit,
) {
    val animate = FlashTheme.motionMillis > 0
    val iconScale = remember { Animatable(if (animate) 0.6f else 1f) }
    LaunchedEffect(Unit) { if (animate) iconScale.animateTo(1f, tween(200, easing = FastOutSlowInEasing)) }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                Modifier
                    .scale(iconScale.value)
                    .size(Spacing.xxl * 3)
                    .clip(CircleShape)
                    .background(FlashTheme.colors.successContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = FlashTheme.colors.success, modifier = Modifier.size(Spacing.xxl * 1.5f))
            }
            Spacer(Modifier.height(Spacing.xl))
            Text("Session complete", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(Spacing.xl))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                StatTile("$reviewed", "Reviewed", Modifier.weight(1f))
                StatTile("${correct * 100 / reviewed}%", "Remembered", Modifier.weight(1f))
                StatTile(
                    "+$xpGained",
                    "XP",
                    Modifier.weight(1f),
                    color = FlashTheme.colors.accentContainer,
                    contentColor = FlashTheme.colors.onAccentContainer,
                )
            }
        }
        Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            FLButton("Done", onClick = onDone, modifier = Modifier.fillMaxWidth())
            if (moreDue) {
                FLButton("Review more", onClick = onReviewMore, style = FLButtonStyle.Outlined, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
