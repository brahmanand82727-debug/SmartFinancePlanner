package com.smartfinance.planner.presentation.settings

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SmallTopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filedownload
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Info
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavController
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.composables.SecondaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme

@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val showDeleteConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            SmallTopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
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
                    icon = Icons.Default.ArrowBack
                ) { /* TODO */ }
                SettingsRow(
                    label = "Dark Theme",
                    value = "",
                    icon = if (viewModel.isDarkTheme) Icons.Default.DarkMode else Icons.Default.LightMode
                ) {
                    Switch(
                        checked = viewModel.isDarkTheme,
                        onCheckedChange = { viewModel.toggleTheme() },
                        colors = androidx.compose.material3.SwitchDefaults.colors(
                            thumbColor = androidx.compose.material3.MaterialTheme.colorScheme.primary,
                            trackColor = androidx.compose.material3.MaterialTheme.colorScheme.primaryContainer
                        )
                    )
                }
            }

            // Data Section
            SettingsSection("Data") {
                SettingsActionRow("📤 Export JSON", icon = Icons.Default.FileDownload) { /* TODO */ }
                SettingsActionRow("📊 Export CSV", icon = Icons.Default.FileDownload) { /* TODO */ }
                SettingsActionRow("📥 Import JSON", icon = Icons.Default.Upload) { /* TODO */ }
                SettingsActionRow("🗑 Delete All Data", icon = Icons.Default.Delete, destructive = true) {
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
                SettingsActionRow("Licenses", icon = Icons.Default.Info) { /* TODO */ }
                SettingsActionRow("Privacy Policy", icon = Icons.Default.Info) { /* TODO */ }
            }

            // Delete Confirmation Dialog
            if (showDeleteConfirm) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { showDeleteConfirm = false },
                    confirmButton = {
                        androidx.compose.material3.TextButton(
                            onClick = {
                                viewModel.deleteAllData()
                                showDeleteConfirm = false
                            }
                        ) { Text("Delete", color = androidx.compose.material3.MaterialTheme.colorScheme.error) }
                    },
                    dismissButton = {
                        androidx.compose.material3.TextButton(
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
    icon: androidx.compose.material.icons.filled.Home? = null,
    valueColor: androidx.compose.ui.graphics.Color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant,
    action: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .then(if (action != {}) androidx.compose.foundation.layout.Box(Modifier.fillMaxWidth().background(androidx.compose.material3.MaterialTheme.colorScheme.surface).then(androidx.compose.foundation.background(androidx.compose.material3.MaterialTheme.colorScheme.surface))) else Modifier)
    ) {
        icon?.let { Icon(it, contentDescription = "", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant) }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = value, fontSize = 14.sp, color = valueColor)
        if (action != {}) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Next", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun SettingsActionRow(label: String, icon: androidx.compose.material.icons.filled.Home? = null, destructive: Boolean = false, action: () -> Unit) {
    val color = if (destructive) androidx.compose.material3.MaterialTheme.colorScheme.error else androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
            .fillMaxWidth()
            .then(androidx.compose.foundation.background(androidx.compose.material3.MaterialTheme.colorScheme.surface))
            .then(androidx.compose.material.RippleTheme::class)
    ) {
        icon?.let { Icon(it, contentDescription = "", tint = color) }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = color)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Icon(Icons.Default.ArrowBack, contentDescription = "Next", tint = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
    }
}