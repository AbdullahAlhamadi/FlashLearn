package com.group6.flashlearn.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QrCode
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.util.QrCode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.group6.flashlearn.data.Card as FlashCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckScreen(
    vm: FlashViewModel,
    deckId: Long,
    onBack: () -> Unit,
    onStudy: () -> Unit,
    onQuiz: () -> Unit,
) {
    val deck = vm.deck(deckId)
    if (deck == null) {
        LaunchedEffect(Unit) { onBack() }
        return
    }
    val context = LocalContext.current
    val cards = vm.cardsOf(deckId)
    val due = vm.dueCards(deckId).size

    var editing by remember { mutableStateOf<FlashCard?>(null) }
    var adding by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }
    var editingDeck by remember { mutableStateOf(false) }
    var showQr by remember { mutableStateOf(false) }
    var exportMenu by remember { mutableStateOf(false) }

    // Opens the system "save file" screen (ACTION_CREATE_DOCUMENT), then writes the deck text there.
    val saveFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) {
            val saved = runCatching {
                context.contentResolver.openOutputStream(uri)!!.use { it.write(vm.exportText(deckId).toByteArray()) }
            }.isSuccess
            Toast.makeText(context, if (saved) "Deck saved" else "Couldn't save the file", Toast.LENGTH_SHORT).show()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(deck.name) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
                },
                actions = {
                    IconButton(onClick = { editingDeck = true }) { Icon(Icons.Filled.Edit, "Edit deck") }
                    IconButton(onClick = { showQr = true }) { Icon(Icons.Filled.QrCode, "Deck QR code") }
                    Box {
                        IconButton(onClick = { exportMenu = true }) { Icon(Icons.Filled.Share, "Export deck") }
                        DropdownMenu(expanded = exportMenu, onDismissRequest = { exportMenu = false }) {
                            DropdownMenuItem(text = { Text("Share as text") }, onClick = {
                                exportMenu = false
                                val send = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "FlashLearn deck: ${deck.name}")
                                    putExtra(Intent.EXTRA_TEXT, vm.exportText(deckId))
                                }
                                context.startActivity(Intent.createChooser(send, "Share deck"))
                            })
                            DropdownMenuItem(text = { Text("Save as file") }, onClick = {
                                exportMenu = false
                                saveFile.launch(deck.name.replace(Regex("[^\\p{L}\\p{N} _-]"), "").trim().ifEmpty { "deck" } + ".txt")
                            })
                        }
                    }
                    IconButton(onClick = { confirmDelete = true }) { Icon(Icons.Filled.Delete, "Delete deck") }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { adding = true }) { Icon(Icons.Filled.Add, "Add card") }
        },
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (deck.description.isNotBlank()) {
                item { Text(deck.description, color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatChip("Cards", cards.size.toString(), Modifier.weight(1f))
                    StatChip("Due", due.toString(), Modifier.weight(1f))
                    StatChip("Mastered", "${(vm.mastery(deckId) * 100).toInt()}%", Modifier.weight(1f))
                    StatChip("Best quiz", vm.bestScores[deckId]?.let { "$it%" } ?: "–", Modifier.weight(1f))
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onStudy,
                        enabled = due > 0,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) {
                        Icon(Icons.Filled.PlayArrow, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text(if (due > 0) "Study $due" else "All caught up")
                    }
                    OutlinedButton(
                        onClick = onQuiz,
                        enabled = cards.size >= 2,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                    ) { Text("Take a quiz") }
                }
            }
            item { SectionTitle("Cards (${cards.size})") }
            if (cards.isEmpty()) {
                item {
                    Text(
                        "No cards yet. Tap + to add your first card.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            items(cards, key = { it.id }) { card ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(Modifier.padding(start = 16.dp, top = 8.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(card.front, fontWeight = FontWeight.SemiBold)
                            Text(card.back, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                if (card.dueDay <= vm.today) "Due now" else "Next review in ${card.dueDay - vm.today}d",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        IconButton(onClick = { editing = card }) { Icon(Icons.Filled.Edit, "Edit card") }
                        IconButton(onClick = { vm.deleteCard(card.id) }) { Icon(Icons.Filled.Delete, "Delete card") }
                    }
                }
            }
        }
    }

    if (adding || editing != null) {
        CardDialog(
            initial = editing,
            onDismiss = { adding = false; editing = null },
            onSave = { front, back ->
                val e = editing
                if (e != null) vm.updateCard(e, front, back) else vm.addCard(deckId, front, back)
                adding = false
                editing = null
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Delete \"${deck.name}\"?") },
            text = { Text("This removes the deck and all ${cards.size} cards. This can't be undone.") },
            confirmButton = {
                // No onBack() here: once the deck is gone, the null check at the
                // top navigates back. Calling both pops Home off the stack too.
                TextButton(onClick = {
                    confirmDelete = false
                    vm.deleteDeck(deckId)
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancel") } },
        )
    }

    if (editingDeck) {
        DeckInfoDialog(
            initial = deck,
            onDismiss = { editingDeck = false },
            onSave = { name, desc ->
                vm.updateDeck(deckId, name, desc)
                editingDeck = false
            },
        )
    }

    if (showQr) {
        QrDialog(text = vm.exportText(deckId), onDismiss = { showQr = false })
    }
}

@Composable
fun StatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(modifier = modifier, shape = RoundedCornerShape(14.dp), color = MaterialTheme.colorScheme.surface) {
        Column(Modifier.padding(vertical = 12.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun DeckInfoDialog(initial: Deck, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var name by remember { mutableStateOf(initial.name) }
    var desc by remember { mutableStateOf(initial.description) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit deck") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Deck name") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Description (optional)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, desc) }, enabled = name.isNotBlank()) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun QrDialog(text: String, onDismiss: () -> Unit) {
    val result by produceState<Result<Bitmap>?>(initialValue = null, text) {
        value = withContext(Dispatchers.Default) { runCatching { QrCode.generate(text) } }
    }
    val bitmap = result?.getOrNull()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Scan to import") },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                if (result == null) {
                    CircularProgressIndicator()
                } else if (bitmap != null) {
                    Image(
                        bitmap.asImageBitmap(),
                        contentDescription = "Deck QR code",
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Scan this with FlashLearn's Import deck option on another device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    Text(
                        "This deck is too large to fit in a single QR code. Use Share instead.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
    )
}

@Composable
private fun CardDialog(initial: FlashCard?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var front by remember { mutableStateOf(initial?.front ?: "") }
    var back by remember { mutableStateOf(initial?.back ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "New card" else "Edit card") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(front, { front = it }, label = { Text("Front (question)") })
                OutlinedTextField(back, { back = it }, label = { Text("Back (answer)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(front, back) }, enabled = front.isNotBlank() && back.isNotBlank()) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
