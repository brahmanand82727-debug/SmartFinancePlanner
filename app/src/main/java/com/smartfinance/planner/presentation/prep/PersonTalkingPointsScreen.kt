package com.smartfinance.planner.presentation.prep

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController

val PREP_CATEGORIES = listOf("All", "Urgent", "Money", "Work", "Personal", "General")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonTalkingPointsScreen(
    personId: Long,
    navController: NavController,
    viewModel: MeetingPrepViewModel = hiltViewModel()
) {
    val points by viewModel.selectedPersonWithPoints.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    var newPoint by remember { mutableStateOf("") }
    var newPointCategory by remember { mutableStateOf("General") }
    var showDeletePerson by remember { mutableStateOf(false) }
    var editingPoint by remember { mutableStateOf<com.smartfinance.planner.domain.prep.model.TalkingPoint?>(null) }
    var editContent by remember { mutableStateOf("") }
    var editCategory by remember { mutableStateOf("General") }
    // Dropdown expanded state for filter + add + edit selectors
    var filterOpen by remember { mutableStateOf(false) }
    var addCatOpen by remember { mutableStateOf(false) }
    var editCatOpen by remember { mutableStateOf(false) }

    // This screen has its own ViewModel instance; seed it with the person from the route.
    LaunchedEffect(personId) { viewModel.selectPerson(personId) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(points?.person?.name ?: "Talking points", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeletePerson = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete person")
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
                .padding(padding)
                .fillMaxSize()
        ) {
            // Summary line
            val total = points?.talkingPoints?.size ?: 0
            val discussed = points?.talkingPoints?.count { it.isDiscussed } ?: 0
            Text(
                text = "$discussed of $total discussed",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // Quick-add row with compact category selector
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = newPoint,
                    onValueChange = { newPoint = it },
                    modifier = Modifier.weight(1f),
                    placeholder = { Text("Add a talking point…") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
                Spacer(modifier = Modifier.padding(start = 8.dp))
                Button(
                    onClick = {
                        if (newPoint.isNotBlank()) {
                            viewModel.addTalkingPoint(personId, newPoint, newPointCategory)
                            newPoint = ""
                        }
                    },
                    enabled = newPoint.isNotBlank()
                ) {
                    Text("Add")
                }
            }

            // Compact category dropdown for the new point (defaults to General)
                CategoryDropdown(
                    label = "Category",
                    selected = newPointCategory,
                    options = PREP_CATEGORIES.filter { it != "All" },
                    onSelect = { newPointCategory = it },
                    expanded = addCatOpen,
                    onExpandedChange = { addCatOpen = it },
                    modifier = Modifier
                        .padding(top = 4.dp)
                        .fillMaxWidth()
                )

            // Compact category filter dropdown above the list (reactive flow preserved)
                CategoryDropdown(
                    label = "Filter by category",
                    selected = selectedCategory,
                    options = PREP_CATEGORIES, // includes All
                    onSelect = { viewModel.onCategoryChange(it) },
                    expanded = filterOpen,
                    onExpandedChange = { filterOpen = it },
                    modifier = Modifier
                        .padding(vertical = 4.dp)
                        .fillMaxWidth()
                )

            val list = points?.talkingPoints
            if (list.isNullOrEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (selectedCategory == "All") "No talking points yet. Add one above."
                               else "No $selectedCategory points. Try another filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    items(list, key = { it.id }) { point ->
                        TalkingPointRow(
                            point = point,
                            onToggle = { viewModel.toggleDiscussed(point) },
                            onEdit = {
                                editingPoint = point
                                editContent = point.content
                                editCategory = point.category
                            },
                            onDelete = { viewModel.deleteTalkingPoint(point.id) }
                        )
                    }
                }
            }
        }
    }

    if (showDeletePerson) {
        AlertDialog(
            onDismissRequest = { showDeletePerson = false },
            title = { Text("Delete ${points?.person?.name ?: "person"}?") },
            text = { Text("This will also delete all their talking points. This can't be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deletePerson(personId)
                    navController.popBackStack()
                }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { showDeletePerson = false }) { Text("Cancel") } }
        )
    }

    editingPoint?.let { point ->
        AlertDialog(
            onDismissRequest = { editingPoint = null },
            title = { Text("Edit talking point") },
            text = {
                Column {
                    OutlinedTextField(
                        value = editContent,
                        onValueChange = { editContent = it },
                        label = { Text("Content") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    CategoryDropdown(
                        label = "Category",
                        selected = editCategory,
                        options = PREP_CATEGORIES.filter { it != "All" },
                        onSelect = { editCategory = it },
                        expanded = editCatOpen,
                        onExpandedChange = { editCatOpen = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateTalkingPoint(point.copy(content = editContent.trim(), category = editCategory))
                    editingPoint = null
                }, enabled = editContent.isNotBlank()) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingPoint = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun TalkingPointRow(
    point: com.smartfinance.planner.domain.prep.model.TalkingPoint,
    onToggle: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = point.isDiscussed,
            onCheckedChange = { onToggle() }
        )
        Text(
            text = point.content,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (point.isDiscussed) FontWeight.Normal else FontWeight.Medium,
            textDecoration = if (point.isDiscussed) androidx.compose.ui.text.style.TextDecoration.LineThrough else null,
            color = if (point.isDiscussed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
        )
        CategoryBadge(category = point.category, isDiscussed = point.isDiscussed)
        IconButton(onClick = onEdit) {
            Icon(Icons.Default.Edit, contentDescription = "Edit point")
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Delete point", tint = MaterialTheme.colorScheme.error)
        }
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun CategoryDropdown(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    expanded: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = onExpandedChange,
        modifier = modifier
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                .fillMaxWidth()
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { onExpandedChange(false) }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        onExpandedChange(false)
                    }
                )
            }
        }
    }
}

@Composable
private fun CategoryBadge(category: String, isDiscussed: Boolean) {
    val container = when (category) {
        "Urgent" -> MaterialTheme.colorScheme.errorContainer
        "Money" -> MaterialTheme.colorScheme.tertiaryContainer
        "Work" -> MaterialTheme.colorScheme.secondaryContainer
        "Personal" -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val content = when (category) {
        "Urgent" -> MaterialTheme.colorScheme.onErrorContainer
        "Money" -> MaterialTheme.colorScheme.onTertiaryContainer
        "Work" -> MaterialTheme.colorScheme.onSecondaryContainer
        "Personal" -> MaterialTheme.colorScheme.onPrimaryContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    AssistChip(
        onClick = {},
        label = { Text(category, style = MaterialTheme.typography.labelSmall) },
        colors = AssistChipDefaults.assistChipColors(
            containerColor = container,
            labelColor = content
        ),
        modifier = Modifier.padding(horizontal = 4.dp),
        enabled = !isDiscussed
    )
}