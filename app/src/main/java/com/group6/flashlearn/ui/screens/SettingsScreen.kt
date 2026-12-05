package com.group6.flashlearn.ui.screens

import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.components.FLTopBar
import androidx.compose.material3.Scaffold
import com.group6.flashlearn.ui.theme.FlashTheme
import android.Manifest
import android.app.ActivityManager
import android.os.Build
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.HourglassEmpty
import androidx.compose.material.icons.outlined.AvTimer
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.R
import com.group6.flashlearn.data.ThemeMode
import com.group6.flashlearn.profile.ProfileViewModel
import com.group6.flashlearn.profile.UserProfile
import com.group6.flashlearn.settings.AppPrefs
import com.group6.flashlearn.settings.QuizTimerMode
import com.group6.flashlearn.ui.components.LocalBottomBarClearance
import com.group6.flashlearn.ui.components.ScreenTitle
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.glassDialog
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.GlassCard
import com.group6.flashlearn.ui.components.FLDivider
import com.group6.flashlearn.ui.components.ProfileAvatar
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.Spacing
import java.util.Calendar

// ---------- State ----------

data class SettingsUiState(
    val profile: UserProfile = UserProfile(),
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dailyGoal: Int = 20,
    val timedQuizzes: Boolean = false,
    val quizSeconds: Int = 20,
    val quizTimerMode: QuizTimerMode = QuizTimerMode.PER_QUESTION,
    val reminderOn: Boolean = true,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    /** Already formatted for the device locale, e.g. "8:00 PM". */
    val reminderTimeText: String = "8:00 PM",
    val is24Hour: Boolean = false,
)

sealed interface SettingsEvent {
    data object Back : SettingsEvent
    data object OpenPersonalInfo : SettingsEvent
    data class SetTheme(val mode: ThemeMode) : SettingsEvent
    data class SetDailyGoal(val goal: Int) : SettingsEvent
    data class SetTimedQuizzes(val on: Boolean) : SettingsEvent
    data class SetQuizSeconds(val seconds: Int) : SettingsEvent
    data class SetQuizTimerMode(val mode: QuizTimerMode) : SettingsEvent
    data class SetReminder(val on: Boolean) : SettingsEvent
    data class SetReminderTime(val hour: Int, val minute: Int) : SettingsEvent
    data object ResetApp : SettingsEvent
}

// ---------- Route (stateful) ----------

@Composable
fun SettingsRoute(vm: FlashViewModel, profileVm: ProfileViewModel, onBack: () -> Unit, onOpenPersonalInfo: () -> Unit) {
    val context = LocalContext.current
    val profile by profileVm.profile.collectAsStateWithLifecycle()
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* if denied, the reminder is still scheduled but silently won't show */ }
    val timeText = remember(vm.reminderHour, vm.reminderMinute) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, vm.reminderHour)
            set(Calendar.MINUTE, vm.reminderMinute)
        }
        DateFormat.getTimeFormat(context).format(cal.time)
    }

    val state = SettingsUiState(
        profile = profile ?: UserProfile(),
        themeMode = vm.themeMode,
        dailyGoal = vm.dailyGoal,
        timedQuizzes = vm.timedQuizzes,
        quizSeconds = vm.quizSeconds,
        quizTimerMode = vm.quizTimerMode,
        reminderOn = vm.reminderOn,
        reminderHour = vm.reminderHour,
        reminderMinute = vm.reminderMinute,
        reminderTimeText = timeText,
        is24Hour = DateFormat.is24HourFormat(context),
    )

    SettingsScreen(state) { event ->
        when (event) {
            SettingsEvent.Back -> onBack()
            SettingsEvent.OpenPersonalInfo -> onOpenPersonalInfo()
            is SettingsEvent.SetTheme -> vm.themeMode = event.mode
            is SettingsEvent.SetDailyGoal -> vm.dailyGoal = event.goal
            is SettingsEvent.SetTimedQuizzes -> vm.timedQuizzes = event.on
            is SettingsEvent.SetQuizSeconds -> vm.quizSeconds = event.seconds
            is SettingsEvent.SetQuizTimerMode -> vm.quizTimerMode = event.mode
            is SettingsEvent.SetReminder -> {
                vm.reminderOn = event.on
                if (event.on && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
            is SettingsEvent.SetReminderTime -> vm.setReminderTime(event.hour, event.minute)
            // Same as "Clear storage" in App info: wipes all app data and closes the app. On the next
            // launch the database is empty, so the four sample decks are written again.
            SettingsEvent.ResetApp -> context.getSystemService(ActivityManager::class.java).clearApplicationUserData()
        }
    }
}

// ---------- Screen (stateless) ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(state: SettingsUiState, onEvent: (SettingsEvent) -> Unit) {
    var showGoal by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    var showQuizSeconds by remember { mutableStateOf(false) }
    var showTimerMode by remember { mutableStateOf(false) }
    var confirmReset by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { FLTopBar("Settings", NavIcon.Back, { onEvent(SettingsEvent.Back) }) },
    ) { padding ->
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(padding),
        contentPadding = PaddingValues(
            start = Spacing.screen,
            end = Spacing.screen,
            top = Spacing.sm,
            bottom = Spacing.xl,
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {

        item { SettingsHeader("Personal info") }
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = Spacing.xs)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 64.dp)
                        .clickable(onClickLabel = "Edit personal info") { onEvent(SettingsEvent.OpenPersonalInfo) }
                        .semantics(mergeDescendants = true) {}
                        .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    ProfileAvatar(state.profile.name, size = 44.dp)
                    Spacer(Modifier.width(Spacing.lg))
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (state.profile.hasName) state.profile.displayName else "Add your name",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (state.profile.hasName) MaterialTheme.colorScheme.onSurface else FlashTheme.colors.link,
                        )
                        Text(
                            "Name, age, gender",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Icon(
                        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item { SettingsHeader("Appearance") }
        item {
            GlassCard(Modifier.fillMaxWidth().selectableGroup(), padding = PaddingValues(vertical = Spacing.xs)) {
                ThemeMode.entries.forEachIndexed { i, mode ->
                    if (i > 0) FLDivider(Modifier.padding(start = 56.dp))
                    val icon = when (mode) {
                        ThemeMode.SYSTEM -> Icons.Outlined.PhoneAndroid
                        ThemeMode.LIGHT -> Icons.Outlined.LightMode
                        ThemeMode.DARK -> Icons.Outlined.DarkMode
                    }
                    SettingsRow(
                        icon = icon,
                        title = mode.label,
                        modifier = Modifier.selectable(
                            selected = state.themeMode == mode,
                            role = Role.RadioButton,
                            onClick = { onEvent(SettingsEvent.SetTheme(mode)) },
                        ),
                    ) {
                        RadioButton(selected = state.themeMode == mode, onClick = null)
                    }
                }
            }
        }

        item { SettingsHeader("Study") }
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = Spacing.xs)) {
                SettingsRow(
                    icon = Icons.Outlined.Flag,
                    title = "Daily goal",
                    subtitle = "${state.dailyGoal} cards a day",
                    modifier = Modifier.clickable(onClickLabel = "Change daily goal") { showGoal = true },
                )
                FLDivider(Modifier.padding(start = 56.dp))
                SettingsRow(
                    icon = Icons.Outlined.Timer,
                    title = "Timed quizzes",
                    subtitle = if (state.timedQuizzes) "On" else "Add a countdown to quizzes",
                    modifier = Modifier.toggleable(
                        value = state.timedQuizzes,
                        role = Role.Switch,
                        onValueChange = { onEvent(SettingsEvent.SetTimedQuizzes(it)) },
                    ),
                ) {
                    Switch(checked = state.timedQuizzes, onCheckedChange = null)
                }
                // The timer options only matter while timed quizzes are on.
                if (state.timedQuizzes) {
                    FLDivider(Modifier.padding(start = 56.dp))
                    SettingsRow(
                        icon = Icons.Outlined.AvTimer,
                        title = "Timer",
                        subtitle = state.quizTimerMode.label,
                        modifier = Modifier.clickable(onClickLabel = "Change timer type") { showTimerMode = true },
                    )
                    FLDivider(Modifier.padding(start = 56.dp))
                    SettingsRow(
                        icon = Icons.Outlined.HourglassEmpty,
                        title = "Time per question",
                        subtitle = quizSecondsText(state.quizSeconds, state.quizTimerMode),
                        modifier = Modifier.clickable(onClickLabel = "Change time per question") { showQuizSeconds = true },
                    )
                }
            }
        }

        item { SettingsHeader("Notifications") }
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = Spacing.xs)) {
                SettingsRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Daily reminder",
                    subtitle = if (state.reminderOn) "On" else "Off",
                    modifier = Modifier.toggleable(
                        value = state.reminderOn,
                        role = Role.Switch,
                        onValueChange = { onEvent(SettingsEvent.SetReminder(it)) },
                    ),
                ) {
                    Switch(checked = state.reminderOn, onCheckedChange = null)
                }
                FLDivider(Modifier.padding(start = 56.dp))
                SettingsRow(
                    icon = Icons.Outlined.Schedule,
                    title = "Reminder time",
                    subtitle = state.reminderTimeText,
                    modifier = Modifier
                        .clickable(enabled = state.reminderOn, onClickLabel = "Change reminder time") { showTime = true }
                        .alpha(if (state.reminderOn) 1f else 0.38f),
                )
            }
        }

        item { SettingsHeader("Data") }
        item {
            GlassCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = Spacing.xs)) {
                SettingsRow(
                    icon = Icons.Outlined.RestartAlt,
                    title = "Reset app",
                    subtitle = "Start over with the 4 sample decks",
                    danger = true,
                    modifier = Modifier.clickable(onClickLabel = "Reset app") { confirmReset = true },
                )
            }
        }

        item { SettingsHeader("About") }
        item {
            GlassCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painterResource(R.drawable.ic_app_logo),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(MaterialTheme.shapes.medium),
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("FlashLearn", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Version 1.0",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
    }

    if (showGoal) {
        var choice by remember { mutableIntStateOf(state.dailyGoal) }
        AlertDialog(
            modifier = Modifier.glassDialog(),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { showGoal = false },
            title = { Text("Daily goal") },
            text = {
                Column(Modifier.selectableGroup()) {
                    AppPrefs.DAILY_GOAL_OPTIONS.forEach { n ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(MaterialTheme.shapes.small)
                                .selectable(selected = choice == n, role = Role.RadioButton) { choice = n },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            RadioButton(selected = choice == n, onClick = null)
                            Spacer(Modifier.width(Spacing.md))
                            Text("$n cards a day", style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {
                FLButton("Save", { onEvent(SettingsEvent.SetDailyGoal(choice)); showGoal = false }, style = FLButtonStyle.Text, primary = false)
            },
            dismissButton = {
                FLButton("Cancel", { showGoal = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }

    if (confirmReset) {
        AlertDialog(
            modifier = Modifier.glassDialog(),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { confirmReset = false },
            icon = { Icon(Icons.Outlined.RestartAlt, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Reset app?") },
            text = {
                Text(
                    "This deletes your own decks and cards, your progress and streak, your name and your settings. " +
                        "The 4 sample decks come back. FlashLearn will close; open it again to start over. This can't be undone.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                FLButton("Reset", { confirmReset = false; onEvent(SettingsEvent.ResetApp) }, style = FLButtonStyle.Danger, primary = false)
            },
            dismissButton = {
                FLButton("Cancel", { confirmReset = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }

    if (showTimerMode) {
        var choice by remember { mutableStateOf(state.quizTimerMode) }
        OptionDialog(
            title = "Timer",
            options = QuizTimerMode.entries,
            selected = choice,
            onSelect = { choice = it },
            label = { it.label },
            description = { it.description },
            onSave = { onEvent(SettingsEvent.SetQuizTimerMode(choice)); showTimerMode = false },
            onDismiss = { showTimerMode = false },
        )
    }

    if (showQuizSeconds) {
        var choice by remember { mutableIntStateOf(state.quizSeconds) }
        OptionDialog(
            title = "Time per question",
            options = AppPrefs.QUIZ_SECONDS_OPTIONS,
            selected = choice,
            onSelect = { choice = it },
            label = { "$it seconds" },
            onSave = { onEvent(SettingsEvent.SetQuizSeconds(choice)); showQuizSeconds = false },
            onDismiss = { showQuizSeconds = false },
        )
    }

    if (showTime) {
        val timeState = rememberTimePickerState(
            initialHour = state.reminderHour,
            initialMinute = state.reminderMinute,
            is24Hour = state.is24Hour,
        )
        AlertDialog(
            modifier = Modifier.glassDialog(),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { showTime = false },
            title = { Text("Reminder time") },
            text = {
                TimePicker(
                    state = timeState,
                    colors = TimePickerDefaults.colors(
                        periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            },
            confirmButton = {
                FLButton("Save", {
                    onEvent(SettingsEvent.SetReminderTime(timeState.hour, timeState.minute))
                    showTime = false
                }, style = FLButtonStyle.Text, primary = false)
            },
            dismissButton = {
                FLButton("Cancel", { showTime = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }
}

private fun quizSecondsText(seconds: Int, mode: QuizTimerMode) = when (mode) {
    QuizTimerMode.PER_QUESTION -> "$seconds seconds"
    QuizTimerMode.WHOLE_QUIZ -> "$seconds seconds, added up for the whole quiz"
}

/** Single-choice dialog styled like the Daily goal picker. */
@Composable
private fun <T> OptionDialog(
    title: String,
    options: List<T>,
    selected: T,
    onSelect: (T) -> Unit,
    label: (T) -> String,
    onSave: () -> Unit,
    onDismiss: () -> Unit,
    description: ((T) -> String)? = null,
) {
    AlertDialog(
        modifier = Modifier.glassDialog(),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(Modifier.selectableGroup()) {
                options.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(MaterialTheme.shapes.small)
                            .selectable(selected = option == selected, role = Role.RadioButton) { onSelect(option) }
                            .padding(vertical = Spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = option == selected, onClick = null)
                        Spacer(Modifier.width(Spacing.md))
                        Column {
                            Text(label(option), style = MaterialTheme.typography.bodyLarge)
                            if (description != null) {
                                Text(
                                    description(option),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = { FLButton("Save", onSave, style = FLButtonStyle.Text, primary = false) },
        dismissButton = { FLButton("Cancel", onDismiss, style = FLButtonStyle.Text, primary = false) },
    )
}

/** Section title; 24dp above plus the list's 8dp gap gives 32dp between sections. */
@Composable
private fun SettingsHeader(text: String) {
    SectionHeader(text, Modifier.padding(top = Spacing.xl))
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    danger: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.width(Spacing.lg))
        Column(Modifier.weight(1f)) {
            Text(
                title,
                style = MaterialTheme.typography.bodyLarge,
                color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface,
            )
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(Spacing.sm))
            trailing()
        }
    }
}

// ---------- Previews ----------

@PreviewLightDark
@Composable
private fun SettingsWithNamePreview() {
    PreviewTheme { SettingsScreen(PreviewData.settings(PreviewData.profile), onEvent = {}) }
}

@PreviewLightDark
@Composable
private fun SettingsNoNamePreview() {
    PreviewTheme { SettingsScreen(PreviewData.settings(PreviewData.emptyProfile), onEvent = {}) }
}

@PreviewLightDark
@Composable
private fun SettingsTimedQuizPreview() {
    PreviewTheme {
        SettingsScreen(
            PreviewData.settings(PreviewData.profile).copy(timedQuizzes = true, quizTimerMode = QuizTimerMode.WHOLE_QUIZ),
            onEvent = {},
        )
    }
}

@Preview(name = "Settings 200% font", fontScale = 2f)
@Composable
private fun SettingsLargeFontPreview() {
    PreviewTheme { SettingsScreen(PreviewData.settings(PreviewData.profile), onEvent = {}) }
}
