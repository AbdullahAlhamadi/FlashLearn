package com.group6.flashlearn.ui.screens

import android.Manifest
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
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Flag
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
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.R
import com.group6.flashlearn.data.ThemeMode
import com.group6.flashlearn.settings.AppPrefs
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.FLCard
import com.group6.flashlearn.ui.components.FLDivider
import com.group6.flashlearn.ui.theme.Spacing
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: FlashViewModel) {
    val context = LocalContext.current
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { /* if denied, the reminder is still scheduled but silently won't show */ }
    var showGoal by remember { mutableStateOf(false) }
    var showTime by remember { mutableStateOf(false) }
    val timeText = remember(vm.reminderHour, vm.reminderMinute) {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, vm.reminderHour)
            set(Calendar.MINUTE, vm.reminderMinute)
        }
        DateFormat.getTimeFormat(context).format(cal.time)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = Spacing.screen, end = Spacing.screen, top = Spacing.lg, bottom = Spacing.xl),
        verticalArrangement = Arrangement.spacedBy(Spacing.sm),
    ) {
        item {
            Text(
                "Settings",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.statusBarsPadding().semantics { heading() },
            )
        }

        item { SettingsHeader("Appearance") }
        item {
            FLCard(Modifier.fillMaxWidth().selectableGroup(), padding = PaddingValues(vertical = Spacing.xs)) {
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
                            selected = vm.themeMode == mode,
                            role = Role.RadioButton,
                            onClick = { vm.themeMode = mode },
                        ),
                    ) {
                        RadioButton(selected = vm.themeMode == mode, onClick = null)
                    }
                }
            }
        }

        item { SettingsHeader("Study") }
        item {
            FLCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = Spacing.xs)) {
                SettingsRow(
                    icon = Icons.Outlined.Flag,
                    title = "Daily goal",
                    subtitle = "${vm.dailyGoal} cards a day",
                    modifier = Modifier.clickable(onClickLabel = "Change daily goal") { showGoal = true },
                )
                FLDivider(Modifier.padding(start = 56.dp))
                SettingsRow(
                    icon = Icons.Outlined.Timer,
                    title = "Timed quizzes",
                    subtitle = "Add a countdown to each question",
                    modifier = Modifier.toggleable(
                        value = vm.timedQuizzes,
                        role = Role.Switch,
                        onValueChange = { vm.timedQuizzes = it },
                    ),
                ) {
                    Switch(checked = vm.timedQuizzes, onCheckedChange = null)
                }
            }
        }

        item { SettingsHeader("Notifications") }
        item {
            FLCard(Modifier.fillMaxWidth(), padding = PaddingValues(vertical = Spacing.xs)) {
                SettingsRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Daily reminder",
                    subtitle = if (vm.reminderOn) "On" else "Off",
                    modifier = Modifier.toggleable(
                        value = vm.reminderOn,
                        role = Role.Switch,
                        onValueChange = { checked ->
                            vm.reminderOn = checked
                            if (checked && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                        },
                    ),
                ) {
                    Switch(checked = vm.reminderOn, onCheckedChange = null)
                }
                FLDivider(Modifier.padding(start = 56.dp))
                SettingsRow(
                    icon = Icons.Outlined.Schedule,
                    title = "Reminder time",
                    subtitle = timeText,
                    modifier = Modifier
                        .clickable(enabled = vm.reminderOn, onClickLabel = "Change reminder time") { showTime = true }
                        .alpha(if (vm.reminderOn) 1f else 0.38f),
                )
            }
        }

        item { SettingsHeader("About") }
        item {
            FLCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painterResource(R.drawable.ic_launcher),
                        contentDescription = null,
                        modifier = Modifier.size(48.dp).clip(MaterialTheme.shapes.medium),
                    )
                    Spacer(Modifier.width(Spacing.md))
                    Column {
                        Text("FlashLearn", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Version 1.0 · CS 526 Group 6",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }

    if (showGoal) {
        var choice by remember { mutableIntStateOf(vm.dailyGoal) }
        AlertDialog(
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
                FLButton("Save", { vm.dailyGoal = choice; showGoal = false }, style = FLButtonStyle.Text, primary = false)
            },
            dismissButton = {
                FLButton("Cancel", { showGoal = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }

    if (showTime) {
        val state = rememberTimePickerState(
            initialHour = vm.reminderHour,
            initialMinute = vm.reminderMinute,
            is24Hour = DateFormat.is24HourFormat(context),
        )
        AlertDialog(
            onDismissRequest = { showTime = false },
            title = { Text("Reminder time") },
            text = {
                TimePicker(
                    state = state,
                    colors = TimePickerDefaults.colors(
                        periodSelectorSelectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        periodSelectorSelectedContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ),
                )
            },
            confirmButton = {
                FLButton("Save", {
                    vm.setReminderTime(state.hour, state.minute)
                    showTime = false
                }, style = FLButtonStyle.Text, primary = false)
            },
            dismissButton = {
                FLButton("Cancel", { showTime = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }
}

@Composable
private fun SettingsHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier
            .padding(start = Spacing.xs, top = Spacing.lg, bottom = Spacing.xs)
            .semantics { heading() },
    )
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
) {
    Row(
        modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .padding(horizontal = Spacing.lg, vertical = Spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(Spacing.lg))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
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
