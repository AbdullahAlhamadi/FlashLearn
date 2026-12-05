package com.group6.flashlearn.ui.components

import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.HazeStyle
import dev.chrisbanes.haze.HazeTint
import dev.chrisbanes.haze.hazeChild

// ---------- Glass basics ----------

/** Card fill: surface at 85% alpha, a little lighter than the screen background. */
@Composable
fun glassFill(): Color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f)

/**
 * The glass look shared by every widget: [color] fill (glass by default), a very subtle top highlight
 * and a 1dp hairline. No shadow.
 */
@Composable
fun Modifier.glass(shape: Shape, color: Color = glassFill(), highlight: Boolean = true): Modifier {
    val ext = FlashTheme.colors
    return this
        .clip(shape)
        .background(color)
        .then(
            if (highlight) Modifier.background(Brush.verticalGradient(listOf(ext.glassHighlight, Color.Transparent)))
            else Modifier,
        )
        .border(1.dp, ext.hairline, shape)
}

/**
 * Every card, tile and list-row container. 24dp corners, 20dp padding, hairline border, no shadow.
 * [color] replaces the glass fill for the few tinted cards (e.g. an unlocked badge or an error).
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    color: Color? = null,
    contentColor: Color = MaterialTheme.colorScheme.onSurface,
    onClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null,
    onClickLabel: String? = null,
    padding: PaddingValues = PaddingValues(Spacing.card),
    content: @Composable ColumnScope.() -> Unit,
) {
    val clickable = if (onClick != null || onLongClick != null) {
        Modifier.combinedClickable(
            onClickLabel = onClickLabel,
            onClick = { onClick?.invoke() },
            onLongClick = onLongClick,
        )
    } else Modifier
    Box(modifier.glass(shape, color ?: glassFill(), highlight = color == null)) {
        CompositionLocalProvider(LocalContentColor provides contentColor) {
            Column(clickable.padding(padding), content = content)
        }
    }
}

/** Modifier for dialogs: the same hairline as every other widget (use with `shape = MaterialTheme.shapes.large`). */
@Composable
fun Modifier.glassDialog(): Modifier = border(1.dp, FlashTheme.colors.hairline, MaterialTheme.shapes.large)

// ---------- Header buttons ----------

/** 52dp glass circle for top-of-screen actions (profile, settings, filter). */
@Composable
fun GlassIconButton(
    onClick: () -> Unit,
    contentDescription: String,
    modifier: Modifier = Modifier,
    size: Dp = Sizes.glassIconButton,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .size(size)
            .glass(CircleShape)
            .clickable(role = Role.Button, onClickLabel = null, onClick = onClick)
            .clearAndSetSemantics {
                this.contentDescription = contentDescription
                role = Role.Button
                onClick { onClick(); true }
            },
        contentAlignment = Alignment.Center,
    ) {
        CompositionLocalProvider(LocalContentColor provides MaterialTheme.colorScheme.onSurface) { content() }
    }
}

@Composable
fun GlassIconButton(icon: ImageVector, contentDescription: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    GlassIconButton(onClick = onClick, contentDescription = contentDescription, modifier = modifier) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(Sizes.icon))
    }
}

// ---------- Screen title ----------

/** Every screen starts with a large title and a short muted line under it. [actions] sit on the row above. */
@Composable
fun ScreenTitle(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    actions: (@Composable RowScope.() -> Unit)? = null,
    below: (@Composable ColumnScope.() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        if (actions != null) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm, Alignment.End),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
            Spacer(Modifier.size(Spacing.md))
        }
        Text(title, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.semantics { heading() })
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        below?.invoke(this)
    }
}

// ---------- Section header ----------

/**
 * Bold title with a muted [count] on one side and "See all ›" on the other ("Decks 4 ............ See all ›").
 * [trailing] is for a different action (e.g. an add button) when there is no "See all".
 */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    /** Shown instead of [count] when the muted part needs words, e.g. "3 of 8". */
    countLabel: String? = null,
    onSeeAll: (() -> Unit)? = null,
    seeAllLabel: String = "See all",
    trailing: (@Composable RowScope.() -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = Sizes.touchTarget),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            Modifier
                .weight(1f)
                .semantics(mergeDescendants = true) { heading() },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f, fill = false))
            val muted = countLabel ?: count?.toString()
            if (muted != null) {
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    muted,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
        }
        if (onSeeAll != null) {
            Row(
                Modifier
                    .heightIn(min = Sizes.touchTarget)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onSeeAll)
                    .padding(start = Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(seeAllLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(Sizes.iconSmall + 2.dp),
                )
            }
        }
        trailing?.invoke(this)
    }
}

// ---------- Progress ring tile ----------

/** A ring with a number in the middle, a title and a short caption under it ("Daily goal" / "0 of 20 reviewed"). */
@Composable
fun ProgressRingTile(
    value: String,
    title: String,
    caption: String,
    progress: Float,
    modifier: Modifier = Modifier,
    color: Color = FlashTheme.colors.link,
    ringSize: Dp = 72.dp,
) {
    Column(
        modifier.clearAndSetSemantics { contentDescription = "$title, $caption" },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProgressRing(progress = progress, size = ringSize, stroke = 7.dp, color = color) {
            Text(value, style = MaterialTheme.typography.titleMedium, maxLines = 1)
        }
        Spacer(Modifier.size(Spacing.sm))
        Text(title, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center, maxLines = 2)
        Text(
            caption,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

// ---------- Floating bottom bar ----------

data class GlassBarItem(val key: String, val label: String, val icon: ImageVector, val selectedIcon: ImageVector)

/** Space the floating bar takes from the bottom of the screen; tab screens add it under their content. */
val LocalBottomBarClearance = compositionLocalOf { Spacing.bottomBarClearance }

/**
 * Floating, fully rounded glass bar: 16dp from the sides and bottom, at least 68dp tall.
 * Each item is an icon with a small label under it. On API 31+ the content behind is blurred
 * (Haze); older versions get a solid surface.
 */
@Composable
fun GlassBottomBar(
    items: List<GlassBarItem>,
    selectedKey: String?,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier,
    hazeState: HazeState? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val ext = FlashTheme.colors
    val blur = hazeState != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    Row(
        modifier
            .padding(horizontal = Spacing.lg)
            .padding(bottom = Spacing.lg)
            .fillMaxWidth()
            .heightIn(min = Sizes.bottomBar)
            .clip(CircleShape)
            .then(
                if (blur) {
                    Modifier.hazeChild(
                        state = hazeState!!,
                        style = HazeStyle(
                            backgroundColor = scheme.background,
                            tint = HazeTint(scheme.surface.copy(alpha = 0.75f)),
                            blurRadius = 24.dp,
                        ),
                    )
                } else Modifier.background(scheme.surface),
            )
            .border(1.dp, ext.hairline, CircleShape)
            .padding(6.dp)
            .selectableGroup(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        items.forEach { item ->
            val selected = item.key == selectedKey
            val tint = if (selected) scheme.onSurface else scheme.onSurfaceVariant
            Column(
                Modifier
                    .weight(1f)
                    .heightIn(min = Sizes.bottomBar - 12.dp)
                    .clip(CircleShape)
                    .background(if (selected) ext.selectedPill else Color.Transparent)
                    .selectable(selected = selected, role = Role.Tab, onClick = { onSelect(item.key) })
                    .padding(vertical = Spacing.xs),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    if (selected) item.selectedIcon else item.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(Sizes.icon),
                )
                Text(item.label, style = MaterialTheme.typography.labelMedium, color = tint, maxLines = 1, softWrap = false)
            }
        }
    }
}

// ---------- Previews ----------

private val previewBarItems = listOf(
    GlassBarItem("home", "Decks", Icons.Outlined.Style, Icons.Rounded.Style),
    GlassBarItem("progress", "Progress", Icons.Outlined.Insights, Icons.Rounded.Insights),
    GlassBarItem("settings", "Settings", Icons.Outlined.Settings, Icons.Rounded.Settings),
)

@PreviewLightDark
@Composable
private fun GlassCardPreview() {
    PreviewTheme {
        Column(Modifier.padding(Spacing.lg), verticalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            GlassCard(Modifier.fillMaxWidth()) {
                Text("Glass card", style = MaterialTheme.typography.titleMedium)
                Text("Surface at 85%, hairline border, no shadow", style = MaterialTheme.typography.bodyMedium)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                GlassIconButton(Icons.Rounded.Tune, "Filter", {})
                GlassIconButton(Icons.Outlined.Settings, "Settings", {})
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun SectionHeaderPreview() {
    PreviewTheme {
        Column(Modifier.padding(Spacing.lg)) {
            SectionHeader("Decks", count = 4, onSeeAll = {})
            SectionHeader("Appearance")
        }
    }
}

@PreviewLightDark
@Composable
private fun ProgressRingTilePreview() {
    PreviewTheme {
        Row(Modifier.padding(Spacing.lg), horizontalArrangement = Arrangement.spacedBy(Spacing.lg)) {
            ProgressRingTile("12", "Due cards", "12 left today", 0.4f, Modifier.weight(1f))
            ProgressRingTile("0%", "Daily goal", "0 of 20 reviewed", 0f, Modifier.weight(1f))
            ProgressRingTile("10", "Streak", "10 days", 0.7f, Modifier.weight(1f), color = FlashTheme.colors.accent)
        }
    }
}

@PreviewLightDark
@Composable
private fun GlassBottomBarPreview() {
    PreviewTheme { GlassBottomBar(previewBarItems, selectedKey = "home", onSelect = {}) }
}

@Preview(name = "Bottom bar 200%", fontScale = 2f)
@Composable
private fun GlassBottomBarLargeFontPreview() {
    PreviewTheme { GlassBottomBar(previewBarItems, selectedKey = "progress", onSelect = {}) }
}
