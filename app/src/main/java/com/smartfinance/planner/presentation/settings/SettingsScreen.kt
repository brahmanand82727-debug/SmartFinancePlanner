import androidx.lifecycle.viewModelScope
package com.smartfinance.planner.presentation.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Info
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import kotlin.OptIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.material3.IconButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Display Section
            SettingsSection("Display") {
                SettingsRow(
                    label = "Currency",
                    value = "INR (₹)",
                    icon = Icons.Filled.ArrowBack
                ) { /* TODO */ }
                SettingsRow(
                    label = "Dark Theme",
                    value = "",
                    icon = if (viewModel.isDarkTheme) Icons.Filled.DarkMode else Icons.Filled.LightMode
                ) {
                    Switch(
                        checked = viewModel.isDarkTheme,
                        onCheckedChange = { viewModel.toggleTheme() },
                        colors = androidx.compose.material3.SwitchDefaults.colors()
                    )
                }
            }

            // Data Section
            SettingsSection("Data") {
                SettingsActionRow("📤 Export JSON", icon = Icons.Filled.FileDownload) { /* TODO */ }
                SettingsActionRow("📊 Export CSV", icon = Icons.Filled.FileDownload) { /* TODO */ }
                SettingsActionRow("📥 Import JSON", icon = Icons.Filled.Upload) { /* TODO */ }
                SettingsActionRow("🗑 Delete All Data", icon = Icons.Filled.Delete, destructive = true) {
                    showDeleteConfirm = true
                }
            }

            // Privacy Section
            SettingsSection("Privacy") {
                SettingsRow(
                    label = "Local-only data",
                    value = "✓",
                    valueColor = androidx.compose.material3.MaterialTheme.colorScheme.secondary
                ) {}
                SettingsRow(
                    label = "No tracking / analytics",
                    value = "✓",
                    valueColor = androidx.compose.material3.MaterialTheme.colorScheme.secondary
                ) {}
                SettingsRow(
                    label = "Network permission",
                    value = "None",
                    valueColor = androidx.compose.material3.MaterialTheme.colorScheme.secondary
                ) {}
            }

            // About Section
            SettingsSection("About") {
                SettingsRow(
                    label = "Version",
                    value = "1.0"
                ) {}
                SettingsActionRow("Licenses", icon = Icons.Filled.Info) { /* TODO */ }
                SettingsActionRow("Privacy Policy", icon = Icons.Filled.Info) { /* TODO */ }
            }

            // Delete Confirmation Dialog
            if (showDeleteConfirm) {
                AlertDialog(
                    onDismissRequest = { showDeleteConfirm = false },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.viewModelScope.launch { viewModel.deleteAllData() }
                                showDeleteConfirm = false
                            }
                        ) { Text("Delete", color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = {
                        TextButton(
                            onClick = { showDeleteConfirm = false }
                        ) { Text("Cancel") }
                    },
                    title = { Text("Delete All Data?") },
                    text = { Text("This will permanently erase all your financial data, including requirements, transactions, and saved plans. This action cannot be undone.") }
                )
            }
        }
    }
}

@Composable
fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                content()
            }
        }
    }
}

@Composable
fun SettingsRow(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
    valueColor: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    action: () -> Unit = {}
) {
    val hasAction = remember { action != {} }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .then(if (hasAction) Modifier.background(androidx.compose.material3.MaterialTheme.colorScheme.surface) else Modifier)
    ) {
        icon?.let { androidx.compose.material3.Icon(it, contentDescription = "", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = value, fontSize = 14.sp, color = valueColor)
        if (hasAction) {
            androidx.compose.material3.Icon(Icons.Filled.ArrowBack, contentDescription = "Next", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsActionRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, destructive: Boolean = false, action: () -> Unit) {
    val color = if (destructive) androidx.compose.material3.MaterialTheme.colorScheme.error else androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
    ) {
        icon?.let { androidx.compose.material3.Icon(it, contentDescription = "", tint = color) }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = color)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        androidx.compose.material3.Icon(Icons.Filled.ArrowBack, contentDescription = "Next", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    }
}