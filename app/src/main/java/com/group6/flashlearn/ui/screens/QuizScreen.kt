package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Card as FlashCard
import com.group6.flashlearn.ui.theme.Danger
import com.group6.flashlearn.ui.theme.Success
import kotlinx.coroutines.delay
import kotlin.random.Random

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

private const val SECONDS_PER_QUESTION = 20

// ---------- Screen ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(vm: FlashViewModel, deckId: Long, onExit: () -> Unit) {
    val deckName = vm.deck(deckId)?.name ?: "Quiz"
    var round by remember { mutableIntStateOf(0) }
    val questions = remember(round) { buildQuiz(vm.cardsOf(deckId)) }

    var index by remember(round) { mutableIntStateOf(0) }
    var score by remember(round) { mutableIntStateOf(0) }
    var answered by remember(round) { mutableStateOf(false) }
    var wasCorrect by remember(round) { mutableStateOf(false) }
    var chosen by remember(round) { mutableIntStateOf(-1) }      // MCQ option or 0/1 for T/F
    var typed by remember(round) { mutableStateOf("") }
    var timeLeft by remember(round) { mutableIntStateOf(SECONDS_PER_QUESTION) }
    var finished by remember(round) { mutableStateOf(false) }

    fun submit(correct: Boolean) {
        if (answered) return
        answered = true
        wasCorrect = correct
        if (correct) score++
    }

    fun next() {
        if (index == questions.lastIndex) {
            finished = true
            vm.recordQuiz(deckId, score, questions.size)
        } else {
            index++
            answered = false
            chosen = -1
            typed = ""
        }
    }

    // Countdown timer: runs again for every new question.
    LaunchedEffect(round, index, answered, finished) {
        if (answered || finished || questions.isEmpty()) return@LaunchedEffect
        timeLeft = SECONDS_PER_QUESTION
        while (timeLeft > 0) {
            delay(1000)
            timeLeft--
        }
        submit(false)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Quiz · $deckName") },
                navigationIcon = { IconButton(onClick = onExit) { Icon(Icons.Filled.Close, "Exit quiz") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (questions.isEmpty()) {
                Text("Add at least two cards to this deck to take a quiz.")
                return@Column
            }
            if (finished) {
                QuizResult(score, questions.size, vm.bestScores[deckId] ?: 0, onRetry = { round++ }, onExit = onExit)
                return@Column
            }

            val q = questions[index]

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Question ${index + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (timeLeft <= 5 && !answered) Danger else MaterialTheme.colorScheme.primaryContainer,
                    contentColor = if (timeLeft <= 5 && !answered) Color.White else MaterialTheme.colorScheme.onPrimaryContainer,
                ) {
                    Text(
                        "${timeLeft}s",
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }

            Surface(shape = RoundedCornerShape(24.dp), color = MaterialTheme.colorScheme.surface) {
                Column(Modifier.fillMaxWidth().padding(24.dp)) {
                    Text(
                        when (q) {
                            is MultipleChoice -> "MULTIPLE CHOICE"
                            is TrueFalse -> "TRUE OR FALSE"
                            is Typed -> "TYPE THE ANSWER"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(q.prompt, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    if (q is TrueFalse) {
                        Spacer(Modifier.height(12.dp))
                        Text("Answer: ${q.shownAnswer}", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }

            when (q) {
                is MultipleChoice -> q.options.forEachIndexed { i, option ->
                    AnswerOption(
                        text = option,
                        state = optionState(answered, i == q.answer, i == chosen),
                    ) {
                        if (!answered) {
                            chosen = i
                            submit(i == q.answer)
                        }
                    }
                }
                is TrueFalse -> Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("True" to true, "False" to false).forEachIndexed { i, (label, value) ->
                        AnswerOption(
                            text = label,
                            state = optionState(answered, value == q.isTrue, i == chosen),
                            modifier = Modifier.weight(1f),
                        ) {
                            if (!answered) {
                                chosen = i
                                submit(value == q.isTrue)
                            }
                        }
                    }
                }
                is Typed -> {
                    OutlinedTextField(
                        value = typed,
                        onValueChange = { typed = it },
                        label = { Text("Your answer") },
                        enabled = !answered,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    if (!answered) {
                        Button(
                            onClick = { submit(normalize(typed) == normalize(q.answer)) },
                            enabled = typed.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) { Text("Check") }
                    }
                }
            }

            if (answered) {
                val correctText = when (q) {
                    is MultipleChoice -> q.options[q.answer]
                    is TrueFalse -> if (q.isTrue) "True" else "False"
                    is Typed -> q.answer
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (wasCorrect) Success.copy(alpha = 0.12f) else Danger.copy(alpha = 0.10f),
                ) {
                    Text(
                        if (wasCorrect) "Correct! +5 XP"
                        else if (timeLeft == 0) "Time's up. Correct answer: $correctText"
                        else "Not quite. Correct answer: $correctText",
                        color = if (wasCorrect) Success else Danger,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    )
                }
                Button(
                    onClick = { next() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) { Text(if (index == questions.lastIndex) "See results" else "Next question") }
            }
        }
    }
}

private enum class OptionState { IDLE, CORRECT, WRONG, DIMMED }

private fun optionState(answered: Boolean, isAnswer: Boolean, isChosen: Boolean) = when {
    !answered -> OptionState.IDLE
    isAnswer -> OptionState.CORRECT
    isChosen -> OptionState.WRONG
    else -> OptionState.DIMMED
}

@Composable
private fun AnswerOption(text: String, state: OptionState, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val border = when (state) {
        OptionState.CORRECT -> Success
        OptionState.WRONG -> Danger
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bg = when (state) {
        OptionState.CORRECT -> Success.copy(alpha = 0.12f)
        OptionState.WRONG -> Danger.copy(alpha = 0.10f)
        else -> MaterialTheme.colorScheme.surface
    }
    OutlinedButton(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(if (state == OptionState.IDLE || state == OptionState.DIMMED) 1.dp else 2.dp, border),
        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
            containerColor = bg,
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
    ) {
        Text(text, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Start)
    }
}

@Composable
private fun QuizResult(score: Int, total: Int, best: Int, onRetry: () -> Unit, onExit: () -> Unit) {
    val pct = score * 100 / total
    Column(
        Modifier
            .fillMaxWidth()
            .padding(top = 40.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Quiz complete", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("$score / $total", style = MaterialTheme.typography.displayMedium, fontWeight = FontWeight.Bold)
        Text(
            when {
                pct == 100 -> "Perfect score!"
                pct >= 70 -> "Great job!"
                else -> "Keep practising. You'll get there."
            },
            style = MaterialTheme.typography.titleMedium,
        )
        Text("+${score * 5} XP · Best score: $best%", color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(20.dp))
        Button(onClick = onRetry, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Try again") }
        OutlinedButton(onClick = onExit, modifier = Modifier.fillMaxWidth().height(52.dp)) { Text("Back to deck") }
    }
}
