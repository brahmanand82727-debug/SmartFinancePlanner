package com.smartfinance.planner.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Offset
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.BottomNavigation
import androidx.compose.material3.BottomNavigationItem
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavController
import androidx.navigation.compose.navGraph
import androidx.navigation.compose.rememberNavController
import com.smartfinance.planner.presentation.common.composables.EmptyState
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.RequirementCard
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.navigation.AppRoute
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme

@Composable
fun DashboardScreen(navController: NavController, viewModel: DashboardViewModel = hiltViewModel()) {
    val balance by viewModel.balance?.let { 
        androidx.compose.runtime.derivedStateOf { it }
    } ?: androidx.compose.runtime.mutableStateOf(null)

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("Dashboard", fontWeight = FontWeight.Bold) },
                colors = androidx.compose.material3.TopAppBarDefaults.smallTopAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate(AppRoute.RequirementDetail(0, false).toString()) },
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Requirement")
            }
        },
        bottomBar = {
            BottomNavigation {
                val items = listOf(
                    AppRoute.Dashboard to Icons.Default.Home,
                    AppRoute.Requirements to Icons.Default.ShoppingCart,
                    AppRoute.History to Icons.Default.History,
                    AppRoute.Settings to Icons.Default.Settings
                )
                items.forEach { (route, icon) ->
                    val selected = navController.currentDestination?.route?.startsWith(route.toString().lowercase()) == true
                    BottomNavigationItem(
                        icon = { Icon(icon, contentDescription = route.toString()) },
                        label = { Text(route.toString(), fontSize = 10.sp) },
                        selected = selected,
                        onClick = { navController.navigate(route.toString()) { popUpTo(navController.graph.findStartDestination().id) { inclusive = true } } }
                    )
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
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
                    PrimaryButton("🧮 Plan Purchases") { navController.navigate(AppRoute.PlannerInputs.toString()) }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SecondaryButton("+ Add Money") { /* TODO */ }
                        SecondaryButton("− Add Expense") { /* TODO */ }
                    }
                }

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
                                onEdit = { navController.navigate(AppRoute.RequirementDetail(req.id, true).toString()) },
                                onDelete = { /* TODO */ }
                            )
                        }
                    }
                } else {
                    EmptyState(
                        message = "No requirements yet",
                        actionText = "Add your first item",
                        onAction = { navController.navigate(AppRoute.RequirementDetail(0, false).toString()) }
                    )
                }
            }
        }
    }
}

@Composable
fun StatCard(label: String, value: String, icon: androidx.compose.material.icons.filled.Home) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .weight(1f)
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