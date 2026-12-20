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
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Balance
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerInputsScreen(
    navController: NavController,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    var selectedStrategy by remember { mutableStateOf(PlanStrategy.BALANCED) }
    var budgetText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Purchase Planner", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        androidx.compose.material3.Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Budget Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Current Balance", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "₹${((viewModel.uiState as? PlannerViewModel.UiState.Content)?.planOutput?.remainingBalance ?: 0) + ((viewModel.uiState as? PlannerViewModel.UiState.Content)?.planOutput?.totalCost ?: 0)}",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                    )
                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it },
                        label = { Text("Budget for this plan (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Strategy Selection
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select Strategy", fontSize = 16.sp, fontWeight = FontWeight.Bold)

                StrategyOption(
                    strategy = PlanStrategy.PRIORITY_FIRST,
                    selected = selectedStrategy == PlanStrategy.PRIORITY_FIRST,
                    onClick = { selectedStrategy = PlanStrategy.PRIORITY_FIRST },
                    icon = Icons.Filled.Psychology,
                    title = "Priority-First",
                    description = "Maximize importance score"
                )
                StrategyOption(
                    strategy = PlanStrategy.MAX_ITEMS,
                    selected = selectedStrategy == PlanStrategy.MAX_ITEMS,
                    onClick = { selectedStrategy = PlanStrategy.MAX_ITEMS },
                    icon = Icons.Filled.FormatListNumbered,
                    title = "Max Items",
                    description = "Fit the most items"
                )
                StrategyOption(
                    strategy = PlanStrategy.BALANCED,
                    selected = selectedStrategy == PlanStrategy.BALANCED,
                    onClick = { selectedStrategy = PlanStrategy.BALANCED },
                    icon = Icons.Filled.Balance,
                    title = "Balanced",
                    description = "Importance + affordability",
                    recommended = true
                )
            }

            // Generate Button
            when (viewModel.uiState) {
                is PlannerViewModel.UiState.Loading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.fillMaxWidth().padding(16.dp)
                    )
                }
                is PlannerViewModel.UiState.Error -> { /* handled in results */ }
                else -> {
                    PrimaryButton("⚡ Generate Plan", onClick = {
                        viewModel.viewModelScope.launch {
                            val budgetPaise = budgetText.trim().toLongOrNull()?.let { it * 100 }
                            viewModel.setBudgetPaise(budgetPaise)
                            viewModel.generatePlans(selectedStrategy, budgetPaise)
                            // Carry the budget (paise; -1 = full balance) so the results
                            // screen — which owns its own ViewModel — regenerates with it.
                            navController.navigate("plan_results?planType=${selectedStrategy.name}&budget=${budgetPaise ?: -1L}")
                        }
                    })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StrategyOption(
    strategy: PlanStrategy,
    selected: Boolean,
    onClick: () -> Unit,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    recommended: Boolean = false
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .then(if (recommended) Modifier else Modifier),
        colors = androidx.compose.material3.CardDefaults.cardColors(
            containerColor = if (selected) androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer else androidx.compose.material3.MaterialTheme.colorScheme.surface
        ),
        onClick = onClick
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick,
                colors = androidx.compose.material3.RadioButtonDefaults.colors(
                    selectedColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
                )
            )
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Icon(icon, contentDescription = title, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = title, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    if (recommended) {
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(8.dp))
                        AssistChip(
                            onClick = {},
                            label = { Text("Recommended", fontSize = 10.sp, fontWeight = FontWeight.Bold) },
                            colors = AssistChipDefaults.assistChipColors(
                                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
                            )
                        )
                    }
                }
                Text(text = description, fontSize = 12.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}