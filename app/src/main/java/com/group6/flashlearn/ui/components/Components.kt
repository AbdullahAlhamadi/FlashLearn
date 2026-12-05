package com.group6.flashlearn.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.ui.theme.DeckTone
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing

// ---------- Buttons ----------

enum class FLButtonStyle { Filled, Outlined, Tonal, Text, Danger }

/**
 * The only button in the app. Fully rounded; 52dp for primary actions, 44dp for secondary ones.
 * [containerColor]/[contentColor] override the style's colors (e.g. the white button on the hero card).
 */
@Composable
fun FLButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    style: FLButtonStyle = FLButtonStyle.Filled,
    primary: Boolean = true,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    containerColor: Color? = null,
    contentColor: Color? = null,
) {
    val height = if (primary) Sizes.buttonPrimary else Sizes.buttonSecondary
    val sized = modifier.heightIn(min = height)
    val padding = PaddingValues(horizontal = Spacing.xl, vertical = Spacing.sm)
    val content: @Composable RowScope.() -> Unit = {
        if (icon != null) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(Sizes.iconSmall))
            Spacer(Modifier.width(Spacing.sm))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
    val scheme = MaterialTheme.colorScheme
    when (style) {
        FLButtonStyle.Filled, FLButtonStyle.Danger -> Button(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = padding,
            colors = ButtonDefaults.buttonColors(
                containerColor = containerColor ?: if (style == FLButtonStyle.Danger) scheme.error else scheme.primary,
                contentColor = contentColor ?: if (style == FLButtonStyle.Danger) scheme.onError else scheme.onPrimary,
            ),
            content = content,
        )
        FLButtonStyle.Tonal -> FilledTonalButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = padding,
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = containerColor ?: scheme.primaryContainer,
                contentColor = contentColor ?: scheme.onPrimaryContainer,
            ),
            content = content,
        )
        FLButtonStyle.Outlined -> OutlinedButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = padding,
            border = BorderStroke(1.dp, if (enabled) scheme.outline else scheme.outlineVariant),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = contentColor ?: scheme.primary),
            content = content,
        )
        FLButtonStyle.Text -> TextButton(
            onClick = onClick,
            modifier = sized,
            enabled = enabled,
            shape = CircleShape,
            contentPadding = padding,
            colors = ButtonDefaults.textButtonColors(contentColor = contentColor ?: scheme.primary),
            content = content,
        )
    }
}

// ---------- Cards ----------

/**
 * Flat card: `surface` on `background`, no shadow. In dark mode it gets a 1dp border so it separates
 * from the background.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FLCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    border: Boolean = true,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    padding: PaddingValues = PaddingValues(Spacing.lg),
    content: @Composable ColumnScope.() -> Unit,
) {
    val borderColor = FlashTheme.colors.cardBorder
    val clickable = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            onClickLabel = onClickLabel,
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick,
        )
    } else Modifier
    Surface(
        modifier = modifier,
        shape = shape,
        color = color,
        contentColor = contentColor,
        border = if (border && borderColor != null && color == MaterialTheme.colorScheme.surface) BorderStroke(1.dp, borderColor) else null,
    ) {
        Column(clickable.padding(padding), content = content)
    }
}

// ---------- Deck pieces ----------

/** Two letters so decks that start with the same letter still look different ("Cell Biology" → CB). */
fun deckInitials(name: String): String {
    val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        words.isEmpty() -> "?"
        words.size == 1 -> words[0].take(2)
        else -> "${words[0].first()}${words[1].first()}"
    }.uppercase()
}

@Composable
fun DeckAvatar(name: String, tone: DeckTone, modifier: Modifier = Modifier, size: Dp = Sizes.avatar) {
    Box(
        modifier
            .size(size)
            .clip(MaterialTheme.shapes.medium)
            .background(tone.container),
        contentAlignment = Alignment.Center,
    ) {
        Text(deckInitials(name), color = tone.color, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun DeckRow(
    name: String,
    subtitle: String,
    due: Int,
    mastery: Float,
    tone: DeckTone,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    FLCard(modifier = modifier.fillMaxWidth(), onClick = onClick, onClickLabel = "Open deck") {
        Row(verticalAlignment = Alignment.CenterVertically) {
            DeckAvatar(name, tone)
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(name, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (due > 0) {
                Spacer(Modifier.width(Spacing.sm))
                StatusChip("$due due")
            }
        }
        Spacer(Modifier.height(Spacing.md))
        FLLinearProgress(
            progress = mastery,
            height = Sizes.progressDeck,
            color = tone.color,
            description = "$name, ${(mastery * 100).toInt()}% mastered",
        )
    }
}

// ---------- Stats & progress ----------

@Composable
fun StatTile(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    color: Color = MaterialTheme.colorScheme.surface,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    icon: ImageVector? = null,
    iconTint: Color = contentColor,
) {
    FLCard(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = color,
        contentColor = contentColor,
        padding = PaddingValues(horizontal = Spacing.sm, vertical = Spacing.md),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .semantics(mergeDescendants = true) {},
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(Sizes.icon))
                Spacer(Modifier.width(Spacing.xs))
            }
            Text(value, style = MaterialTheme.typography.titleLarge, maxLines = 1)
        }
        // One line; shrinks a little at large font sizes instead of breaking a word in half.
        val base = MaterialTheme.typography.labelMedium
        var labelSize by remember(label) { mutableStateOf(base.fontSize) }
        Text(
            label,
            modifier = Modifier.fillMaxWidth(),
            style = base.copy(fontSize = labelSize, lineHeight = labelSize * 1.33f),
            color = if (color == MaterialTheme.colorScheme.surface) MaterialTheme.colorScheme.onSurfaceVariant else contentColor,
            textAlign = TextAlign.Center,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            onTextLayout = { r ->
                if (r.hasVisualOverflow && labelSize.value > base.fontSize.value * 0.7f) labelSize = labelSize * 0.9f
            },
        )
    }
}

/** Rounded progress bar with a visible track. Animates when [progress] changes. */
@Composable
fun FLLinearProgress(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = Sizes.progressThin,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    description: String? = null,
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(FlashTheme.motionMillis, easing = FastOutSlowInEasing),
        label = "progress",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(CircleShape)
            .background(trackColor)
            .then(if (description != null) Modifier.semantics { contentDescription = description } else Modifier),
    ) {
        if (animated > 0f) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(animated)
                    .clip(CircleShape)
                    .background(color),
            )
        }
    }
}

@Composable
fun ProgressRing(
    progress: Float,
    modifier: Modifier = Modifier,
    size: Dp = 72.dp,
    stroke: Dp = 8.dp,
    color: Color = MaterialTheme.colorScheme.primary,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable () -> Unit = {},
) {
    val animated by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(FlashTheme.motionMillis * 2, easing = FastOutSlowInEasing),
        label = "ring",
    )
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val w = stroke.toPx()
            val inset = w / 2
            val arcSize = androidx.compose.ui.geometry.Size(this.size.width - w, this.size.height - w)
            drawArc(trackColor, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(w))
            if (animated > 0f) {
                drawArc(color, -90f, 360f * animated, false, Offset(inset, inset), arcSize, style = Stroke(w, cap = StrokeCap.Round))
            }
        }
        content()
    }
}

// ---------- Chips ----------

@Composable
fun StatusChip(
    text: String,
    modifier: Modifier = Modifier,
    container: Color = MaterialTheme.colorScheme.primaryContainer,
    content: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    icon: ImageVector? = null,
) {
    Surface(modifier = modifier, shape = MaterialTheme.shapes.small, color = container, contentColor = content) {
        Row(
            Modifier.padding(horizontal = Spacing.sm, vertical = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(Spacing.xs))
            }
            Text(text, style = MaterialTheme.typography.labelMedium, maxLines = 1)
        }
    }
}

// ---------- Quiz ----------

enum class QuizOptionState { Default, Correct, Wrong, Disabled }

/**
 * An answer option. Correct/wrong is shown with color, a border, an icon and (for screen readers) text,
 * never color alone.
 */
@Composable
fun QuizOption(
    text: String,
    state: QuizOptionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    badge: String? = null,
    leadingIcon: ImageVector? = null,
    minHeight: Dp = Sizes.quizOption,
    centered: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val ext = FlashTheme.colors
    val (container, border, content) = when (state) {
        QuizOptionState.Correct -> Triple(ext.successContainer, ext.success, ext.onSuccessContainer)
        QuizOptionState.Wrong -> Triple(scheme.errorContainer, scheme.error, scheme.onErrorContainer)
        else -> Triple(scheme.surface, scheme.outlineVariant, scheme.onSurface)
    }
    val stateText = when (state) {
        QuizOptionState.Correct -> ", correct answer"
        QuizOptionState.Wrong -> ", your answer, wrong"
        else -> ""
    }
    Surface(
        onClick = onClick,
        enabled = state == QuizOptionState.Default,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .alpha(if (state == QuizOptionState.Disabled) 0.6f else 1f)
            .semantics(mergeDescendants = true) { contentDescription = text + stateText },
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
        border = BorderStroke(if (state == QuizOptionState.Default || state == QuizOptionState.Disabled) 1.dp else 2.dp, border),
    ) {
        Row(
            Modifier.padding(horizontal = Spacing.lg, vertical = Spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
        ) {
            if (badge != null) {
                Box(
                    Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(if (state == QuizOptionState.Default || state == QuizOptionState.Disabled) scheme.surfaceContainerHigh else border.copy(alpha = 0.18f)),
                    contentAlignment = Alignment.Center,
                ) { Text(badge, style = MaterialTheme.typography.labelMedium) }
                Spacer(Modifier.width(Spacing.md))
            }
            if (leadingIcon != null) {
                Icon(leadingIcon, contentDescription = null, modifier = Modifier.size(Sizes.icon))
                Spacer(Modifier.width(Spacing.sm))
            }
            Text(
                text,
                modifier = if (centered) Modifier else Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = if (state == QuizOptionState.Correct || state == QuizOptionState.Wrong) FontWeight.SemiBold else FontWeight.Normal,
            )
            if (!centered && (state == QuizOptionState.Correct || state == QuizOptionState.Wrong)) {
                Spacer(Modifier.width(Spacing.sm))
                Icon(
                    if (state == QuizOptionState.Correct) Icons.Rounded.Check else Icons.Rounded.Close,
                    contentDescription = null,
                    tint = border,
                )
            }
        }
    }
}

// ---------- Study ----------

@Composable
fun RatingButton(
    label: String,
    hint: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = Sizes.ratingButton),
        shape = MaterialTheme.shapes.medium,
        color = container,
        contentColor = content,
    ) {
        Column(
            Modifier.padding(vertical = Spacing.sm, horizontal = Spacing.xs),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1)
            Text(hint, style = MaterialTheme.typography.labelMedium)
        }
    }
}

// ---------- Layout helpers ----------

@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    primaryAction: Pair<String, () -> Unit>? = null,
    secondaryAction: Pair<String, () -> Unit>? = null,
) {
    Column(
        modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xxl, horizontal = Spacing.lg),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(Spacing.lg))
        Text(title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
        if (primaryAction != null || secondaryAction != null) {
            Spacer(Modifier.height(Spacing.xl))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
                primaryAction?.let { (label, action) -> FLButton(label, action, primary = false) }
                secondaryAction?.let { (label, action) -> FLButton(label, action, style = FLButtonStyle.Outlined, primary = false) }
            }
        }
    }
}

@Composable
fun SectionHeader(
    text: String,
    modifier: Modifier = Modifier,
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.touchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        trailing?.invoke(this)
    }
}

/** Bottom sheet used for create/edit/import. Title on top, then [content]; the primary action goes last. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FLBottomSheet(
    onDismiss: () -> Unit,
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = 0.dp,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.screen)
                .padding(bottom = Spacing.xl)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge)
            content()
        }
    }
}

/** A 1dp line in `outlineVariant`. */
@Composable
fun FLDivider(modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(MaterialTheme.colorScheme.outlineVariant),
    )
}

// ---------- Previews ----------

@androidx.compose.ui.tooling.preview.PreviewLightDark
@Composable
private fun DeckRowPreview() {
    com.group6.flashlearn.ui.preview.PreviewTheme {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
            DeckRow("Android Basics", "6 cards", due = 3, mastery = 0.5f,
                tone = com.group6.flashlearn.ui.theme.FlashTheme.deckTone(0L, 1L), onClick = {})
            DeckRow("Cell Biology", "1 card", due = 0, mastery = 0.2f,
                tone = com.group6.flashlearn.ui.theme.FlashTheme.deckTone(0L, 3L), onClick = {})
        }
    }
}
