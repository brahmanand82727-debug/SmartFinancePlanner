package com.smartfinance.planner.presentation.requirements
import androidx.lifecycle.viewModelScope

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.clickable
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Scaffold
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.TextField
import androidx.compose.material3.TextButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.EmptyState
import com.smartfinance.planner.presentation.common.composables.RequirementCard
import com.smartfinance.planner.presentation.common.navigation.AppRoute
import com.smartfinance.planner.presentation.common.navigation.requirementDetailRoute
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RequirementListScreen(navController: NavController, viewModel: RequirementViewModel = hiltViewModel()) {
    var searchText by remember { mutableStateOf("") }
    var filterExpanded by remember { mutableStateOf(false) }
    var sortExpanded by remember { mutableStateOf(false) }

    val statusFilters = listOf("All", "Planned", "Recommended", "Purchased", "Deferred", "Cancelled")
    val sortOptions = listOf("Priority", "Name", "Price", "Category")

    // Search is applied client-side on top of the VM's filtered+sorted list.
    val displayList = remember(viewModel.requirements, searchText) {
        RequirementViewModel.filterRequirements(viewModel.requirements, searchText)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Requirements", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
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
                Icon(Icons.Filled.Add, contentDescription = "Add Requirement")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Search
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    label = { Text("Search requirements") },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = "Search") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                // Filter & Sort (plain DropdownMenu anchored to a Box-wrapped TextField — reliable anchoring)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(modifier = Modifier.weight(1f)) {
                        TextField(
                            value = if (viewModel.filterStatus == null) "All" else viewModel.filterStatus!!,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Filter") },
                            trailingIcon = { Icon(Icons.Filled.FilterList, contentDescription = "Filter") },
                            modifier = Modifier.fillMaxWidth().clickable { filterExpanded = true }
                        )
                        DropdownMenu(
                            expanded = filterExpanded,
                            onDismissRequest = { filterExpanded = false }
                        ) {
                            statusFilters.forEach { status ->
                                DropdownMenuItem(
                                    text = { Text(status) },
                                    onClick = {
                                        viewModel.setFilter(if (status == "All") null else status)
                                        filterExpanded = false
                                    }
                                )
                            }
                        }
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        TextField(
                            value = viewModel.sortBy.replaceFirstChar { it.uppercase() },
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Sort") },
                            trailingIcon = { Icon(Icons.Filled.Sort, contentDescription = "Sort") },
                            modifier = Modifier.fillMaxWidth().clickable { sortExpanded = true }
                        )
                        DropdownMenu(
                            expanded = sortExpanded,
                            onDismissRequest = { sortExpanded = false }
                        ) {
                            sortOptions.forEach { sort ->
                                DropdownMenuItem(
                                    text = { Text(sort) },
                                    onClick = {
                                        viewModel.setSort(sort.lowercase())
                                        sortExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                // Requirements List
                if (displayList.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)
                    ) {
                        items(displayList) { req ->
                            RequirementCard(
                                name = req.name,
                                price = req.expectedPrice,
                                quantity = req.quantity,
                                priority = req.priority.name,
                                needWant = req.needWant.name,
                                status = req.status.name,
                                onEdit = { navController.navigate(requirementDetailRoute(req.id, true)) },
                                onDelete = { viewModel.viewModelScope.launch { viewModel.deleteRequirement(req.id) } }
                            )
                        }
                    }
                } else if (searchText.isNotBlank()) {
                    EmptyState(
                        message = "No requirements match \"$searchText\"",
                        actionText = "Clear search",
                        onAction = { searchText = "" }
                    )
                } else {
                    EmptyState(
                        message = "No requirements found",
                        actionText = "Add your first requirement",
                        onAction = { navController.navigate(requirementDetailRoute(0, false)) }
                    )
                }
            }
        }
    }
}