package com.smartfinance.planner.presentation.requirements
import androidx.lifecycle.viewModelScope

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.sp
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.TextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Scaffold
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.InputField
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import kotlin.OptIn
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditRequirementScreen(
    navController: NavController,
    viewModel: RequirementViewModel = hiltViewModel(),
    requirementId: Long = 0,
    isEdit: Boolean = false
) {
    var name by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf("1") }
    var category by remember { mutableStateOf("Food") }
    var priority by remember { mutableStateOf(Priority.CRITICAL) }
    var needWant by remember { mutableStateOf(NeedWant.NEED) }
    var notes by remember { mutableStateOf("") }

    val categories = listOf("Food", "Transport", "Shopping", "Bills", "Entertainment", "Health", "Education", "Other")
    val priorities = listOf(Priority.CRITICAL, Priority.HIGH, Priority.MEDIUM, Priority.LOW)
    val needWants = listOf(NeedWant.NEED, NeedWant.WANT)

    var catExpanded by remember { mutableStateOf(false) }
    var priExpanded by remember { mutableStateOf(false) }
    var nwExpanded by remember { mutableStateOf(false) }
    var isSaving by remember { mutableStateOf(false) }
    var saveError by remember { mutableStateOf<String?>(null) }

    androidx.compose.runtime.LaunchedEffect(requirementId) {
        if (isEdit && requirementId > 0) {
            viewModel.requirements.find { it.id == requirementId }?.let { req ->
                name = req.name
                price = (req.expectedPrice / 100).toString()
                quantity = req.quantity.toString()
                category = req.category
                priority = req.priority
                needWant = req.needWant
                notes = req.notes ?: ""
            }
        }
    }

    val canSave = name.isNotBlank() && price.toDoubleOrNull() != null && price.toDouble() > 0 && quantity.toIntOrNull() != null && quantity.toInt() >= 1

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEdit) "Edit Requirement" else "Add New Requirement", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp).verticalScroll(rememberScrollState()).imePadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            InputField(label = "Name *", value = name, onValueChange = { name = it })
            InputField(
                label = "Expected Price (₹) *",
                value = price,
                onValueChange = { price = it },
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )
            InputField(
                label = "Quantity *",
                value = quantity,
                onValueChange = { quantity = it },
                keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
            )

            // Category / Priority / Need-Want pickers: robust anchor + DropdownMenu (no ExposedDropdownMenuBox fragility)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { catExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Category: $category") }
                    DropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catExpanded = false })
                        }
                    }
                }
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { priExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Priority: ${priority.name}") }
                    DropdownMenu(expanded = priExpanded, onDismissRequest = { priExpanded = false }) {
                        priorities.forEach { pri ->
                            DropdownMenuItem(text = { Text(pri.name) }, onClick = { priority = pri; priExpanded = false })
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { nwExpanded = true },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Need/Want: ${needWant.name}") }
                    DropdownMenu(expanded = nwExpanded, onDismissRequest = { nwExpanded = false }) {
                        needWants.forEach { nw ->
                            DropdownMenuItem(text = { Text(nw.name) }, onClick = { needWant = nw; nwExpanded = false })
                        }
                    }
                }
            }

            InputField(
                label = "Notes",
                value = notes,
                onValueChange = { notes = it },
                singleLine = false
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PrimaryButton(
                    if (isEdit) "Save Changes" else "Save",
                    enabled = canSave && !isSaving,
                    onClick = {
                        if (isSaving) return@PrimaryButton
                        isSaving = true
                        saveError = null
                        val req = Requirement(
                            id = if (isEdit) requirementId else 0,
                            name = name,
                            expectedPrice = (price.toDouble() * 100).toLong(),
                            quantity = quantity.toInt(),
                            purchasedUnits = if (isEdit) viewModel.requirements.find { it.id == requirementId }?.purchasedUnits ?: 0 else 0,
                            category = category,
                            priority = priority,
                            needWant = needWant,
                            notes = if (notes.isBlank()) null else notes,
                            status = if (isEdit) viewModel.requirements.find { it.id == requirementId }?.status ?: RequirementStatus.PLANNED else RequirementStatus.PLANNED
                        )
                        // Await the suspend insert/update INSIDE the coroutine; only navigate on Success.
                        viewModel.viewModelScope.launch {
                            val res = if (isEdit) viewModel.updateRequirement(req) else viewModel.addRequirement(req)
                            when (res) {
                                is com.smartfinance.planner.core.Result.Success -> {
                                    isSaving = false
                                    navController.popBackStack()
                                }
                                is com.smartfinance.planner.core.Result.Failure -> {
                                    // Stay on the form so the user can correct and retry; surface the error.
                                    isSaving = false
                                    saveError = res.error
                                }
                            }
                        }
                    }
                )
                saveError?.let { err ->
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                TextButton(onClick = { navController.popBackStack() }, modifier = Modifier.fillMaxWidth()) {
                    Text("Cancel")
                }
            }
        }
    }
}