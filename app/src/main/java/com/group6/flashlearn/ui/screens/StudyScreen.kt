package com.group6.flashlearn.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Card as FlashCard
import com.group6.flashlearn.data.Rating
import com.group6.flashlearn.data.Scheduler
import com.group6.flashlearn.ui.theme.Amber
import com.group6.flashlearn.ui.theme.Danger
import com.group6.flashlearn.ui.theme.Ink
import com.group6.flashlearn.ui.theme.Success

/**
 * Active recall session: see the question, try to remember, flip, then rate.
 * The rating feeds the spaced repetition scheduler.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(vm: FlashViewModel, deckId: Long?, onDone: () -> Unit) {
    val queue = remember { mutableStateListOf<FlashCard>().apply { addAll(vm.dueCards(deckId).shuffled()) } }
    var revealed by remember { mutableStateOf(false) }
    var reviewed by remember { mutableIntStateOf(0) }
    var correct by remember { mutableIntStateOf(0) }
    val xpStart = remember { vm.xp }
    val title = deckId?.let { vm.deck(it)?.name } ?: "Daily review"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = { IconButton(onClick = onDone) { Icon(Icons.Filled.Close, "End session") } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(20.dp),
        ) {
            if (queue.isEmpty()) {
                SessionComplete(reviewed, correct, vm.xp - xpStart, onDone)
                return@Column
            }
            val card = queue.first()

            LinearProgressIndicator(
                progress = { reviewed.toFloat() / (reviewed + queue.size) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
            Text(
                "${queue.size} left · $reviewed reviewed",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 8.dp, bottom = 16.dp),
            )

            FlipCard(
                front = card.front,
                back = card.back,
                revealed = revealed,
                onFlip = { revealed = !revealed },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            )

            Spacer(Modifier.height(20.dp))

            if (!revealed) {
                Button(
                    onClick = { revealed = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                ) { Text("Show answer", fontWeight = FontWeight.SemiBold) }
            } else {
                Text(
                    "How well did you remember it?",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Rating.entries.forEach { rating ->
                        RatingButton(
                            rating = rating,
                            hint = Scheduler.previewLabel(card, rating),
                            modifier = Modifier.weight(1f),
                        ) {
                            val updated = vm.rate(card, rating)
                            reviewed++
                            if (rating != Rating.AGAIN) correct++
                            queue.removeAt(0)
                            if (rating == Rating.AGAIN) queue.add(updated) // see it again this session
                            revealed = false
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FlipCard(front: String, back: String, revealed: Boolean, onFlip: () -> Unit, modifier: Modifier) {
    val rotation by animateFloatAsState(
        targetValue = if (revealed) 180f else 0f,
        animationSpec = tween(400),
        label = "flip",
    )
    Card(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 12f * density
            }
            .clip(RoundedCornerShape(28.dp))
            .clickable(onClick = onFlip),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .padding(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (rotation <= 90f) {
                CardFace("QUESTION", front, "Tap to flip")
            } else {
                Box(Modifier.graphicsLayer { rotationY = 180f }) {
                    CardFace("ANSWER", back, null)
                }
            }
        }
    }
}

@Composable
private fun CardFace(label: String, text: String, hint: String?) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
        Text(
            text,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center,
        )
        if (hint != null) {
            Text(hint, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun RatingButton(rating: Rating, hint: String, modifier: Modifier, onClick: () -> Unit) {
    val (bg, fg) = when (rating) {
        Rating.AGAIN -> Danger to Color.White
        Rating.HARD -> Amber to Ink
        Rating.GOOD -> MaterialTheme.colorScheme.primary to Color.White
        Rating.EASY -> Success to Color.White
    }
    Button(
        onClick = onClick,
        modifier = modifier.height(64.dp),
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(containerColor = bg, contentColor = fg),
        contentPadding = ButtonDefaults.TextButtonContentPadding,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(rating.label, fontWeight = FontWeight.SemiBold)
            Text(hint, style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Composable
private fun SessionComplete(reviewed: Int, correct: Int, xpGained: Int, onDone: () -> Unit) {
    Column(
        Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = Success,
            modifier = Modifier.size(88.dp),
        )
        Spacer(Modifier.height(16.dp))
        Text("Session complete", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        if (reviewed > 0) {
            Text("$reviewed reviews · ${correct * 100 / reviewed}% remembered")
            Text("+$xpGained XP", color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
        } else {
            Text("No cards are due right now.")
        }
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) { Text("Done") }
    }
}
