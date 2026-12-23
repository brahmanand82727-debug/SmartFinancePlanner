package com.smartfinance.planner.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.geometry.Offset
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.EmptyState
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.RequirementCard
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.navigation.AppRoute
import com.smartfinance.planner.presentation.common.navigation.requirementDetailRoute
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import com.smartfinance.planner.presentation.khatabook.KhatabookDashboardCard
import com.smartfinance.planner.presentation.khatabook.KhatabookViewModel
import com.smartfinance.planner.presentation.prep.PeopleListScreen
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.ui.text.style.TextOverflow


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel = hiltViewModel()) {
    val balance by viewModel.balance?.let {
        androidx.compose.runtime.derivedStateOf { it }
    } ?: androidx.compose.runtime.mutableStateOf(null)

    var showAddMoney by remember { mutableStateOf(false) }
    var addMoneyText by remember { mutableStateOf("") }

    val khatabookVm: KhatabookViewModel = hiltViewModel()
    val kSummary by khatabookVm.summary.collectAsStateWithLifecycle()

    val expenseSummary by viewModel.expenseSummary.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(requirementDetailRoute(0, false)) },
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Requirement")
            }
        },
        bottomBar = {
            NavigationBar(
                // Clear the system navigation bar / gesture inset so the bar
                // and its labels never sit under the nav bar or gesture area.
                modifier = Modifier.navigationBarsPadding()
            ) {
                val items = listOf(
                    AppRoute.Dashboard to Icons.Default.Home,
                    AppRoute.Requirements to Icons.Default.ShoppingCart,
                    AppRoute.History to Icons.Default.History,
                    AppRoute.Settings to Icons.Default.Settings,
                    AppRoute.MeetingPrep to Icons.Default.Edit
                )
                items.forEach { (route, icon) ->
                    val selected = navController.currentDestination?.route?.startsWith(route.toString().lowercase()) == true
                    NavigationBarItem(
                        icon = {
                            Icon(
                                icon,
                                contentDescription = route.toString(),
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        label = {
                            Text(
                                text = footerLabel(route),
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        selected = selected,
                        onClick = { navController.navigate(route.toString()) { popUpTo(navController.graph.findStartDestination().id) } }
                    )
                }
            }
        }
    ) { padding ->
        // Content area: respect Scaffold's top/bottom insets AND the system
        // navigation-bar inset so bottom actions never clip or crowd content.
        Box(
            modifier = Modifier
                .padding(padding)
                .navigationBarsPadding()
                .fillMaxSize()
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // In-app update banner
                val updMsg = viewModel.updateMessage
                if (updMsg != null) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = androidx.compose.material3.CardDefaults.cardColors(
                            containerColor = if (viewModel.updateAvailableVersion != null)
                                androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                            else androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = updMsg,
                                modifier = Modifier.weight(1f),
                                fontSize = 13.sp
                            )
                            TextButton(onClick = {
                                if (viewModel.updateAvailableVersion != null) viewModel.checkForUpdates()
                                else viewModel.checkForUpdates()
                            }) { Text(if (viewModel.updateAvailableVersion != null) "Update" else "Check") }
                            TextButton(onClick = { viewModel.dismissUpdateBanner() }) { Text("Dismiss") }
                        }
                    }
                }
                // Balance Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Current Balance", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
                            IconButton(onClick = { /* edit balance */ }) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit balance", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
                            }
                        }
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "₹${(balance?.currentAmount ?: 0L) / 100}",
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = androidx.compose.material3.MaterialTheme.colorScheme.primary
                        )
                    }
                }

                // Stats Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatCard("Planned", "₹${viewModel.plannedTotal / 100}", Icons.Default.ShoppingCart)
                    StatCard("Affordable", "₹${viewModel.affordableBalance}", Icons.Default.AccountBalanceWallet)
                    StatCard("Remaining", "₹${viewModel.remainingBalance}", Icons.Default.ReceiptLong)
                }

                // Quick Actions
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PrimaryButton("🧮 Plan Purchases", onClick = { navController.navigate(AppRoute.PlannerInputs.toString()) })
                    SecondaryButton("🙋 Meeting Prep", onClick = { navController.navigate(AppRoute.MeetingPrep.toString()) })
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryButton("+ Add Money", onClick = { addMoneyText = ""; showAddMoney = true })
                        PrimaryButton("− Add Expense", onClick = { navController.navigate(AppRoute.Expenses.toString()) })
                    }
                    SecondaryButton("📒 Khatabook / Ledger", onClick = { navController.navigate(AppRoute.Khatabook.toString()) })
                }

                // Khatabook dashboard summary card (receivable / payable / net).
                KhatabookDashboardCard(
                    totalReceivable = kSummary.totalReceivable,
                    totalPayable = kSummary.totalPayable,
                    netBalance = kSummary.netBalance,
                    onClick = { navController.navigate(AppRoute.Khatabook.toString()) }
                )

                // Expenses dashboard summary card (weekly/monthly/yearly totals).
                ExpensesSummaryCard(
                    summary = expenseSummary,
                    onViewAll = { navController.navigate(AppRoute.Expenses.toString()) },
                    onAddExpense = { navController.navigate(AppRoute.Expenses.toString()) }
                )

                // Top Requirements
                if (viewModel.topRequirements.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Top Priorities", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        viewModel.topRequirements.forEach { req ->
                            RequirementCard(
                                name = req.name,
                                price = req.expectedPrice,
                                quantity = req.quantity,
                                priority = req.priority.name,
                                needWant = req.needWant.name,
                                status = req.status.name,
                                onEdit = { navController.navigate(requirementDetailRoute(req.id, true)) },
                                onDelete = { /* TODO */ }
                            )
                        }
                    }
                } else {
                    EmptyState(
                        message = "No requirements yet",
                        actionText = "Add your first item",
                        onAction = { navController.navigate(requirementDetailRoute(0, false)) }
                    )
                }
            }
        }

        if (showAddMoney) {
            AlertDialog(
                onDismissRequest = { showAddMoney = false },
                title = { Text("Add Money") },
                text = {
                    Column {
                        Text("Enter amount to add (in ₹):")
                        androidx.compose.material3.OutlinedTextField(
                            value = addMoneyText,
                            onValueChange = { addMoneyText = it.filter { c -> c.isDigit() || c == '.' } },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        val paise = (addMoneyText.toDoubleOrNull() ?: 0.0) * 100
                        if (paise > 0) {
                            viewModel.addMoney(paise.toLong())
                            showAddMoney = false
                            addMoneyText = ""
                        }
                    }) { Text("Add") }
                },
                dismissButton = {
                    TextButton(onClick = { showAddMoney = false }) { Text("Cancel") }
                }
            )
        }
    }
}

/** Short, consistent footer labels for the Dashboard NavigationBar. */
private fun footerLabel(route: AppRoute): String = when (route) {
    AppRoute.Dashboard -> "Dashboard"
    AppRoute.Requirements -> "Requirements"
    AppRoute.History -> "History"
    AppRoute.Settings -> "Settings"
    AppRoute.MeetingPrep -> "People"
    else -> route.toString()
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp),
        elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = label, tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
            androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(4.dp))
            Text(text = value, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Text(text = label, fontSize = 10.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}