package com.smartfinance.planner.presentation.expense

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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.expense.model.ExpensePeriod
import kotlinx.coroutines.launch
import java.math.BigDecimal

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(
    navController: NavController,
    viewModel: ExpenseViewModel = hiltViewModel()
) {
    val summary by viewModel.summary.collectAsStateWithLifecycle()
    val entries by viewModel.entries.collectAsStateWithLifecycle()
    val categoryTotals by viewModel.categoryTotals.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()

    var showAddDialog by remember { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<ExpenseEntry?>(null) }
    var deleteTarget by remember { mutableStateOf<ExpenseEntry?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expenses") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add expense")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Weekly / Monthly / Yearly summary cards.
            PeriodSummaryCards(summary = summary, current = viewModel.currentPeriod, onSelect = viewModel::setPeriod)

            // Category filter chips (within the current period).
            FilterChips(
                categories = categoryTotals,
                selected = viewModel.selectedCategory,
                onSelect = viewModel::setCategory
            )

            if (entries.isEmpty()) {
                Text(
                    "No expenses for this period/category.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(entries, key = { it.id }) { entry ->
                        ExpenseRow(
                            entry = entry,
                            onEdit = { editingEntry = entry },
                            onDelete = { deleteTarget = entry }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        ExpenseDialog(
            title = "Add expense",
            initial = null,
            categories = categories,
            onDismiss = { showAddDialog = false },
            onConfirm = { amount, category, note ->
                scope.launch {
                    viewModel.addEntry(amount, category, note)
                    showAddDialog = false
                }
            }
        )
    }

    editingEntry?.let { entry ->
        ExpenseDialog(
            title = "Edit expense",
            initial = entry,
            categories = categories,
            onDismiss = { editingEntry = null },
            onConfirm = { amount, category, note ->
                scope.launch {
                    viewModel.updateEntry(entry.copy(amount = amount, category = category, note = note))
                    editingEntry = null
                }
            }
        )
    }

    deleteTarget?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete expense?") },
            text = { Text("Delete ${formatAmount(entry.amount)} from ${entry.category}?") },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch { viewModel.deleteEntry(entry.id) }
                    deleteTarget = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun PeriodSummaryCards(
    summary: ExpenseSummary,
    current: ExpensePeriod,
    onSelect: (ExpensePeriod) -> Unit
) {
    val cards = listOf(
        "WEEK" to summary.weekly,
        "MONTH" to summary.monthly,
        "YEAR" to summary.yearly
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        cards.forEach { (key, s) ->
            val period = when (key) {
                "WEEK" -> ExpensePeriod.WEEK
                "YEAR" -> ExpensePeriod.YEAR
                else -> ExpensePeriod.MONTH
            }
            val selected = period == current
            Card(modifier = Modifier.weight(1f)) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = s.label,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "₹${formatAmount(s.total)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("${s.count} entries", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun FilterChips(
    categories: List<CategoryTotal>,
    selected: String?,
    onSelect: (String?) -> Unit
) {
    if (categories.isEmpty()) return
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TextButton(onClick = { onSelect(null) }) { Text("All") }
        categories.forEach { c ->
            TextButton(onClick = { onSelect(if (selected == c.category) null else c.category) }) {
                Text("${c.category} (${formatAmount(c.total)})")
            }
        }
    }
}

@Composable
private fun ExpenseRow(
    entry: ExpenseEntry,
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
                Text(entry.category, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                if (entry.note.isNotBlank()) {
                    Text(entry.note, style = MaterialTheme.typography.bodySmall)
                }
                Text(
                    "₹${formatAmount(entry.amount)}",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Row {
                TextButton(onClick = onEdit) { Text("Edit") }
                TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

@Composable
private fun ExpenseDialog(
    title: String,
    initial: ExpenseEntry?,
    categories: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (Long, String, String) -> Unit
) {
    var amountText by remember(initial) { mutableStateOf(if (initial == null) "" else initial.amount.toString()) }
    var category by remember(initial) { mutableStateOf(initial?.category ?: categories.firstOrNull().orEmpty()) }
    var note by remember(initial) { mutableStateOf(initial?.note ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text("Amount") }
                )
                OutlinedTextField(
                    value = category,
                    onValueChange = { category = it },
                    label = { Text("Category") }
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val amount = amountText.toBigDecimalOrNull()?.multiply(java.math.BigDecimal(100))
                        ?.longValueExact() ?: -1L
                    if (amount > 0 && category.isNotBlank()) onConfirm(amount, category.trim(), note.trim())
                }
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

/** Indian-lakh grouping for whole rupees (Long). */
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
