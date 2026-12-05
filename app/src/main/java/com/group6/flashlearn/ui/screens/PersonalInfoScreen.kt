package com.group6.flashlearn.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.group6.flashlearn.profile.Gender
import com.group6.flashlearn.profile.ProfileRules
import com.group6.flashlearn.profile.ProfileViewModel
import com.group6.flashlearn.profile.UserProfile
import com.group6.flashlearn.ui.components.glassDialog
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.FLTextField
import com.group6.flashlearn.ui.components.FLTopBar
import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.preview.PreviewData
import com.group6.flashlearn.ui.preview.PreviewTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing

// ---------- State ----------

data class PersonalInfoUiState(
    val name: String = "",
    val age: String = "",
    val gender: Gender = Gender.PREFER_NOT_TO_SAY,
    val nameError: String? = null,
    val ageError: String? = null,
    /** Something differs from what is saved. */
    val hasChanges: Boolean = false,
    val showDiscardDialog: Boolean = false,
) {
    val canSave: Boolean get() = hasChanges && name.isNotBlank() && ageError == null
}

sealed interface PersonalInfoEvent {
    data class NameChange(val value: String) : PersonalInfoEvent
    data class AgeChange(val value: String) : PersonalInfoEvent
    data class GenderChange(val value: Gender) : PersonalInfoEvent
    data object Save : PersonalInfoEvent
    data object Back : PersonalInfoEvent
    data object ConfirmDiscard : PersonalInfoEvent
    data object KeepEditing : PersonalInfoEvent
}

// ---------- Route (stateful) ----------

@Composable
fun PersonalInfoRoute(profileVm: ProfileViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val saved by profileVm.profile.collectAsStateWithLifecycle()
    // DataStore answers within milliseconds; start the form only once the saved values are known.
    val initial = saved ?: return

    var name by rememberSaveable { mutableStateOf(initial.name) }
    var age by rememberSaveable { mutableStateOf(initial.age?.toString().orEmpty()) }
    var gender by rememberSaveable { mutableStateOf(initial.gender) }
    var nameTouched by rememberSaveable { mutableStateOf(false) }
    var showDiscard by rememberSaveable { mutableStateOf(false) }

    val state = PersonalInfoUiState(
        name = name,
        age = age,
        gender = gender,
        nameError = ProfileRules.nameError(name, nameTouched),
        ageError = ProfileRules.ageError(age),
        hasChanges = name.trim() != initial.name || age.toIntOrNull() != initial.age || gender != initial.gender,
        showDiscardDialog = showDiscard,
    )

    BackHandler { if (state.hasChanges) showDiscard = true else onBack() }

    PersonalInfoScreen(state) { event ->
        when (event) {
            is PersonalInfoEvent.NameChange -> {
                name = event.value.take(ProfileRules.NAME_MAX)
                nameTouched = true
            }
            is PersonalInfoEvent.AgeChange -> age = event.value.filter { it.isDigit() }.take(2)
            is PersonalInfoEvent.GenderChange -> gender = event.value
            PersonalInfoEvent.Save -> {
                nameTouched = true
                if (state.canSave) {
                    profileVm.save(UserProfile(name.trim(), age.toIntOrNull(), gender))
                    onSaved()
                }
            }
            PersonalInfoEvent.Back -> if (state.hasChanges) showDiscard = true else onBack()
            PersonalInfoEvent.ConfirmDiscard -> {
                showDiscard = false
                onBack()
            }
            PersonalInfoEvent.KeepEditing -> showDiscard = false
        }
    }
}

// ---------- Screen (stateless) ----------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonalInfoScreen(state: PersonalInfoUiState, onEvent: (PersonalInfoEvent) -> Unit) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { FLTopBar("Personal info", NavIcon.Back, { onEvent(PersonalInfoEvent.Back) }) },
        bottomBar = {
            FLButton(
                text = "Save",
                onClick = { onEvent(PersonalInfoEvent.Save) },
                enabled = state.canSave,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(Spacing.screen),
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.screen, vertical = Spacing.sm),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg),
        ) {
            FLTextField(
                value = state.name,
                onValueChange = { onEvent(PersonalInfoEvent.NameChange(it)) },
                label = "Name",
                singleLine = true,
                isError = state.nameError != null,
                supportingText = state.nameError ?: "${state.name.length} / ${ProfileRules.NAME_MAX}",
                imeAction = ImeAction.Next,
            )
            FLTextField(
                value = state.age,
                onValueChange = { onEvent(PersonalInfoEvent.AgeChange(it)) },
                label = "Age (optional)",
                singleLine = true,
                isError = state.ageError != null,
                supportingText = state.ageError,
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            )

            Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                Text(
                    "Gender (optional)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.semantics { heading() },
                )
                // Equal heights even when one label wraps onto two lines.
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
                    Gender.entries.forEachIndexed { i, g ->
                        SegmentedButton(
                            selected = state.gender == g,
                            onClick = { onEvent(PersonalInfoEvent.GenderChange(g)) },
                            shape = SegmentedButtonDefaults.itemShape(i, Gender.entries.size),
                            modifier = Modifier.fillMaxHeight().heightIn(min = Sizes.touchTarget),
                            // No check icon: three labels have to fit on a phone, even at large font sizes.
                            icon = {},
                        ) {
                            Text(g.label, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
                        }
                    }
                }
            }

            Text(
                "This info stays on your device.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }

    if (state.showDiscardDialog) {
        AlertDialog(
            modifier = Modifier.glassDialog(),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { onEvent(PersonalInfoEvent.KeepEditing) },
            title = { Text("Discard changes?") },
            text = { Text("Your changes to your personal info won't be saved.") },
            confirmButton = {
                FLButton("Discard", { onEvent(PersonalInfoEvent.ConfirmDiscard) }, style = FLButtonStyle.Text, primary = false,
                    contentColor = MaterialTheme.colorScheme.error)
            },
            dismissButton = {
                FLButton("Keep editing", { onEvent(PersonalInfoEvent.KeepEditing) }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }
}

// ---------- Previews ----------

@PreviewLightDark
@Composable
private fun PersonalInfoEmptyPreview() {
    PreviewTheme { PersonalInfoScreen(PreviewData.personalInfoEmpty, onEvent = {}) }
}

@PreviewLightDark
@Composable
private fun PersonalInfoFilledPreview() {
    PreviewTheme { PersonalInfoScreen(PreviewData.personalInfoFilled, onEvent = {}) }
}

@Preview(name = "Personal info – errors")
@Composable
private fun PersonalInfoErrorPreview() {
    PreviewTheme { PersonalInfoScreen(PreviewData.personalInfoError, onEvent = {}) }
}

@Preview(name = "Personal info 200% font", fontScale = 2f)
@Composable
private fun PersonalInfoLargeFontPreview() {
    PreviewTheme { PersonalInfoScreen(PreviewData.personalInfoFilled, onEvent = {}) }
}
