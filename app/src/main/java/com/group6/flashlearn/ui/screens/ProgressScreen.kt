package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PlainTooltip
import androidx.compose.material3.Text
import androidx.compose.material3.TooltipBox
import androidx.compose.material3.TooltipDefaults
import androidx.compose.material3.rememberTooltipState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Achievement
import com.group6.flashlearn.ui.components.DeckAvatar
import com.group6.flashlearn.ui.components.FLCard
import com.group6.flashlearn.ui.components.FLLinearProgress
import com.group6.flashlearn.ui.components.ProgressRing
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatTile
import com.group6.flashlearn.ui.theme.CellShape
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing
import kotlinx.coroutines.launch
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

/** Progress tab: stats, daily goal, accuracy, activity heatmap, retention, level and badges. */
@Composable
fun ProgressScreen(vm: FlashViewModel) {
    val streak = vm.streak()
    val today = vm.reviewedToday()
    val goal = vm.dailyGoal
    val achievements = vm.achievements()

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.screen, end = Spacing.screen, top = Spacing.lg, bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg),
    ) {
        item {
            Text(
                "Progress",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.statusBarsPadding().semantics { heading() },
            )
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatTile(
                    value = "$streak",
                    label = "Day streak",
                    modifier = Modifier.weight(1f),
                    color = FlashTheme.colors.accentContainer,
                    contentColor = FlashTheme.colors.onAccentContainer,
                    icon = Icons.Rounded.LocalFireDepartment,
                    iconTint = if (FlashTheme.isDark) FlashTheme.colors.accent else FlashTheme.colors.onAccentContainer,
                )
                StatTile("$today/$goal", "Today", Modifier.weight(1f))
                StatTile(NumberFormat.getIntegerInstance().format(vm.totalReviewed()), "Total reviews", Modifier.weight(1f))
            }
        }

        item { DailyGoalCard(today, goal) }
        item { AccuracyCard(vm.accuracyLast(14)) }
        item { HeatmapCard(vm) }
        item { RetentionCard(vm) }
        item { LevelCard(vm.level, vm.xpIntoLevel) }

        item {
            SectionHeader("Badges · ${achievements.count { it.unlocked }} of ${achievements.size}")
        }
        items(achievements.chunked(2)) { pair ->
            Row(
                Modifier.fillMaxWidth().height(IntrinsicSize.Min),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
            ) {
                pair.forEach { a ->
                    BadgeTile(a, badgeIcon(a.title), Modifier.weight(1f).fillMaxHeight())
                }
                if (pair.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

// ---------- Daily goal ----------

@Composable
private fun DailyGoalCard(today: Int, goal: Int) {
    val progress = if (goal == 0) 0f else today.toFloat() / goal
    val left = (goal - today).coerceAtLeast(0)
    FLCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ProgressRing(progress = progress) {
                // Fixed size so it always fits inside the ring; the same value is spelled out next to it.
                val fixed = with(LocalDensity.current) { 14.dp.toSp() }
                Text(
                    "${(progress.coerceAtMost(1f) * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = fixed, lineHeight = fixed),
                    modifier = Modifier.clearAndSetSemantics {},
                )
            }
            Spacer(Modifier.width(Spacing.lg))
            Column(Modifier.weight(1f)) {
                Text("Daily goal", style = MaterialTheme.typography.titleMedium)
                Text(
                    "${minOf(today, goal)} of $goal cards",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    if (left == 0) "Goal reached. Nice work!" else "$left more to hit today's goal",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (left == 0) (if (FlashTheme.isDark) FlashTheme.colors.success else FlashTheme.colors.onSuccessContainer)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

// ---------- Accuracy chart ----------

@Composable
private fun AccuracyCard(values: List<Float>) {
    val primary = MaterialTheme.colorScheme.primary
    val grid = MaterialTheme.colorScheme.outlineVariant
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val points = values.mapIndexedNotNull { i, v -> if (v < 0f) null else i to v }
    val last = points.lastOrNull()
    val studied = points.size
    val avg = if (points.isEmpty()) 0 else (points.sumOf { it.second.toDouble() } / points.size * 100).toInt()

    FLCard(Modifier.fillMaxWidth()) {
        Text("Accuracy · last 14 days", style = MaterialTheme.typography.titleMedium)
        Text(
            if (studied == 0) "No reviews yet" else "Average $avg% over $studied study days",
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor,
        )
        Spacer(Modifier.height(Spacing.md))
        Row(
            Modifier
                .fillMaxWidth()
                .height(160.dp)
                .semantics {
                    contentDescription = if (last == null) "Accuracy chart, no data"
                    else "Accuracy chart. Latest ${(last.second * 100).toInt()}%, average $avg%"
                },
        ) {
            Column(Modifier.fillMaxHeight().padding(end = Spacing.xs), verticalArrangement = Arrangement.SpaceBetween) {
                listOf("100%", "50%", "0%").forEach {
                    Text(it, style = MaterialTheme.typography.labelMedium, color = labelColor)
                }
            }
            BoxWithConstraints(Modifier.weight(1f).fillMaxHeight()) {
                Canvas(Modifier.fillMaxSize().padding(vertical = 8.dp)) {
                    val w = size.width
                    val h = size.height
                    listOf(0f, 0.5f, 1f).forEach { f ->
                        drawLine(grid, Offset(0f, h * f), Offset(w, h * f), strokeWidth = 1.dp.toPx())
                    }
                    if (points.isEmpty()) return@Canvas
                    val step = if (values.size > 1) w / (values.size - 1) else w
                    val pts = points.map { (i, v) -> Offset(i * step, h - v * h) }
                    val line = Path().apply {
                        moveTo(pts[0].x, pts[0].y)
                        for (k in 1 until pts.size) {
                            val p0 = pts[k - 1]
                            val p1 = pts[k]
                            val mx = (p0.x + p1.x) / 2
                            cubicTo(mx, p0.y, mx, p1.y, p1.x, p1.y)
                        }
                    }
                    val fill = Path().apply {
                        addPath(line)
                        lineTo(pts.last().x, h)
                        lineTo(pts.first().x, h)
                        close()
                    }
                    drawPath(fill, primary.copy(alpha = 0.12f))
                    drawPath(line, primary, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
                    val end = pts.last()
                    drawCircle(primary, radius = 5.dp.toPx(), center = end)
                }
                if (last != null) {
                    // Label sits just below the end dot (or above it when the dot is low).
                    val v = last.second
                    val dotY = 8.dp + (maxHeight - 16.dp) * (1f - v)
                    val labelY = if (v > 0.25f) dotY + 10.dp else dotY - 30.dp
                    Text(
                        "${(v * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        color = primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(y = labelY)
                            .clip(MaterialTheme.shapes.small)
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = Spacing.xs),
                    )
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 40.dp)) {
            Text("2 weeks ago", style = MaterialTheme.typography.labelMedium, color = labelColor, modifier = Modifier.weight(1f))
            Text("Today", style = MaterialTheme.typography.labelMedium, color = labelColor)
        }
    }
}

// ---------- Heatmap ----------

private const val WEEKS = 12
private const val DAY_MS = 86_400_000L

@Composable
private fun HeatmapCard(vm: FlashViewModel) {
    val labelColor = MaterialTheme.colorScheme.onSurfaceVariant
    val empty = MaterialTheme.colorScheme.surfaceContainerHigh
    val full = MaterialTheme.colorScheme.primary
    val scale = remember(empty, full) { listOf(0f, 0.25f, 0.5f, 0.75f, 1f).map { lerp(empty, full, it) } }

    // Columns are weeks starting Monday; the last column holds today.
    val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = vm.today * DAY_MS }
    val dow = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7 // Monday = 0
    val startDay = vm.today - dow - (WEEKS - 1) * 7
    val monthFmt = remember { SimpleDateFormat("MMM", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") } }
    val dayFmt = remember { SimpleDateFormat("MMM d", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") } }
    var selected by remember { mutableStateOf<Int?>(null) }

    fun level(count: Int) = when {
        count <= 0 -> 0
        count < 10 -> 1
        count < 20 -> 2
        count < 35 -> 3
        else -> 4
    }

    FLCard(Modifier.fillMaxWidth()) {
        Text("Activity · last 12 weeks", style = MaterialTheme.typography.titleMedium)
        val sel = selected
        Text(
            if (sel == null) "Tap a day for details"
            else "${vm.logs[sel]?.reviewed ?: 0} cards · ${dayFmt.format(sel * DAY_MS)}",
            style = MaterialTheme.typography.bodyMedium,
            color = labelColor,
        )
        Spacer(Modifier.height(Spacing.md))

        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val labelWidth = 20.dp
            val gap = 4.dp
            val cell = ((maxWidth - labelWidth - gap * (WEEKS - 1)) / WEEKS).coerceAtMost(28.dp)
            Column {
                // Month labels above the first column of each month.
                Row(Modifier.padding(start = labelWidth)) {
                    var lastMonth = -1
                    for (w in 0 until WEEKS) {
                        val day = startDay + w * 7
                        val c = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply { timeInMillis = day * DAY_MS }
                        val m = c.get(Calendar.MONTH)
                        Box(Modifier.width(cell + if (w < WEEKS - 1) gap else 0.dp)) {
                            if (m != lastMonth && (w == 0 || c.get(Calendar.DAY_OF_MONTH) <= 7)) {
                                Text(
                                    monthFmt.format(day * DAY_MS),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = labelColor,
                                    maxLines = 1,
                                    softWrap = false,
                                )
                            }
                        }
                        lastMonth = m
                    }
                }
                Spacer(Modifier.height(Spacing.xs))
                for (d in 0 until 7) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(labelWidth)) {
                            val label = when (d) { 0 -> "M"; 2 -> "W"; 4 -> "F"; else -> "" }
                            if (label.isNotEmpty()) Text(label, style = MaterialTheme.typography.labelMedium, color = labelColor)
                        }
                        for (w in 0 until WEEKS) {
                            val day = startDay + w * 7 + d
                            val future = day > vm.today
                            val count = vm.logs[day]?.reviewed ?: 0
                            Box(
                                Modifier
                                    .size(cell)
                                    .clip(CellShape)
                                    .background(if (future) Color.Transparent else scale[level(count)])
                                    .then(
                                        if (future) Modifier
                                        else Modifier.clickable(onClickLabel = "Show day") { selected = day }
                                            .semantics { contentDescription = "$count cards on ${dayFmt.format(day * DAY_MS)}" }
                                    )
                                    .then(
                                        if (selected == day) Modifier.border(2.dp, MaterialTheme.colorScheme.onSurface, CellShape) else Modifier
                                    ),
                            )
                            if (w < WEEKS - 1) Spacer(Modifier.width(gap))
                        }
                    }
                    if (d < 6) Spacer(Modifier.height(gap))
                }
            }
        }

        Spacer(Modifier.height(Spacing.md))
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Less", style = MaterialTheme.typography.labelMedium, color = labelColor)
            Spacer(Modifier.width(Spacing.xs))
            scale.forEach {
                Box(Modifier.padding(horizontal = 2.dp).size(12.dp).clip(CellShape).background(it))
            }
            Spacer(Modifier.width(Spacing.xs))
            Text("More", style = MaterialTheme.typography.labelMedium, color = labelColor)
        }
    }
}

// ---------- Retention ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RetentionCard(vm: FlashViewModel) {
    val tooltip = rememberTooltipState(isPersistent = true)
    val scope = rememberCoroutineScope()
    FLCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Retention by deck", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            TooltipBox(
                positionProvider = TooltipDefaults.rememberPlainTooltipPositionProvider(),
                tooltip = { PlainTooltip { Text("Mastered = next review is a week or more away") } },
                state = tooltip,
            ) {
                IconButton(onClick = { scope.launch { tooltip.show() } }) {
                    Icon(Icons.Outlined.Info, contentDescription = "What does mastered mean?", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (vm.decks.isEmpty()) {
            Text("Create a deck to see retention.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        vm.decks.forEach { deck ->
            val tone = FlashTheme.deckTone(deck.color, deck.id)
            val m = vm.mastery(deck.id)
            Row(
                Modifier.fillMaxWidth().padding(vertical = Spacing.sm).semantics(mergeDescendants = true) {},
                verticalAlignment = Alignment.CenterVertically,
            ) {
                DeckAvatar(deck.name, tone, size = 36.dp)
                Spacer(Modifier.width(Spacing.md))
                Column(Modifier.weight(1f)) {
                    Row {
                        Text(deck.name, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f), maxLines = 1)
                        Text("${(m * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(Spacing.xs))
                    FLLinearProgress(m, height = Sizes.progressRetention, color = tone.color)
                }
            }
        }
    }
}

// ---------- Level ----------

@Composable
private fun LevelCard(level: Int, xpInto: Int) {
    val per = FlashViewModel.XP_PER_LEVEL
    FLCard(
        Modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text("$level", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(Modifier.width(Spacing.lg))
            Column(Modifier.weight(1f)) {
                Text("Level $level", style = MaterialTheme.typography.titleMedium)
                Text("$xpInto / $per XP · ${per - xpInto} to level ${level + 1}", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(Spacing.sm))
                FLLinearProgress(
                    xpInto.toFloat() / per,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface,
                    description = "$xpInto of $per XP",
                )
            }
        }
    }
}

// ---------- Badges ----------

private fun badgeIcon(title: String): ImageVector = when (title) {
    "First Steps" -> Icons.Rounded.Flag
    "On Fire" -> Icons.Rounded.LocalFireDepartment
    "Unstoppable" -> Icons.Rounded.Bolt
    "Goal Getter" -> Icons.Rounded.Star
    "Quiz Whiz" -> Icons.Rounded.EmojiEvents
    "Deck Builder" -> Icons.Rounded.Style
    "Centurion" -> Icons.Rounded.AutoStories
    "Scholar" -> Icons.Rounded.School
    else -> Icons.Rounded.WorkspacePremium
}

@Composable
private fun BadgeTile(a: Achievement, icon: ImageVector, modifier: Modifier) {
    val unlocked = a.unlocked
    FLCard(
        modifier = modifier
            .semantics(mergeDescendants = true) {
                contentDescription = if (unlocked) "${a.title}, unlocked. ${a.description}"
                else "${a.title}, locked. ${a.description}. ${a.progress}"
            },
        shape = MaterialTheme.shapes.medium,
        color = if (unlocked) FlashTheme.colors.accentContainer else MaterialTheme.colorScheme.surface,
        contentColor = if (unlocked) FlashTheme.colors.onAccentContainer else MaterialTheme.colorScheme.onSurface,
        padding = PaddingValues(Spacing.md),
    ) {
        Box(
            Modifier
                .size(40.dp)
                .alpha(if (unlocked) 1f else 0.6f)
                .clip(CircleShape)
                .background(if (unlocked) FlashTheme.colors.accent else MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (unlocked) icon else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (unlocked) FlashTheme.colors.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            a.title,
            style = MaterialTheme.typography.labelLarge,
            color = if (unlocked) FlashTheme.colors.onAccentContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            if (unlocked) a.description else a.progress.ifEmpty { a.description },
            style = MaterialTheme.typography.labelMedium,
            color = if (unlocked) FlashTheme.colors.onAccentContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Start,
        )
    }
}
