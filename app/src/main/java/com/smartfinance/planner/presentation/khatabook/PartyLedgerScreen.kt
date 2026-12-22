package com.smartfinance.planner.presentation.khatabook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyLedgerScreen(
    partyId: Long,
    navController: NavController,
    viewModel: KhatabookViewModel = hiltViewModel()
) {
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showEntryDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<LedgerEntry?>(null) }
    var deleteEntry by remember { mutableStateOf<LedgerEntry?>(null) }

    // Running balance: walk entries oldest->newest (entries are newest-first in state).
    val oldestFirst = entries.reversed()
    val withRunning = oldestFirst.mapIndexed { index, e ->
        val running = oldestFirst.take(index + 1).fold(0L) { acc, x ->
            acc + if (x.entryType == EntryType.GAVE) x.amount else -x.amount
        }
        e to running
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ledger") },
                navigationIcon = {
                    IconButton(onClick = {
                        viewModel.closeLedger()
                        navController.popBackStack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Summary: total GAVE (receivable) / GOT (payable) / running balance for this party.
            val gave = entries.filter { it.entryType == EntryType.GAVE }.sumOf { it.amount }
            val got = entries.filter { it.entryType == EntryType.GOT }.sumOf { it.amount }
            val net = gave - got
            SummaryCard(gave = gave, got = got, net = net)

            if (entries.isEmpty()) {
                Text(
                    "No entries yet. Tap + to add a GAVE or GOT entry.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(withRunning, key = { it.first.id }) { (entry, running) ->
                        EntryRow(
                            entry = entry,
                            runningBalance = running,
                            onEdit = { editingEntry = entry },
                            onDelete = { deleteEntry = entry }
                        )
                    }
                }
            }
        }
    }

    // Add entry dialog
    if (showEntryDialog) {
        EntryDialog(
            title = "Add entry",
            initial = null,
            onDismiss = { showEntryDialog = false },
            onConfirm = { amount, type, note ->
                scope.launch {
                    viewModel.addEntry(partyId, amount, type, note)
                    showEntryDialog = false
                }
            }
        )
    }

    // Edit entry dialog
    editingEntry?.let { entry ->
        EntryDialog(
            title = "Edit entry",
            initial = entry,
            onDismiss = { editingEntry = null },
            onConfirm = { amount, type, note ->
                scope.launch {
                    viewModel.updateEntry(entry.copy(amount = amount, entryType = type, note = note))
                    editingEntry = null
                }
            }
        )
    }

    deleteEntry?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleteEntry = null },
            title = { Text("Delete entry?") },
            text = { Text("Delete this ${entry.entryType} entry of ₹${formatAmount(entry.amount)}?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { viewModel.deleteEntry(entry.id) }
                    deleteEntry = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteEntry = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun SummaryCard(gave: Long, got: Long, net: Long) {
    Card(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text("GAVE (we gave): ₹${formatAmount(gave)}")
            Text("GOT (we got): ₹${formatAmount(got)}")
            Text(
                text = "Running net: ₹${formatAmount(net)}",
                fontWeight = FontWeight.Bold,
                color = if (net >= 0) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}

@Composable
private fun EntryRow(
    entry: LedgerEntry,
    runningBalance: Long,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val isGave = entry.entryType == EntryType.GAVE
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isGave) "GAVE" else "GOT",
                    color = if (isGave) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = "Running: ₹${formatAmount(runningBalance)}",
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun EntryDialog(
    title: String,
    initial: LedgerEntry?,
    onDismiss: () -> Unit,
    onConfirm: (Long, EntryType, String) -> Unit
) {
    var amountText by remember(initial) { mutableStateOf(initial?.amount?.toString() ?: "") }
    var type by remember(initial) { mutableStateOf(initial?.entryType ?: EntryType.GAVE) }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }
    val parsed = amountText.toLongOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '-' } },
                    label = { Text("Amount (₹)") }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { type = EntryType.GAVE }) { Text("GAVE") }
                    TextButton(onClick = { type = EntryType.GOT }) { Text("GOT") }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note (optional)") })
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    parsed?.let { onConfirm(it, type, note) }
                },
                enabled = parsed != null && parsed > 0
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}