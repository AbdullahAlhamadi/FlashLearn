package com.group6.flashlearn.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.group6.flashlearn.profile.profileInitials
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing

/** A badge as the Profile screen shows it. [progress] is e.g. "12 / 30 days". */
data class BadgeUi(
    val title: String,
    val description: String,
    val unlocked: Boolean,
    val progress: String,
)

// ---------- Avatar ----------

/**
 * Round avatar with the user's initials ("Abdullah Alhamadi" → "AA"), or a person icon when no
 * name is saved. With [level] a small level badge sits on the bottom-right edge.
 * Purely visual: the caller supplies the accessibility label.
 */
@Composable
fun ProfileAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 40.dp, level: Int? = null) {
    val density = LocalDensity.current
    Box(modifier.size(size)) {
        Box(
            Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            val initials = profileInitials(name)
            if (initials.isEmpty()) {
                Icon(
                    Icons.Rounded.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(size * 0.6f),
                )
            } else {
                // Sized from the circle (not the font scale) so the letters always fit inside it.
                val fontSize = with(density) { (size * 0.4f).toSp() }
                Text(
                    initials,
                    style = MaterialTheme.typography.titleMedium.copy(fontSize = fontSize, lineHeight = fontSize),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1,
                )
            }
        }
        if (level != null) {
            val badge = maxOf(18.dp, size * 0.3f)
            val fontSize = with(density) { (badge * 0.55f).toSp() }
            Box(
                Modifier
                    .size(badge)
                    .align(Alignment.BottomEnd)
                    .offset(x = 2.dp, y = 2.dp)
                    .clip(CircleShape)
                    .background(FlashTheme.colors.accent)
                    .border(1.5.dp, MaterialTheme.colorScheme.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "$level",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = fontSize, lineHeight = fontSize),
                    color = FlashTheme.colors.onAccent,
                    maxLines = 1,
                )
            }
        }
    }
}

/** The 40dp avatar in a 48dp touch target, as used in Home's top-right corner. */
@Composable
fun ProfileAvatarButton(name: String, level: Int, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(Sizes.touchTarget)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .clearAndSetSemantics {
                contentDescription = "Profile, level $level"
                role = Role.Button
                onClick(label = "Open profile") { onClick(); true }
            },
        contentAlignment = Alignment.Center,
    ) {
        ProfileAvatar(name, size = 40.dp, level = level)
    }
}

// ---------- Greeting ----------

/**
 * Home header: greeting on the left; streak chip and avatar on the right.
 * When [subtitle] is null the second line is an "Add your name" link instead.
 */
@Composable
fun GreetingHeader(
    title: String,
    subtitle: String?,
    name: String,
    level: Int,
    streak: Int,
    onAvatarClick: () -> Unit,
    onAddNameClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val largeText = LocalDensity.current.fontScale >= 1.5f
    val text: @Composable (Modifier) -> Unit = { m ->
        Column(m) {
            // One line: shrinks from headlineMedium down to titleLarge size first, then ellipsizes.
            // With large text it may wrap to two lines so the name is never cut off.
            val big = MaterialTheme.typography.headlineMedium
            val minSize = MaterialTheme.typography.titleLarge.fontSize
            var fontSize by remember(title) { mutableStateOf(big.fontSize) }
            Text(
                title,
                style = big.copy(fontSize = fontSize, lineHeight = fontSize * 1.29f),
                maxLines = if (largeText) 2 else 1,
                softWrap = largeText,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = { r ->
                    if (r.hasVisualOverflow && fontSize.value > minSize.value) fontSize = (fontSize.value - 1f).sp
                },
                modifier = Modifier.semantics { heading() },
            )
            if (subtitle != null) {
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                TextButton(
                    onClick = onAddNameClick,
                    contentPadding = PaddingValues(horizontal = 0.dp),
                    modifier = Modifier.heightIn(min = Sizes.touchTarget),
                ) {
                    Text("Add your name", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
    val actions: @Composable () -> Unit = {
        if (streak > 0) {
            StatusChip(
                text = "$streak",
                icon = Icons.Rounded.LocalFireDepartment,
                container = FlashTheme.colors.accentContainer,
                content = FlashTheme.colors.onAccentContainer,
                modifier = Modifier.clearAndSetSemantics { contentDescription = "$streak-day streak" },
            )
            Spacer(Modifier.width(Spacing.xs))
        }
        ProfileAvatarButton(name = name, level = level, onClick = onAvatarClick)
    }
    if (largeText) {
        // Large text: put the chip and avatar on their own row so the greeting gets the full width.
        Column(modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                actions()
            }
            text(Modifier.fillMaxWidth())
        }
    } else {
        Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            text(Modifier.weight(1f))
            Spacer(Modifier.width(Spacing.sm))
            actions()
        }
    }
}

// ---------- Level ----------

@Composable
fun LevelCard(level: Int, xpIntoLevel: Int, xpPerLevel: Int, modifier: Modifier = Modifier) {
    val left = xpPerLevel - xpIntoLevel
    FLCard(
        modifier = modifier
            .fillMaxWidth()
            .clearAndSetSemantics {
                contentDescription = "Level $level, $xpIntoLevel of $xpPerLevel XP. $left XP to level ${level + 1}"
            },
        color = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text("$level", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onPrimary)
            }
            Spacer(Modifier.width(Spacing.lg))
            Column(Modifier.weight(1f)) {
                Text("Level $level", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Spacing.sm))
                FLLinearProgress(
                    progress = xpIntoLevel.toFloat() / xpPerLevel,
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surface,
                )
                Spacer(Modifier.height(Spacing.sm))
                Text("$xpIntoLevel / $xpPerLevel XP", style = MaterialTheme.typography.labelMedium)
                Text("$left XP to Level ${level + 1}", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

// ---------- Badges ----------

fun badgeIcon(title: String): ImageVector = when (title) {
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

/** "Unstoppable, locked, 12 of 30 days" / "First Steps, unlocked". */
fun badgeSpokenLabel(badge: BadgeUi): String =
    if (badge.unlocked) "${badge.title}, unlocked"
    else "${badge.title}, locked, ${badge.progress.replace(" / ", " of ")}"

/** Round icon used on badge cards and in the badge detail sheet. */
@Composable
fun BadgeIcon(badge: BadgeUi, size: Dp, modifier: Modifier = Modifier) {
    Box(
        modifier
            .size(size)
            .alpha(if (badge.unlocked) 1f else 0.6f)
            .clip(CircleShape)
            .background(if (badge.unlocked) FlashTheme.colors.accent else MaterialTheme.colorScheme.surfaceContainerHigh),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            if (badge.unlocked) badgeIcon(badge.title) else Icons.Rounded.Lock,
            contentDescription = null,
            tint = if (badge.unlocked) FlashTheme.colors.onAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(size * 0.55f),
        )
    }
}

/**
 * Unlocked: accent container, accent icon circle, title + description.
 * Locked: surface, dimmed lock icon, title + progress. Text stays at full contrast (4.5:1).
 */
@Composable
fun BadgeCard(badge: BadgeUi, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val unlocked = badge.unlocked
    val textColor = if (unlocked) FlashTheme.colors.onAccentContainer else MaterialTheme.colorScheme.onSurfaceVariant
    FLCard(
        modifier = modifier.clearAndSetSemantics {
            contentDescription = badgeSpokenLabel(badge)
            role = Role.Button
            onClick(label = "Show details") { onClick(); true }
        },
        shape = MaterialTheme.shapes.medium,
        color = if (unlocked) FlashTheme.colors.accentContainer else MaterialTheme.colorScheme.surface,
        contentColor = textColor,
        onClick = onClick,
        padding = PaddingValues(Spacing.md),
    ) {
        BadgeIcon(badge, 40.dp)
        Spacer(Modifier.height(Spacing.sm))
        Text(badge.title, style = MaterialTheme.typography.titleMedium, color = textColor)
        Text(
            if (unlocked) badge.description else badge.progress,
            style = MaterialTheme.typography.bodyMedium,
            color = textColor,
        )
    }
}

// ---------- Previews ----------

@PreviewLightDark
@Composable
private fun ProfileAvatarPreview() {
    PreviewTheme {
        Row(Modifier.padding(Spacing.lg), verticalAlignment = Alignment.CenterVertically) {
            ProfileAvatar("Abdullah Alhamadi", size = 40.dp)
            Spacer(Modifier.width(Spacing.lg))
            ProfileAvatar("", size = 40.dp)
            Spacer(Modifier.width(Spacing.lg))
            ProfileAvatar("Abdullah Alhamadi", size = 40.dp, level = 3)
            Spacer(Modifier.width(Spacing.lg))
            ProfileAvatar("Abdullah Alhamadi", size = 88.dp)
            Spacer(Modifier.width(Spacing.lg))
            ProfileAvatar("", size = 88.dp, level = 3)
        }
    }
}

@PreviewLightDark
@Composable
private fun LevelCardPreview() {
    PreviewTheme { LevelCard(level = 3, xpIntoLevel = 100, xpPerLevel = 250, modifier = Modifier.padding(Spacing.lg)) }
}

@PreviewLightDark
@Composable
private fun BadgeCardPreview() {
    PreviewTheme {
        Row(Modifier.padding(Spacing.lg)) {
            BadgeCard(PreviewData.badges.first { it.unlocked }, onClick = {}, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(Spacing.md))
            BadgeCard(PreviewData.badges.first { !it.unlocked }, onClick = {}, modifier = Modifier.weight(1f))
        }
    }
}

@PreviewLightDark
@Composable
private fun GreetingHeaderPreview() {
    PreviewTheme {
        Column(Modifier.padding(Spacing.lg)) {
            GreetingHeader("Good morning, Abdullah", "12 cards are waiting for you", "Abdullah Alhamadi", 3, 11, {}, {})
            Spacer(Modifier.height(Spacing.lg))
            GreetingHeader("Welcome to FlashLearn", null, "", 1, 0, {}, {})
        }
    }
}

@Preview(name = "Greeting 200%", fontScale = 2f, widthDp = 360)
@Composable
private fun GreetingHeaderLargeFontPreview() {
    PreviewTheme {
        GreetingHeader("Good afternoon, Abdullah", "You're 5 cards away from today's goal", "Abdullah Alhamadi", 3, 11, {}, {},
            Modifier.padding(Spacing.lg))
    }
}
