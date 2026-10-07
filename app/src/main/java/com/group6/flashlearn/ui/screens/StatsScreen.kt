package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel

@Composable
fun StatsScreen(vm: FlashViewModel) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item { Text("Progress", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                StatChip("Day streak", vm.streak().toString(), Modifier.weight(1f))
                StatChip("Today", "${vm.reviewedToday()}/${vm.dailyGoal}", Modifier.weight(1f))
                StatChip("All reviews", vm.totalReviewed().toString(), Modifier.weight(1f))
            }
        }
        item {
            Panel("Accuracy · last 14 days") {
                AccuracyChart(vm.accuracyLast(14), MaterialTheme.colorScheme.primary)
                Row(Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Caption("2 weeks ago", Modifier.weight(1f))
                    Caption("Today")
                }
            }
        }
        item {
            Panel("Study activity · last 12 weeks") {
                Heatmap(vm)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 10.dp)) {
                    Caption("Less")
                    listOf(0, 5, 15, 25, 40).forEach {
                        Spacer(Modifier.width(4.dp))
                        Box(Modifier.size(12.dp).clip(RoundedCornerShape(3.dp)).background(heatColor(it)))
                    }
                    Spacer(Modifier.width(4.dp))
                    Caption("More")
                }
            }
        }
        item {
            Panel("Retention by deck") {
                vm.decks.forEach { deck ->
                    val m = vm.mastery(deck.id)
                    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(deck.name, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                        Text("${(m * 100).toInt()}%", fontWeight = FontWeight.SemiBold)
                    }
                    LinearProgressIndicator(
                        progress = { m },
                        modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
                        color = Color(deck.color),
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
                Caption("Mastered = next review is a week or more away", Modifier.padding(top = 10.dp))
            }
        }
    }
}

@Composable
fun Panel(title: String, content: @Composable () -> Unit) {
    Surface(shape = RoundedCornerShape(20.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
private fun Caption(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

@Composable
private fun AccuracyChart(values: List<Float>, color: Color) {
    val grid = MaterialTheme.colorScheme.surfaceVariant
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(150.dp)
            .padding(vertical = 6.dp),
    ) {
        for (g in 0..2) {
            val y = size.height * g / 2f
            drawLine(grid, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
        }
        val step = size.width / (values.size - 1)
        val points = values.mapIndexedNotNull { i, v ->
            if (v < 0) null else Offset(i * step, size.height * (1f - v))
        }
        if (points.size >= 2) {
            val path = Path().apply {
                moveTo(points[0].x, points[0].y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
            }
            drawPath(path, color, style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
        }
        points.forEach { drawCircle(color, 4.dp.toPx(), it) }
    }
}

@Composable
private fun heatColor(reviewed: Int): Color {
    val p = MaterialTheme.colorScheme.primary
    return when {
        reviewed == 0 -> MaterialTheme.colorScheme.surfaceVariant
        reviewed < 10 -> p.copy(alpha = 0.3f)
        reviewed < 20 -> p.copy(alpha = 0.55f)
        reviewed < 30 -> p.copy(alpha = 0.8f)
        else -> p
    }
}

@Composable
private fun Heatmap(vm: FlashViewModel) {
    val weeks = 12
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        for (w in 0 until weeks) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (d in 0 until 7) {
                    val daysAgo = (weeks - 1 - w) * 7 + (6 - d)
                    val n = vm.logs[vm.today - daysAgo]?.reviewed ?: 0
                    Box(
                        Modifier
                            .size(18.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(heatColor(n)),
                    )
                }
            }
        }
    }
}
