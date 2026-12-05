package com.group6.flashlearn.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.settings.QuizTimerMode
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.GlassCard
import com.group6.flashlearn.ui.components.FLLinearProgress
import com.group6.flashlearn.ui.components.FLTextField
import com.group6.flashlearn.ui.components.FLTopBar
import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.components.ProgressRing
import com.group6.flashlearn.ui.components.QuizOption
import com.group6.flashlearn.ui.components.QuizOptionState
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatusChip
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing
import kotlinx.coroutines.delay
import kotlin.random.Random
import com.group6.flashlearn.data.Card as FlashCard

// ---------- Question generation ----------

sealed interface Question {
    val prompt: String
}

data class MultipleChoice(override val prompt: String, val options: List<String>, val answer: Int) : Question
data class TrueFalse(override val prompt: String, val shownAnswer: String, val isTrue: Boolean) : Question
data class Typed(override val prompt: String, val answer: String) : Question

/** Builds a mixed quiz from a deck. Wrong options are drawn from other cards. */
fun buildQuiz(cards: List<FlashCard>, size: Int = 8): List<Question> {
    return cards.shuffled().take(size).mapIndexed { i, card ->
        val others = cards.map { it.back }.distinct().filter { it != card.back }
        when {
            others.isEmpty() -> Typed(card.front, card.back)
            i % 3 == 0 -> {
                val options = (others.shuffled().take(3) + card.back).shuffled()
                MultipleChoice(card.front, options, options.indexOf(card.back))
            }
            i % 3 == 1 -> {
                val truth = Random.nextBoolean()
                TrueFalse(card.front, if (truth) card.back else others.random(), truth)
            }
            else -> Typed(card.front, card.back)
        }
    }
}

private fun normalize(s: String) = s.lowercase().filter { it.isLetterOrDigit() }

/** "45s" under a minute, otherwise "2:05". */
private fun formatTimeLeft(seconds: Int) =
    if (seconds < 60) "${seconds}s" else "%d:%02d".format(seconds / 60, seconds % 60)

private fun Question.correctText() = when (this) {
    is MultipleChoice -> options[answer]
    is TrueFalse -> if (isTrue) "True" else "False"
    is Typed -> answer
}

private fun Question.typeLabel() = when (this) {
    is MultipleChoice -> "Multiple choice"
    is TrueFalse -> "True or false"
    is Typed -> "Type the answer"
}

// ---------- Screen ----------

@Composable
fun QuizScreen(vm: FlashViewModel, deckId: Long, onExit: () -> Unit) {
    val deckName = vm.deck(deckId)?.name ?: "Quiz"
    val timed = vm.timedQuizzes
    val secondsPerQuestion = vm.quizSeconds
    val wholeQuiz = vm.quizTimerMode == QuizTimerMode.WHOLE_QUIZ
    val haptics = LocalHapticFeedback.current
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(round) { buildQuiz(vm.cardsOf(deckId)) }

    var index by remember(round) { mutableIntStateOf(0) }
    var score by remember(round) { mutableIntStateOf(0) }
    var answered by remember(round) { mutableStateOf(false) }
    var wasCorrect by remember(round) { mutableStateOf(false) }
    var timedOut by remember(round) { mutableStateOf(false) }
    var chosen by remember(round) { mutableIntStateOf(-1) }      // MCQ option, or 0/1 for True/False
    var typed by remember(round) { mutableStateOf("") }
    var timeLeft by remember(round) {
        mutableIntStateOf(if (wholeQuiz) secondsPerQuestion * questions.size else secondsPerQuestion)
    }
    var quizTimeUp by remember(round) { mutableStateOf(false) }   // whole-quiz countdown reached zero
    var finished by remember(round) { mutableStateOf(false) }
    val mistakes = remember(round) { mutableStateListOf<Question>() }

    fun submit(correct: Boolean, outOfTime: Boolean = false) {
        if (answered) return
        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
        answered = true
        wasCorrect = correct
        timedOut = outOfTime
        if (correct) score++ else mistakes.add(questions[index])
    }

    fun next() {
        if (quizTimeUp) {
            // Out of time for the whole quiz: the questions not reached count as missed.
            mistakes.addAll(questions.drop(index + 1))
            finished = true
            vm.recordQuiz(deckId, score, questions.size)
        } else if (index == questions.lastIndex) {
            finished = true
            vm.recordQuiz(deckId, score, questions.size)
        } else {
            index++
            answered = false
            timedOut = false
            chosen = -1
            typed = ""
        }
    }

    // Optional countdown (Settings → Timed quizzes). Per question it restarts for every question;
    // for the whole quiz it keeps going across questions and pauses while feedback is shown.
    LaunchedEffect(round, index, answered, finished, timed, wholeQuiz) {
        if (!timed || answered || finished || questions.isEmpty()) return@LaunchedEffect
        if (!wholeQuiz) timeLeft = secondsPerQuestion
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        if (wholeQuiz) quizTimeUp = true
        submit(false, outOfTime = true)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FLTopBar(title = "Quiz · $deckName", navIcon = NavIcon.Close, onNav = onExit, navDescription = "Exit quiz") {
                if (timed && !finished && questions.isNotEmpty()) {
                    val urgent = timeLeft <= 5 && !answered
                    StatusChip(
                        formatTimeLeft(timeLeft),
                        icon = Icons.Outlined.Timer,
                        container = if (urgent) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                        content = if (urgent) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(end = Spacing.lg),
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding(),
        ) {
            when {
                questions.isEmpty() -> EmptyState(
                    icon = Icons.Rounded.Quiz,
                    title = "Not enough cards",
                    message = "Add at least two cards to this deck to take a quiz.",
                    primaryAction = "Back to deck" to onExit,
                )
                finished -> QuizResult(
                    score = score,
                    total = questions.size,
                    best = vm.bestScores[deckId] ?: 0,
                    mistakes = mistakes,
                    onRetry = { round++ },
                    onExit = onExit,
                )
                else -> {
                    val q = questions[index]
                    QuestionBody(
                        q = q,
                        index = index,
                        total = questions.size,
                        answered = answered,
                        chosen = chosen,
                        typed = typed,
                        onTypedChange = { typed = it },
                        onChoose = { i, correct -> chosen = i; submit(correct) },
                        onCheckTyped = { submit(normalize(typed) == normalize((q as Typed).answer)) },
                        modifier = Modifier.weight(1f),
                    )
                    // The action always sits in the same place: Check (typed questions), then the feedback bar.
                    if (!answered && q is Typed) {
                        FLButton(
                            "Check",
                            onClick = { submit(normalize(typed) == normalize(q.answer)) },
                            enabled = typed.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(Spacing.screen),
                        )
                    }
                    AnimatedVisibility(
                        visible = answered,
                        enter = slideInVertically(tween(FlashTheme.motionMillis)) { it } + fadeIn(tween(FlashTheme.motionMillis)),
                    ) {
                        FeedbackBar(
                            correct = wasCorrect,
                            timedOut = timedOut,
                            correctAnswer = q.correctText(),
                            last = index == questions.lastIndex || quizTimeUp,
                            onNext = { next() },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuestionBody(
    q: Question,
    index: Int,
    total: Int,
    answered: Boolean,
    chosen: Int,
    typed: String,
    onTypedChange: (String) -> Unit,
    onChoose: (Int, Boolean) -> Unit,
    onCheckTyped: () -> Unit,
    modifier: Modifier,
) {
    Column(
        modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Spacing.screen),
        verticalArrangement = Arrangement.spacedBy(Spacing.md),
    ) {
        FLLinearProgress(
            progress = (index + if (answered) 1 else 0).toFloat() / total,
            description = "Question ${index + 1} of $total",
        )
        Text(
            "Question ${index + 1} of $total",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        GlassCard(modifier = Modifier.fillMaxWidth(), padding = PaddingValues(Spacing.xl)) {
            StatusChip(q.typeLabel())
            Spacer(Modifier.height(Spacing.md))
            Text(q.prompt, style = MaterialTheme.typography.titleLarge)
            if (q is TrueFalse) {
                Spacer(Modifier.height(Spacing.md))
                Text("Answer: ${q.shownAnswer}", style = MaterialTheme.typography.bodyLarge)
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        when (q) {
            is MultipleChoice -> q.options.forEachIndexed { i, option ->
                QuizOption(
                    text = option,
                    badge = ('A' + i).toString(),
                    state = optionState(answered, isAnswer = i == q.answer, isChosen = i == chosen),
                    onClick = { onChoose(i, i == q.answer) },
                )
            }
            is TrueFalse -> Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                listOf(Triple("True", true, Icons.Rounded.Check), Triple("False", false, Icons.Rounded.Close))
                    .forEachIndexed { i, (label, value, icon) ->
                        QuizOption(
                            text = label,
                            leadingIcon = icon,
                            centered = true,
                            minHeight = Sizes.trueFalseButton,
                            state = optionState(answered, isAnswer = value == q.isTrue, isChosen = i == chosen),
                            onClick = { onChoose(i, value == q.isTrue) },
                            modifier = Modifier.weight(1f),
                        )
                    }
            }
            is Typed -> {
                val focus = remember { FocusRequester() }
                LaunchedEffect(q) { focus.requestFocus() }
                FLTextField(
                    value = typed,
                    onValueChange = onTypedChange,
                    label = "Your answer",
                    singleLine = true,
                    enabled = !answered,
                    imeAction = ImeAction.Done,
                    onImeAction = { if (typed.isNotBlank() && !answered) onCheckTyped() },
                    modifier = Modifier.focusRequester(focus),
                )
            }
        }
        Spacer(Modifier.height(Spacing.lg))
    }
}

private fun optionState(answered: Boolean, isAnswer: Boolean, isChosen: Boolean) = when {
    !answered -> QuizOptionState.Default
    isAnswer -> QuizOptionState.Correct       // always show the right answer so the user learns
    isChosen -> QuizOptionState.Wrong
    else -> QuizOptionState.Disabled
}

@Composable
private fun FeedbackBar(correct: Boolean, timedOut: Boolean, correctAnswer: String, last: Boolean, onNext: () -> Unit) {
    val ext = FlashTheme.colors
    val scheme = MaterialTheme.colorScheme
    Surface(
        color = if (correct) ext.successContainer else scheme.errorContainer,
        contentColor = if (correct) ext.onSuccessContainer else scheme.onErrorContainer,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(Spacing.screen), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
            ) {
                Icon(
                    if (correct) Icons.Rounded.CheckCircle else Icons.Rounded.Cancel,
                    contentDescription = null,
                    tint = if (correct) ext.success else scheme.error,
                )
                Spacer(Modifier.width(Spacing.md))
                Column {
                    Text(
                        when {
                            correct -> "Correct! +5 XP"
                            timedOut -> "Time's up"
                            else -> "Not quite"
                        },
                        style = MaterialTheme.typography.titleMedium,
                    )
                    if (!correct) Text("Correct answer: $correctAnswer", style = MaterialTheme.typography.bodyMedium)
                }
            }
            FLButton(
                if (last) "See results" else "Next question",
                onClick = onNext,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

@Composable
private fun QuizResult(
    score: Int,
    total: Int,
    best: Int,
    mistakes: List<Question>,
    onRetry: () -> Unit,
    onExit: () -> Unit,
) {
    val pct = score * 100 / total
    val ext = FlashTheme.colors
    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screen),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.height(Spacing.xl))
            ProgressRing(
                progress = score.toFloat() / total,
                size = 160.dp,
                stroke = Spacing.md,
                color = if (pct >= 70) ext.success else FlashTheme.colors.link,
            ) {
                Text("$score/$total", style = MaterialTheme.typography.titleLarge)
            }
            Spacer(Modifier.height(Spacing.xl))
            Text(
                when {
                    pct == 100 -> "Perfect score!"
                    pct >= 70 -> "Good job!"
                    else -> "Keep practicing"
                },
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatusChip("+${score * 5} XP", container = ext.accentContainer, content = ext.onAccentContainer)
                StatusChip(
                    "Best $best%",
                    container = MaterialTheme.colorScheme.surfaceContainerHigh,
                    content = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (mistakes.isNotEmpty()) {
                Spacer(Modifier.height(Spacing.xl))
                SectionHeader("Review mistakes")
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm), modifier = Modifier.fillMaxWidth()) {
                    mistakes.forEach { q ->
                        GlassCard(modifier = Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium) {
                            Text(q.prompt, style = MaterialTheme.typography.bodyLarge)
                            Spacer(Modifier.height(Spacing.xs))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = ext.success, modifier = Modifier.padding(end = Spacing.xs))
                                Text(
                                    q.correctText(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(Spacing.lg))
        }
        Column(
            Modifier.padding(Spacing.screen),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            FLButton("Try again", onClick = onRetry, modifier = Modifier.fillMaxWidth())
            FLButton("Back to deck", onClick = onExit, style = FLButtonStyle.Outlined, modifier = Modifier.fillMaxWidth())
        }
    }
}
