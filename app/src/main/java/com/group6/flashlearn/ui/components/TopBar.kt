package com.group6.flashlearn.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.group6.flashlearn.ui.theme.Spacing
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow

enum class NavIcon { Back, Close }

/**
 * Top bar on the background color: a 52dp glass back/close button on the left, a single-line title
 * (may be empty when the screen shows its own large title), optional actions (use [GlassIconButton]).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FLTopBar(
    title: String,
    navIcon: NavIcon,
    onNav: () -> Unit,
    navDescription: String = if (navIcon == NavIcon.Back) "Back" else "Close",
    actions: @Composable RowScope.() -> Unit = {},
) {
    TopAppBar(
        title = { Text(title, style = MaterialTheme.typography.titleLarge, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            GlassIconButton(
                icon = if (navIcon == NavIcon.Back) Icons.AutoMirrored.Rounded.ArrowBack else Icons.Rounded.Close,
                contentDescription = navDescription,
                onClick = onNav,
                modifier = Modifier.padding(start = Spacing.sm, end = Spacing.sm),
            )
        },
        actions = {
            Row(
                Modifier.padding(end = Spacing.sm),
                horizontalArrangement = Arrangement.spacedBy(Spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
                content = actions,
            )
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.background,
            scrolledContainerColor = MaterialTheme.colorScheme.background,
        ),
    )
}
