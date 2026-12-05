package com.group6.flashlearn.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.QrCodeScanner
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.group6.flashlearn.data.Card
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.ui.components.FLBottomSheet
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.GlassCard
import com.group6.flashlearn.ui.components.FLTextField
import com.group6.flashlearn.ui.theme.FlashTheme
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing
import kotlinx.coroutines.delay

/** New deck (initial == null) or Edit deck. */
@Composable
fun DeckSheet(initial: Deck?, onDismiss: () -> Unit, onSave: (name: String, description: String) -> Unit) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var desc by remember { mutableStateOf(initial?.description ?: "") }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (initial == null) focus.requestFocus() }

    FLBottomSheet(onDismiss = onDismiss, title = if (initial == null) "New deck" else "Edit deck") {
        FLTextField(
            name, { name = it }, label = "Deck name",
            singleLine = true, imeAction = ImeAction.Next,
            modifier = Modifier.focusRequester(focus),
        )
        FLTextField(desc, { desc = it }, label = "Description (optional)", minLines = 2)
        FLButton(
            text = if (initial == null) "Create deck" else "Save changes",
            onClick = { onSave(name, desc) },
            enabled = name.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

/**
 * New card (initial == null) or Edit card. When adding with "Add another" on, the sheet stays open,
 * clears the fields and briefly shows "Card added", so many cards can be added quickly.
 */
@Composable
fun CardSheet(initial: Card?, onDismiss: () -> Unit, onSave: (front: String, back: String) -> Unit) {
    var front by remember { mutableStateOf(initial?.front ?: "") }
    var back by remember { mutableStateOf(initial?.back ?: "") }
    var addAnother by remember { mutableStateOf(true) }
    var addedCount by remember { mutableIntStateOf(0) }
    var showAdded by remember { mutableStateOf(false) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    LaunchedEffect(addedCount) {
        if (addedCount > 0) {
            showAdded = true
            delay(1800)
            showAdded = false
        }
    }
    val valid = front.isNotBlank() && back.isNotBlank()

    FLBottomSheet(onDismiss = onDismiss, title = if (initial == null) "New card" else "Edit card") {
        FLTextField(
            front, { front = it }, label = "Question (front)", minLines = 2,
            modifier = Modifier.focusRequester(focus),
        )
        FLTextField(back, { back = it }, label = "Answer (back)", minLines = 2)
        if (initial == null) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = Sizes.touchTarget)
                    .clip(MaterialTheme.shapes.medium)
                    .toggleable(value = addAnother, role = Role.Checkbox, onValueChange = { addAnother = it }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(checked = addAnother, onCheckedChange = null)
                Spacer(Modifier.width(Spacing.md))
                Text("Add another after this one", style = MaterialTheme.typography.bodyLarge)
            }
        }
        AnimatedVisibility(visible = showAdded, enter = fadeIn(), exit = fadeOut()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FlashTheme.colors.success)
                Spacer(Modifier.width(Spacing.sm))
                Text("Card added", style = MaterialTheme.typography.bodyMedium)
            }
        }
        FLButton(
            text = if (initial == null) "Add card" else "Save changes",
            enabled = valid,
            modifier = Modifier.fillMaxWidth(),
            onClick = {
                onSave(front, back)
                if (initial == null && addAnother) {
                    front = ""
                    back = ""
                    addedCount++
                    focus.requestFocus()
                } else {
                    onDismiss()
                }
            },
        )
    }
}

private enum class ImportMode { Menu, Paste }

/**
 * Import deck: three large options (scan, paste, file). [onImport] returns false when the text isn't a
 * FlashLearn deck, which shows an error with Retry.
 */
@Composable
fun ImportSheet(onDismiss: () -> Unit, onImport: (String) -> Boolean) {
    val context = LocalContext.current
    var mode by remember { mutableStateOf(ImportMode.Menu) }
    var pasted by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }
    var retry by remember { mutableStateOf<(() -> Unit)?>(null) }

    fun tryImport(text: String, again: () -> Unit) {
        if (!onImport(text)) {
            error = "Couldn't import this. Check that it was exported from FlashLearn."
            retry = again
        }
    }

    // ACTION_OPEN_DOCUMENT: pick a deck saved with "Save as file".
    lateinit var pickFile: () -> Unit
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            }.getOrNull()
            if (text == null) {
                error = "Couldn't read this file."
                retry = pickFile
            } else tryImport(text, pickFile)
        }
    }
    pickFile = { error = null; openFile.launch(arrayOf("text/*")) }

    fun scan() {
        error = null
        GmsBarcodeScanning.getClient(context).startScan()
            .addOnSuccessListener { code -> code.rawValue?.let { tryImport(it, ::scan) } }
            .addOnFailureListener {
                error = "Couldn't open the scanner. Try pasting the deck text instead."
                retry = ::scan
            }
    }

    FLBottomSheet(onDismiss = onDismiss, title = "Import deck") {
        error?.let { message ->
            GlassCard(color = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.onErrorContainer) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.ErrorOutline, contentDescription = null)
                    Spacer(Modifier.width(Spacing.md))
                    Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                }
                retry?.let { again ->
                    Spacer(Modifier.size(Spacing.sm))
                    FLButton(
                        "Retry", onClick = { error = null; again() },
                        style = FLButtonStyle.Text, primary = false,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    )
                }
            }
        }
        when (mode) {
            ImportMode.Menu -> Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                ImportOption(Icons.Outlined.QrCodeScanner, "Scan QR code", "Point the camera at a deck's QR code") { scan() }
                ImportOption(Icons.Outlined.ContentPaste, "Paste text", "Paste a deck someone shared as text") {
                    error = null
                    mode = ImportMode.Paste
                }
                ImportOption(Icons.Outlined.FolderOpen, "Open file", "Choose a deck saved with \"Save as file\"") { pickFile() }
            }
            ImportMode.Paste -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { mode = ImportMode.Menu; error = null }) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to import options")
                    }
                    Text("Paste text", style = MaterialTheme.typography.titleMedium)
                }
                FLTextField(pasted, { pasted = it; error = null }, label = "Deck text", minLines = 5)
                FLButton(
                    "Import",
                    onClick = { tryImport(pasted) { } },
                    enabled = pasted.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }
}

@Composable
internal fun ImportOption(icon: ImageVector, title: String, description: String, onClick: () -> Unit) {
    GlassCard(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        onClick = onClick,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(Sizes.avatar)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
