package com.smartfinance.planner.presentation.planner

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CompareArrows
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.res.stringResource
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import com.smartfinance.planner.domain.planner.model.PlanOutput
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItem
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanResultsScreen(
    navController: NavController,
    viewModel: PlannerViewModel = hiltViewModel(),
    backStackEntry: androidx.navigation.NavBackStackEntry? = null
) {
    // Read the selected strategy and the user-entered budget (paise) from the nav
    // arguments. The budget is passed explicitly because this screen owns its OWN
    // ViewModel (hiltViewModel scoped to this destination), so a plan generated on
    // the inputs screen cannot be reused here. -1 / absent means "full balance".
    val planTypeArg = backStackEntry?.arguments?.getString("planType")
    val strategy = runCatching { PlanStrategy.valueOf(planTypeArg ?: "PRIORITY_FIRST") }
        .getOrDefault(PlanStrategy.PRIORITY_FIRST)
    val budgetArg = backStackEntry?.arguments?.getString("budget")
    val budgetPaise = budgetArg?.toLongOrNull()?.takeIf { it >= 0 }

    // Regenerate with the exact budget the user entered on the inputs screen. The
    // ViewModel's init generates a full-balance plan, so re-run on first composition
    // (and whenever the budget/strategy arguments change) to respect the budget.
    LaunchedEffect(budgetPaise, strategy) {
        viewModel.generatePlans(strategy, budgetPaise)
    }

    when (viewModel.uiState) {
        is PlannerViewModel.UiState.Loading -> {
            Scaffold(
                topBar = { TopAppBar(title = { Text("Plan Results", fontWeight = FontWeight.Bold) }) }
            ) { padding ->
                CircularProgressIndicator(
                    modifier = Modifier.padding(padding).fillMaxSize()
                )
            }
        }
        is PlannerViewModel.UiState.Error -> {
            Scaffold(
                topBar = { TopAppBar(title = { Text("Plan Results", fontWeight = FontWeight.Bold) }) }
            ) { padding ->
                Column(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: ${(viewModel.uiState as PlannerViewModel.UiState.Error).message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    PrimaryButton("Retry", onClick = { viewModel.generatePlans(strategy) })
                }
            }
        }
        is PlannerViewModel.UiState.Content -> {
            val planOutput = (viewModel.uiState as PlannerViewModel.UiState.Content).planOutput
            renderPlanResults(
                navController = navController,
                planOutput = planOutput,
                strategy = strategy,
                viewModel = viewModel
            )
        }
        is PlannerViewModel.UiState.Confirming -> {
            Scaffold(
                topBar = { TopAppBar(title = { Text("Confirming...", fontWeight = FontWeight.Bold) }) }
            ) { padding ->
                CircularProgressIndicator(
                    modifier = Modifier.padding(padding).fillMaxSize()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun renderPlanResults(
    navController: NavController,
    planOutput: PlanOutput,
    strategy: PlanStrategy,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    var replanDialogOpen by remember { mutableStateOf(false) }
    var replanBudget by remember { mutableStateOf("") }
    var includeRemaining by remember { mutableStateOf(false) }
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Plan Results: ${strategy.name.replace("_", " ")}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        // Single scrollable body: budget summary, the Buy Now list, the explanation
        // and the action buttons all scroll together so the Buy Now items are NOT
        // trapped in a small nested scroll box. Re-plan controls are now a single
        // compact button (opens a dialog) so the Buy Now list gets full height.
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Budget Summary
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Available for Purchases", fontSize = 14.sp)
                            Text("₹${planOutput.remainingBalance + planOutput.totalCost}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Total Selected", fontSize = 14.sp)
                            Text("₹${planOutput.totalCost}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Remaining Balance", fontSize = 14.sp)
                            Text("₹${planOutput.remainingBalance}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.secondary)
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Items Selected", fontSize = 14.sp)
                            Text("${planOutput.selectedItems.size}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Re-plan: single compact button (opens a lightweight dialog with the budget
            // input + "Include remaining" toggle + Apply). Kept out of the scrolling
            // body as a trailing action so the Buy Now list gets maximum height.
            // Handled in the action row at the bottom via a Re-plan button + AlertDialog.

            // Buy Now Items — scroll with the main screen (this LazyColumn is the
            // single scroll container), so items are NOT trapped in a nested box.
            if (planOutput.selectedItems.isNotEmpty()) {
                item {
                    Text("Buy Now", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                items(planOutput.selectedItems) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = if (planOutput.strategy == PlanStrategy.BALANCED)
                                androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                            else androidx.compose.material3.MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                AssistChip(
                                    onClick = {},
                                    label = {
                                        Text("${item.priority.name} / ${item.needWant.name}", fontSize = 10.sp)
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = when (item.priority.name) {
                                            "CRITICAL" -> androidx.compose.material3.MaterialTheme.colorScheme.errorContainer
                                            "HIGH" -> androidx.compose.material3.MaterialTheme.colorScheme.tertiaryContainer
                                            "MEDIUM" -> androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                                            "LOW" -> androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                                            else -> androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
                                        }
                                    )
                                )
                            }
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${item.plannedQuantity} × ₹${item.unitPrice} = ₹${item.plannedQuantity * item.unitPrice}", fontSize = 12.sp)
                                if (planOutput.perItemReasons.containsKey(item.requirementId)) {
                                    Text(planOutput.perItemReasons[item.requirementId]!!, fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Explanation
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = androidx.compose.material3.CardDefaults.cardColors(
                        containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Why this plan?", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text(planOutput.explanation, fontSize = 12.sp)
                    }
                }
            }

            // Action Buttons
            item {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryButton("📋 Compare All", onClick = {
                            // TODO: Navigate to comparison view
                        })
                        PrimaryButton("✓ Confirm Purchase", onClick = {
                            navController.navigate("purchase_confirmation?planType=${strategy.name}")
                        })
                    }
                    // Single compact Re-plan button (opens dialog with budget input +
                    // "Include remaining" toggle + Apply), reusing the exact existing
                    // setBudgetPaise / generatePlans logic.
                    OutlinedButton(
                        onClick = { replanDialogOpen = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("🔄 Re-plan (respects budget)")
                    }
                }
            }
        }
    }

    // Lightweight Re-plan dialog: budget input + "Include remaining" toggle + Apply.
    if (replanDialogOpen) {
        AlertDialog(
            onDismissRequest = { replanDialogOpen = false },
            title = { Text("Re-plan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = replanBudget,
                        onValueChange = { replanBudget = it },
                        label = { Text("Budget ₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = includeRemaining,
                            onCheckedChange = { includeRemaining = it }
                        )
                        Text("Include remaining (full balance)", fontSize = 13.sp)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (includeRemaining) {
                        viewModel.setBudgetPaise(null)
                        viewModel.generatePlans(strategy, null)
                    } else {
                        val b = replanBudget.trim().toLongOrNull()?.let { it * 100 }
                        viewModel.setBudgetPaise(b)
                        viewModel.generatePlans(strategy, b)
                    }
                    replanDialogOpen = false
                }) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { replanDialogOpen = false }) { Text("Cancel") }
            }
        )
    }
}