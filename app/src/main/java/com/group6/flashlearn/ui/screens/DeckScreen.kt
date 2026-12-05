package com.group6.flashlearn.ui.screens

import com.group6.flashlearn.ui.theme.FlashTheme
import android.content.ComponentName
import android.content.Intent
import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.annotation.RequiresApi
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.FolderOpen
import android.graphics.Bitmap
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.ImageVector
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.MainActivity
import com.group6.flashlearn.ui.components.GlassIconButton
import com.group6.flashlearn.ui.components.glassDialog
import com.group6.flashlearn.ui.components.EmptyState
import com.group6.flashlearn.ui.components.FLButton
import com.group6.flashlearn.ui.components.FLButtonStyle
import com.group6.flashlearn.ui.components.GlassCard
import com.group6.flashlearn.ui.components.FLTopBar
import com.group6.flashlearn.ui.components.NavIcon
import com.group6.flashlearn.ui.components.SectionHeader
import com.group6.flashlearn.ui.components.StatTile
import com.group6.flashlearn.ui.components.StatusChip
import com.group6.flashlearn.ui.theme.Sizes
import com.group6.flashlearn.ui.theme.Spacing
import com.group6.flashlearn.util.QrCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import com.group6.flashlearn.data.Card as FlashCard

@Composable
fun DeckScreen(
    vm: FlashViewModel,
    deckId: Long,
    onBack: () -> Unit,
    onStudy: (all: Boolean) -> Unit,
    onQuiz: () -> Unit,
) {
    val deck = vm.deck(deckId)
    if (deck == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }
    val listState = rememberLazyListState()
    val cards = vm.cardsOf(deckId)
    val due = vm.dueCards(deckId).size

    var editing by remember { mutableStateOf<FlashCard?>(null) }
    var adding by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var editingDeck by remember { mutableStateOf(false) }
    var showQr by remember { mutableStateOf(false) }
    var menuOpen by remember { mutableStateOf(false) }
    var saveOptions by remember { mutableStateOf(false) }
    val fileName = deck.name.replace(Regex("[^\\p{L}\\p{N} _-]"), "").trim().ifEmpty { "deck" } + ".txt"
    val selected = remember { mutableStateListOf<Long>() }
    val selecting = selected.isNotEmpty()
    val fabExpanded by remember { derivedStateOf { listState.firstVisibleItemIndex == 0 } }

    BackHandler(enabled = selecting) { selected.clear() }

    fun deleteWithUndo(toDelete: List<FlashCard>) {
        if (toDelete.isEmpty()) return
        toDelete.forEach { vm.deleteCard(it.id) }
        selected.clear()
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            val result = snackbar.showSnackbar(
                message = if (toDelete.size == 1) "Card deleted" else "${toDelete.size} cards deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short,
            )
            if (result == SnackbarResult.ActionPerformed) vm.restoreCards(toDelete)
        }
    }

    // ACTION_CREATE_DOCUMENT: the system "save file" screen, then the deck text is written there.
    val saveFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val saved = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { it.write(vm.exportText(deckId).toByteArray()) }
            }.isSuccess
            scope.launch { snackbar.showSnackbar(if (saved) "Deck saved" else "Couldn't save the file. Try again.") }
        }
    }

    fun saveToDownloads() {
        val text = vm.exportText(deckId)
        scope.launch {
            val savedAs = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                withContext(Dispatchers.IO) { runCatching { saveTextToDownloads(context, fileName, text) }.getOrNull() }
            } else null
            snackbar.showSnackbar(if (savedAs != null) "Saved to Downloads as $savedAs" else "Couldn't save the file. Try again.")
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            if (selecting) {
                FLTopBar(
                    title = "${selected.size} selected",
                    navIcon = NavIcon.Close,
                    onNav = { selected.clear() },
                    navDescription = "Cancel selection",
                ) {
                    GlassIconButton(Icons.Outlined.Delete, "Delete selected cards", { deleteWithUndo(cards.filter { it.id in selected }) })
                }
            } else {
                FLTopBar(title = deck.name, navIcon = NavIcon.Back, onNav = onBack) {
                    Box {
                        GlassIconButton(Icons.Outlined.MoreVert, "Deck options", { menuOpen = true })
                        DropdownMenu(
                            expanded = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            shape = MaterialTheme.shapes.large,
                            containerColor = MaterialTheme.colorScheme.surface,
                        ) {
                            MenuItem("Edit deck", Icons.Outlined.Edit) { menuOpen = false; editingDeck = true }
                            MenuItem("Share as text", Icons.Outlined.Share) {
                                menuOpen = false
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "FlashLearn deck: ${deck.name}")
                                    putExtra(Intent.EXTRA_TEXT, vm.exportText(deckId))
                                }
                                val chooser = Intent.createChooser(send, "Share deck").apply {
                                    // FlashLearn accepts shared decks itself; don't offer it as a target here.
                                    putExtra(
                                        Intent.EXTRA_EXCLUDE_COMPONENTS,
                                        arrayOf(ComponentName(context, MainActivity::class.java)),
                                    )
                                }
                                context.startActivity(chooser)
                            }
                            MenuItem("Save as file", Icons.Outlined.SaveAlt) {
                                menuOpen = false
                                // Android 10+ can save straight to Downloads without a permission, so offer
                                // that first with a clear Cancel. Older versions go to the system save screen.
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) saveOptions = true else saveFile.launch(fileName)
                            }
                            MenuItem("Show QR code", Icons.Outlined.QrCode2) { menuOpen = false; showQr = true }
                            MenuItem("Delete deck", Icons.Outlined.Delete, danger = true) { menuOpen = false; confirmDelete = true }
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (!selecting) {
                ExtendedFloatingActionButton(
                    onClick = { adding = true },
                    expanded = fabExpanded,
                    // The FAB's own text isn't exposed to accessibility services, so label the button itself.
                    modifier = Modifier.clearAndSetSemantics {
                        contentDescription = "Add card"
                        role = Role.Button
                        onClick(label = "Add card") { adding = true; true }
                    },
                    icon = { Icon(Icons.Rounded.Add, contentDescription = null) },
                    text = { Text("Add card", style = MaterialTheme.typography.labelLarge) },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    // Flat like every other glass-era surface: no shadow.
                    elevation = FloatingActionButtonDefaults.elevation(0.dp, 0.dp, 0.dp, 0.dp),
                )
            }
        },
    ) { padding ->
        LazyColumn(
            state = listState,
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(
                start = Spacing.screen, end = Spacing.screen, top = Spacing.xs, bottom = Sizes.listBottomPaddingForFab,
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.md),
        ) {
            if (deck.description.isNotBlank()) {
                item(key = "desc") {
                    Text(deck.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item(key = "stats") {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), modifier = Modifier.padding(top = Spacing.sm)) {
                    StatTile(cards.size.toString(), "Cards", Modifier.weight(1f))
                    StatTile(due.toString(), "Due", Modifier.weight(1f))
                    StatTile("${(vm.mastery(deckId) * 100).toInt()}%", "Mastered", Modifier.weight(1f))
                }
            }
            item(key = "actions") {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md), modifier = Modifier.padding(top = Spacing.sm)) {
                    if (due > 0) {
                        FLButton("Study $due ${if (due == 1) "card" else "cards"}", onClick = { onStudy(false) }, modifier = Modifier.weight(1f))
                    } else {
                        FLButton(
                            "Study anyway",
                            onClick = { onStudy(true) },
                            style = FLButtonStyle.Tonal,
                            enabled = cards.isNotEmpty(),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    val best = vm.bestScores[deckId]
                    FLButton(
                        if (best != null) "Quiz · Best $best%" else "Quiz",
                        onClick = onQuiz,
                        style = FLButtonStyle.Outlined,
                        enabled = cards.size >= 2,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            item(key = "cards-header") { SectionHeader("Cards", Modifier.padding(top = Spacing.lg), count = cards.size) }
            if (cards.isEmpty()) {
                item(key = "empty") {
                    EmptyState(
                        icon = Icons.Outlined.NoteAdd,
                        title = "No cards yet",
                        message = "Add a question and its answer to start studying.",
                        primaryAction = "Add card" to { adding = true },
                    )
                }
            }
            items(cards, key = { it.id }) { card ->
                val isSelected = card.id in selected
                SwipeToDelete(onDelete = { deleteWithUndo(listOf(card)) }, enabled = !selecting, modifier = Modifier.animateItem()) {
                    CardRow(
                        card = card,
                        today = vm.today,
                        selected = isSelected,
                        selecting = selecting,
                        onClick = {
                            if (selecting) {
                                if (isSelected) selected.remove(card.id) else selected.add(card.id)
                            } else editing = card
                        },
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            if (!isSelected) selected.add(card.id)
                        },
                        onDelete = { deleteWithUndo(listOf(card)) },
                    )
                }
            }
        }
    }

    if (adding || editing != null) {
        CardSheet(
            initial = editing,
            onDismiss = { adding = false; editing = null },
            onSave = { front, back ->
                val e = editing
                if (e != null) vm.updateCard(e, front, back) else vm.addCard(deckId, front, back)
            },
        )
    }

    if (editingDeck) {
        DeckSheet(
            initial = deck,
            onDismiss = { editingDeck = false },
            onSave = { name, desc ->
                vm.updateDeck(deckId, name, desc)
                editingDeck = false
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            modifier = Modifier.glassDialog(),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { confirmDelete = false },
            tonalElevation = 0.dp,
            icon = { Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error) },
            title = { Text("Delete deck?", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "This deletes '${deck.name}' and its ${cards.size} ${if (cards.size == 1) "card" else "cards"}. This can't be undone.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            },
            confirmButton = {
                // No onBack() here: once the deck is gone, the null check at the top navigates back.
                FLButton("Delete", onClick = { confirmDelete = false; vm.deleteDeck(deckId) }, style = FLButtonStyle.Danger, primary = false)
            },
            dismissButton = {
                FLButton("Cancel", onClick = { confirmDelete = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }

    if (saveOptions) {
        AlertDialog(
            modifier = Modifier.glassDialog(),
            shape = MaterialTheme.shapes.large,
            containerColor = MaterialTheme.colorScheme.surface,
            onDismissRequest = { saveOptions = false },
            tonalElevation = 0.dp,
            title = { Text("Save as file", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    Text(fileName, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    ImportOption(Icons.Outlined.Download, "Save to Downloads", "Save it straight to your Downloads folder") {
                        saveOptions = false
                        saveToDownloads()
                    }
                    ImportOption(Icons.Outlined.FolderOpen, "Choose location…", "Pick a folder and file name") {
                        saveOptions = false
                        saveFile.launch(fileName)
                    }
                }
            },
            confirmButton = {
                FLButton("Cancel", onClick = { saveOptions = false }, style = FLButtonStyle.Text, primary = false)
            },
        )
    }

    if (showQr) {
        QrDialog(text = vm.exportText(deckId), onDismiss = { showQr = false })
    }
}

@Composable
private fun MenuItem(text: String, icon: ImageVector, danger: Boolean = false, onClick: () -> Unit) {
    val color = if (danger) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    DropdownMenuItem(
        text = { Text(text, style = MaterialTheme.typography.bodyLarge, color = color) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = if (danger) color else MaterialTheme.colorScheme.onSurfaceVariant) },
        onClick = onClick,
    )
}

@Composable
private fun SwipeToDelete(onDelete: () -> Unit, enabled: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    val state = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.EndToStart) {
                onDelete()
                true
            } else false
        },
    )
    SwipeToDismissBox(
        state = state,
        modifier = modifier,
        enableDismissFromStartToEnd = false,
        gesturesEnabled = enabled,
        backgroundContent = {
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.errorContainer)
                    .padding(horizontal = Spacing.xl),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.onErrorContainer)
            }
        },
    ) { content() }
}

@Composable
private fun CardRow(
    card: FlashCard,
    today: Int,
    selected: Boolean,
    selecting: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                this.selected = selected
                customActions = listOf(CustomAccessibilityAction("Delete card") { onDelete(); true })
            },
        shape = MaterialTheme.shapes.medium,
        color = if (selected) scheme.primaryContainer else scheme.surface,
        contentColor = if (selected) scheme.onPrimaryContainer else scheme.onSurface,
        onClick = onClick,
        onLongClick = onLongClick,
        onClickLabel = if (selecting) "Select" else "Edit card",
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(card.front, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    card.back,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (selected) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(Spacing.sm))
                val days = card.dueDay - today
                if (days <= 0) {
                    StatusChip("Due now")
                } else {
                    StatusChip(
                        if (days == 1) "Tomorrow" else "In $days days",
                        container = scheme.surfaceContainerHigh,
                        content = scheme.onSurfaceVariant,
                    )
                }
            }
            if (selected) {
                Spacer(Modifier.width(Spacing.sm))
                Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = FlashTheme.colors.link)
            } else if (selecting) {
                Spacer(Modifier.width(Spacing.sm))
                Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = scheme.outline)
            }
        }
    }
}

@Composable
private fun QrDialog(text: String, onDismiss: () -> Unit) {
    val result by produceState<Result<Bitmap>?>(initialValue = null, text) {
        value = withContext(Dispatchers.Default) { runCatching { QrCode.generate(text) } }
    }
    val bitmap = result?.getOrNull()
    AlertDialog(
        modifier = Modifier.glassDialog(),
        shape = MaterialTheme.shapes.large,
        containerColor = MaterialTheme.colorScheme.surface,
        onDismissRequest = onDismiss,
        title = { Text("Scan to import", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                when {
                    result == null -> CircularProgressIndicator()
                    bitmap != null -> {
                        Image(
                            bitmap.asImageBitmap(),
                            contentDescription = "Deck QR code",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium),
                        )
                        Spacer(Modifier.height(Spacing.md))
                        Text(
                            "On another phone, open FlashLearn, tap + next to Your decks, then Import deck → Scan QR code.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    else -> Text(
                        "This deck is too large for one QR code. Use Share as text or Save as file instead.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = { FLButton("Done", onClick = onDismiss, style = FLButtonStyle.Text, primary = false) },
    )
}

/**
 * Writes [text] to a new file in the public Downloads folder (Android 10+, no permission needed)
 * and returns the name it was saved under. If a file with that name exists the system adds " (1)".
 */
@RequiresApi(Build.VERSION_CODES.Q)
private fun saveTextToDownloads(context: Context, fileName: String, text: String): String {
    val resolver = context.contentResolver
    val values = ContentValues().apply {
        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
        put(MediaStore.Downloads.MIME_TYPE, "text/plain")
        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        put(MediaStore.Downloads.IS_PENDING, 1)
    }
    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values) ?: error("Couldn't create the file")
    try {
        resolver.openOutputStream(uri)!!.use { it.write(text.toByteArray()) }
        resolver.update(uri, ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) }, null, null)
    } catch (e: Exception) {
        resolver.delete(uri, null, null)
        throw e
    }
    resolver.query(uri, arrayOf(MediaStore.Downloads.DISPLAY_NAME), null, null, null)?.use {
        if (it.moveToFirst()) return it.getString(0)
    }
    return fileName
}
