package com.group6.flashlearn.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.group6.flashlearn.FlashViewModel
import com.group6.flashlearn.data.Deck
import com.group6.flashlearn.ui.theme.Amber

@Composable
fun HomeScreen(vm: FlashViewModel, onOpenDeck: (Long) -> Unit, onStudyAll: () -> Unit) {
    var query by rememberSaveable { mutableStateOf("") }
    var showNewDeck by remember { mutableStateOf(false) }
    var showImport by remember { mutableStateOf(false) }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text("FlashLearn", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                    Text("Ready for today's review?", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            item { TodayCard(vm, onStudyAll) }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Search decks and cards") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                )
            }

            if (query.isBlank()) {
                item { SectionTitle("Your decks") }
                items(vm.decks, key = { it.id }) { deck -> DeckRow(vm, deck) { onOpenDeck(deck.id) } }
            } else {
                val (decks, cards) = vm.search(query)
                if (decks.isEmpty() && cards.isEmpty()) {
                    item { Text("No matches for \"$query\"", color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                if (decks.isNotEmpty()) item { SectionTitle("Decks") }
                items(decks, key = { "d${it.id}" }) { deck -> DeckRow(vm, deck) { onOpenDeck(deck.id) } }
                if (cards.isNotEmpty()) item { SectionTitle("Cards") }
                items(cards, key = { "c${it.id}" }) { card ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onOpenDeck(card.deckId) },
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    ) {
                        Column(Modifier.padding(16.dp)) {
                            Text(card.front, fontWeight = FontWeight.SemiBold)
                            Text(card.back, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                vm.deck(card.deckId)?.name ?: "",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FloatingActionButton(onClick = { showImport = true }) {
                Icon(Icons.Filled.QrCodeScanner, contentDescription = "Import deck")
            }
            ExtendedFloatingActionButton(
                onClick = { showNewDeck = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New deck") },
            )
        }
    }

    if (showNewDeck) {
        NewDeckDialog(
            onDismiss = { showNewDeck = false },
            onCreate = { name, desc ->
                showNewDeck = false
                onOpenDeck(vm.addDeck(name, desc))
            },
        )
    }

    if (showImport) {
        val context = LocalContext.current
        ImportDeckDialog(
            onDismiss = { showImport = false },
            onImport = { text ->
                val id = vm.importDeck(text)
                if (id != null) {
                    showImport = false
                    onOpenDeck(id)
                } else {
                    Toast.makeText(context, "That isn't a FlashLearn deck", Toast.LENGTH_SHORT).show()
                }
            },
        )
    }
}

@Composable
private fun TodayCard(vm: FlashViewModel, onStudyAll: () -> Unit) {
    val due = vm.dueCards().size
    val done = vm.reviewedToday()
    Surface(color = MaterialTheme.colorScheme.primary, shape = RoundedCornerShape(24.dp)) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Favorite, contentDescription = null, tint = Amber)
                Spacer(Modifier.width(8.dp))
                Text("${vm.streak()}-day streak", color = Color.White, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.weight(1f))
                Text("Level ${vm.level}", color = Color.White.copy(alpha = 0.85f))
            }
            Text(
                if (due > 0) "$due cards due today" else "You're all caught up!",
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Daily goal: ${minOf(done, vm.dailyGoal)} / ${vm.dailyGoal} cards",
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.bodySmall,
            )
            LinearProgressIndicator(
                progress = { (done.toFloat() / vm.dailyGoal).coerceAtMost(1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = Amber,
                trackColor = Color.White.copy(alpha = 0.25f),
            )
            Button(
                onClick = onStudyAll,
                enabled = due > 0,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = MaterialTheme.colorScheme.primary,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
            ) { Text("Start review", fontWeight = FontWeight.SemiBold) }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 6.dp),
    )
}

@Composable
private fun DeckRow(vm: FlashViewModel, deck: Deck, onClick: () -> Unit) {
    val count = vm.cardsOf(deck.id).size
    val due = vm.dueCards(deck.id).size
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(deck.color)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    deck.name.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleLarge,
                )
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(deck.name, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "$count cards · $due due",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { vm.mastery(deck.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = Color(deck.color),
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
            }
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun NewDeckDialog(onDismiss: () -> Unit, onCreate: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("New deck") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(name, { name = it }, label = { Text("Deck name") }, singleLine = true)
                OutlinedTextField(desc, { desc = it }, label = { Text("Description (optional)") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name, desc) }, enabled = name.isNotBlank()) { Text("Create") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun ImportDeckDialog(onDismiss: () -> Unit, onImport: (String) -> Unit) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) }
    var pasted by remember { mutableStateOf("") }
    // Opens the system file picker (ACTION_OPEN_DOCUMENT) for a deck saved with "Save as file".
    val openFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            val text = runCatching {
                context.contentResolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
            }.getOrNull()
            if (text != null) onImport(text)
            else Toast.makeText(context, "Couldn't read that file", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Import deck") },
        text = {
            Column {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Scan QR") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Paste text") })
                    Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("File") })
                }
                Spacer(Modifier.height(12.dp))
                if (tab == 0) {
                    Text(
                        "Scan the QR code of a deck on another device (the QR icon on its deck screen) to import it here.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = {
                        GmsBarcodeScanning.getClient(context).startScan()
                            .addOnSuccessListener { barcode ->
                                val value = barcode.rawValue
                                if (value != null) onImport(value)
                            }
                            .addOnFailureListener {
                                Toast.makeText(context, "Couldn't scan a code", Toast.LENGTH_SHORT).show()
                            }
                    }) { Text("Open scanner") }
                } else if (tab == 2) {
                    Text(
                        "Open a deck file saved with Share → Save as file.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { openFile.launch(arrayOf("text/*")) }) { Text("Choose file") }
                } else {
                    OutlinedTextField(
                        pasted,
                        { pasted = it },
                        label = { Text("Paste exported deck text") },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            if (tab == 1) {
                TextButton(onClick = { onImport(pasted) }, enabled = pasted.isNotBlank()) { Text("Import") }
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
