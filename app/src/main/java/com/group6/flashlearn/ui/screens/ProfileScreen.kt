package com.group6.flashlearn.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.profile.ProfileViewModel
import com.group6.flashlearn.profile.UserProfile
import com.group6.flashlearn.ui.components.BadgeCard
import com.group6.flashlearn.ui.components.BadgeIcon
import com.group6.flashlearn.ui.components.BadgeUi
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.FLTopBar
import com.group6.flashlearn.ui.components.LevelCard
import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.components.ProfileAvatar
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatTile
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Spacing
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

// ---------- State ----------

data class ProfileUiState(
    val profile: UserProfile = UserProfile(),
    /** e.g. "Nov 2026"; null if unknown. */
    val studyingSince: String? = null,
    val level: Int = 1,
    val xpIntoLevel: Int = 0,
    val xpPerLevel: Int = FlashViewModel.XP_PER_LEVEL,
    val streak: Int = 0,
    val totalReviews: Int = 0,
    val badges: List<BadgeUi> = emptyList(),
)

sealed interface ProfileEvent {
    data object Back : ProfileEvent
    data object EditPersonalInfo : ProfileEvent
}

// ---------- Route (stateful) ----------

@Composable
fun ProfileRoute(vm: FlashViewModel, profileVm: ProfileViewModel, onBack: () -> Unit, onEdit: () -> Unit) {
    val profile by profileVm.profile.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val since = remember(vm.logs.size) {
        // First day with a review, or the install date if there is none yet.
        val firstDay = vm.logs.filterValues { it.reviewed > 0 }.keys.minOrNull()
        val millis = firstDay?.let { it * 86_400_000L }
            ?: runCatching { context.packageManager.getPackageInfo(context.packageName, 0).firstInstallTime }.getOrNull()
        millis?.let {
            SimpleDateFormat("MMM yyyy", Locale.getDefault()).apply { timeZone = TimeZone.getTimeZone("UTC") }.format(it)
        }
    }
    val state = ProfileUiState(
        profile = profile ?: UserProfile(),
        studyingSince = since,
        level = vm.level,
        xpIntoLevel = vm.xpIntoLevel,
        streak = vm.streak(),
        totalReviews = vm.totalReviewed(),
        badges = vm.achievements().map { BadgeUi(it.title, it.description, it.unlocked, it.progress) },
    )
    ProfileScreen(state) { event ->
        when (event) {
            ProfileEvent.Back -> onBack()
            ProfileEvent.EditPersonalInfo -> onEdit()
        }
    }
}

// ---------- Screen (stateless) ----------

@Composable
fun ProfileScreen(state: ProfileUiState, onEvent: (ProfileEvent) -> Unit) {
    var openBadge by remember { mutableStateOf<BadgeUi?>(null) }
    val unlocked = state.badges.count { it.unlocked }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            FLTopBar("Profile", NavIcon.Back, { onEvent(ProfileEvent.Back) }) {
                IconButton(onClick = { onEvent(ProfileEvent.EditPersonalInfo) }) {
                    Icon(Icons.Outlined.Edit, contentDescription = "Edit personal info")
                }
            }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = Spacing.screen, end = Spacing.screen, top = Spacing.sm, bottom = Spacing.xl),
            verticalArrangement = Arrangement.spacedBy(Spacing.xl),
        ) {
            item { ProfileHeader(state) { onEvent(ProfileEvent.EditPersonalInfo) } }
            item { LevelCard(state.level, state.xpIntoLevel, state.xpPerLevel) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile(
                        "${state.streak}", "Day streak", Modifier.weight(1f),
                        icon = Icons.Rounded.LocalFireDepartment,
                        iconTint = FlashTheme.colors.accent,
                    )
                    StatTile(NumberFormat.getIntegerInstance().format(state.totalReviews), "Total reviews", Modifier.weight(1f))
                    StatTile("$unlocked / ${state.badges.size}", "Badges", Modifier.weight(1f))
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
                    SectionHeader("Badges · $unlocked of ${state.badges.size} unlocked")
                    // At large font sizes two columns break words mid-way, so use one column.
                    val columns = if (LocalDensity.current.fontScale >= 1.5f) 1 else 2
                    state.badges.chunked(columns).forEach { pair ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Min),
                            horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                        ) {
                            pair.forEach { badge ->
                                BadgeCard(badge, onClick = { openBadge = badge }, modifier = Modifier.weight(1f).fillMaxHeight())
                            }
                            if (pair.size < columns) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }

    openBadge?.let { BadgeSheet(it) { openBadge = null } }
}

@Composable
private fun ProfileHeader(state: ProfileUiState, onAddName: () -> Unit) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        ProfileAvatar(state.profile.name, size = 88.dp)
        Spacer(Modifier.height(Spacing.md))
        if (state.profile.hasName) {
            Text(
                state.profile.displayName,
                style = MaterialTheme.typography.titleLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() },
            )
        } else {
            FLButton("Add your name", onAddName, style = FLButtonStyle.Text, primary = false)
        }
        state.studyingSince?.let {
            Text(
                "Studying since $it",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Badge details. The app doesn't record when a badge was unlocked, so no date is shown. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BadgeSheet(badge: BadgeUi, onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = Spacing.xl, end = Spacing.xl, bottom = Spacing.xl),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            BadgeIcon(badge, 80.dp)
            Spacer(Modifier.height(Spacing.lg))
            Text(badge.title, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
            Spacer(Modifier.height(Spacing.xs))
            Text(
                badge.description,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(Spacing.lg))
            Text(
                if (badge.unlocked) "Unlocked" else "Progress: ${badge.progress}",
                style = MaterialTheme.typography.labelLarge,
                color = if (badge.unlocked) {
                    if (FlashTheme.isDark) FlashTheme.colors.success else FlashTheme.colors.onSuccessContainer
                } else MaterialTheme.colorScheme.primary,
            )
        }
    }
}

// ---------- Previews ----------

@PreviewLightDark
@Composable
private fun ProfileWithNamePreview() {
    PreviewTheme { ProfileScreen(PreviewData.profileState(PreviewData.profile), onEvent = {}) }
}

@PreviewLightDark
@Composable
private fun ProfileNoNamePreview() {
    PreviewTheme { ProfileScreen(PreviewData.profileState(PreviewData.emptyProfile), onEvent = {}) }
}

@Preview(name = "Profile 200% font", fontScale = 2f)
@Composable
private fun ProfileLargeFontPreview() {
    PreviewTheme { ProfileScreen(PreviewData.profileState(PreviewData.profile), onEvent = {}) }
}
