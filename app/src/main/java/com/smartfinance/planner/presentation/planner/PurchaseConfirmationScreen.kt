package com.smartfinance.planner.presentation.planner
import androidx.lifecycle.viewModelScope

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import com.smartfinance.planner.domain.planner.model.PlanOutput
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItem
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PurchaseConfirmationScreen(
    navController: NavController,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val planType = stringResource(id = com.smartfinance.planner.R.string.app_name) // fallback
    val strategy = PlanStrategy.valueOf(planType)

    when (viewModel.uiState) {
        is PlannerViewModel.UiState.Loading -> {
            Scaffold(
                topBar = { TopAppBar(title = { Text("Confirm Purchase", fontWeight = FontWeight.Bold) }) }
            ) { padding ->
                CircularProgressIndicator(
                    modifier = Modifier.padding(padding).fillMaxSize()
                )
            }
        }
        is PlannerViewModel.UiState.Error -> {
            Scaffold(
                topBar = { TopAppBar(title = { Text("Confirm Purchase", fontWeight = FontWeight.Bold) }) }
            ) { padding ->
                Column(
                    modifier = Modifier.padding(padding).fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Error: ${(viewModel.uiState as PlannerViewModel.UiState.Error).message}", color = androidx.compose.material3.MaterialTheme.colorScheme.error)
                    PrimaryButton("Retry", onClick = { viewModel.dismissError() })
                }
            }
        }
        is PlannerViewModel.UiState.Content -> {
            val planOutput = (viewModel.uiState as PlannerViewModel.UiState.Content).planOutput
            renderPurchaseConfirmation(navController, viewModel, planOutput, strategy)
        }
        is PlannerViewModel.UiState.Confirming -> {
            Scaffold(
                topBar = { TopAppBar(title = { Text("Confirming Purchase...", fontWeight = FontWeight.Bold) }) }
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
fun renderPurchaseConfirmation(
    navController: NavController,
    viewModel: PlannerViewModel,
    planOutput: PlanOutput,
    strategy: PlanStrategy
) {
    // Track per-item quantities and prices
    val itemStates = remember {
        planOutput.selectedItems.map { item ->
            mutableStateOf(SelectedItemQty(
                requirementId = item.requirementId,
                plannedQuantity = item.plannedQuantity,
                actualQuantity = item.plannedQuantity,
                unitPrice = item.unitPrice
            ))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Confirm Purchase", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Plan: ${strategy.name.replace("_", " ")}", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Total Planned: ₹${planOutput.totalCost}", fontSize = 16.sp, fontWeight = FontWeight.Bold)

            // Items with editable quantities
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemStates.forEach { state ->
                    val item = state.value
                    val plannedItem = planOutput.selectedItems.first { it.requirementId == item.requirementId }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = if (item.actualQuantity > 0) androidx.compose.material3.MaterialTheme.colorScheme.surface else androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.5f)
                        )
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = plannedItem.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                Checkbox(
                                    checked = item.actualQuantity > 0,
                                    onCheckedChange = { checked ->
                                        state.value = item.copy(actualQuantity = if (checked) item.plannedQuantity else 0)
                                    }
                                )
                            }
                            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Planned: ${item.plannedQuantity} × ₹${item.unitPrice} = ₹${item.plannedQuantity * item.unitPrice}", fontSize = 12.sp)
                            }
                            if (item.actualQuantity > 0) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = item.actualQuantity.toString(),
                                        onValueChange = {
                                            val qty = it.toIntOrNull() ?: 0
                                            state.value = item.copy(actualQuantity = qty.coerceIn(0, item.plannedQuantity))
                                        },
                                        label = { Text("Bought qty", fontSize = 10.sp) },
                                        modifier = Modifier.width(80.dp).fillMaxWidth().weight(1f),
                                        singleLine = true,
                                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                                    )
                                    OutlinedTextField(
                                        value = item.unitPrice.toString(),
                                        onValueChange = {
                                            val price = it.toIntOrNull() ?: item.unitPrice
                                            state.value = item.copy(unitPrice = price)
                                        },
                                        label = { Text("Actual ₹/unit", fontSize = 10.sp) },
                                        modifier = Modifier.width(100.dp).fillMaxWidth().weight(1f),
                                        singleLine = true,
                                        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Summary
            val totalActual = itemStates.sumOf { it.value.actualQuantity * it.value.unitPrice }
            val balance = (viewModel.uiState as? PlannerViewModel.UiState.Content)?.planOutput?.remainingBalance ?: 0
            val balanceAfter = balance + planOutput.totalCost - totalActual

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
                        Text("Total Actual", fontSize = 14.sp)
                        Text("₹$totalActual", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    }
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Balance After", fontSize = 14.sp)
                        Text("₹$balanceAfter", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (balanceAfter >= 0) androidx.compose.material3.MaterialTheme.colorScheme.secondary else androidx.compose.material3.MaterialTheme.colorScheme.error)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SecondaryButton("Back to Edit", onClick = { navController.popBackStack() })
                PrimaryButton(
                    "✓ Confirm Purchases",
                    onClick = {
                        viewModel.viewModelScope.launch { viewModel.confirmPurchase(strategy, itemStates.map { it.value }) }
                    },
                    enabled = totalActual > 0 && balanceAfter >= 0
                )
            }
        }
    }
}