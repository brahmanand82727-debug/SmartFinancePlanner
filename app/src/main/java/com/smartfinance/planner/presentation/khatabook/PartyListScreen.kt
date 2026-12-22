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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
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
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.khatabook.model.PartyWithBalance
import com.smartfinance.planner.presentation.common.navigation.khatabookLedgerRoute
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartyListScreen(
    navController: NavController,
    viewModel: KhatabookViewModel = hiltViewModel()
) {
    val parties by viewModel.parties.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingParty by remember { mutableStateOf<PartyWithBalance?>(null) }
    var deleteTarget by remember { mutableStateOf<PartyWithBalance?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Khatabook / Ledger") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add party")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = viewModel::onSearchChange,
                label = { Text("Search parties") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            )

            if (parties.isEmpty()) {
                Text(
                    "No parties yet. Tap + to add one.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(parties, key = { it.party.id }) { party ->
                        PartyRow(
                            party = party,
                            onClick = {
                                viewModel.openLedger(party.party.id)
                                navController.navigate(khatabookLedgerRoute(party.party.id))
                            },
                            onEdit = { editingParty = party },
                            onDelete = { deleteTarget = party }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        PartyDialog(
            title = "Add party",
            initial = null,
            onDismiss = { showAddDialog = false },
            onConfirm = { name, phoneOrNote ->
                scope.launch {
                    viewModel.createParty(name, phoneOrNote)
                    showAddDialog = false
                }
            }
        )
    }

    editingParty?.let { party ->
        PartyDialog(
            title = "Edit party",
            initial = party.party,
            onDismiss = { editingParty = null },
            onConfirm = { name, phoneOrNote ->
                scope.launch {
                    viewModel.updateParty(party.party.copy(name = name, phoneOrNote = phoneOrNote))
                    editingParty = null
                }
            }
        )
    }

    deleteTarget?.let { party ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete party?") },
            text = { Text("Deleting \"${party.party.name}\" also removes its ledger entries.") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { viewModel.deleteParty(party.party.id) }
                    deleteTarget = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PartyRow(
    party: PartyWithBalance,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(party.party.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (party.party.phoneOrNote.isNotBlank()) {
                    Text(party.party.phoneOrNote, style = MaterialTheme.typography.bodySmall)
                }
                val badgeColor = when (party.label) {
                    "Receivable" -> MaterialTheme.colorScheme.primary
                    "Payable" -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(
                    text = "${party.label} ₹${formatAmount(party.netBalance)}",
                    color = badgeColor,
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Row {
                TextButton(onClick = onClick) { Text("Open") }
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun PartyDialog(
    title: String,
    initial: Party?,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name ?: "") }
    var phoneOrNote by remember(initial) { mutableStateOf(initial?.phoneOrNote ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(
                    value = phoneOrNote,
                    onValueChange = { phoneOrNote = it },
                    label = { Text("Phone / Note (optional)") }
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name, phoneOrNote) }) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

/** Indian-lakh grouping for an amount in paise-free whole rupees (Long). */
internal fun formatAmount(amount: Long): String {
    val negative = amount < 0
    val digits = amount.toString().trimStart('-').reversed()
    val sb = StringBuilder()
    digits.forEachIndexed { index, ch ->
        if (index == 3 || (index > 3 && (index - 3) % 2 == 0)) sb.append(',')
        sb.append(ch)
    }
    val grouped = sb.reverse().toString()
    return if (negative) "-$grouped" else grouped
}