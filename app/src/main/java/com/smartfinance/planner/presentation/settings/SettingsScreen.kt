package com.smartfinance.planner.presentation.settings
import androidx.lifecycle.viewModelScope

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.background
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.smartfinance.planner.domain.backup.ImportMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    navController: NavController,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showCsvModeDialog by remember { mutableStateOf(false) }
    var showImportModeDialog by remember { mutableStateOf(false) }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    /**
     * Shared SAF export runner enforcing all 5 rules for every export launcher:
     *  1. uri == null (cancel) -> no-op, no message.
     *  2. Routes reporting through ViewModel reportExportSuccess/reportExportError (encapsulated state).
     *  3. BOTH content generation and openOutputStream+write run inside withContext(Dispatchers.IO), UTF-8 explicit.
     *  4. Any failure (generator Failure, stream null, write IOException) -> NO false success; surface real error;
     *     best-effort delete the partial/empty destination SAF file on Dispatchers.IO.
     *  5. importLauncher/dialogs untouched.
     */
    suspend fun runExport(
        uri: android.net.Uri,
        generate: suspend () -> com.smartfinance.planner.core.Result<String>,
        onSuccessMessage: String
    ) {
        val res = withContext(Dispatchers.IO) {
            try {
                val generated = generate()
                if (generated is com.smartfinance.planner.core.Result.Failure) {
                    return@withContext com.smartfinance.planner.core.Result.Failure(generated.error)
                }
                val text = (generated as com.smartfinance.planner.core.Result.Success).value
                val out = context.contentResolver.openOutputStream(uri)
                if (out == null) {
                    return@withContext com.smartfinance.planner.core.Result.Failure("Export failed: could not open output stream")
                }
                out.use { it.write(text.toByteArray(Charsets.UTF_8)) }
                com.smartfinance.planner.core.Result.Success(onSuccessMessage)
            } catch (e: Exception) {
                com.smartfinance.planner.core.Result.Failure("Export failed: ${e.message}")
            }
        }
        if (res is com.smartfinance.planner.core.Result.Success) {
            viewModel.reportExportSuccess(res.value)
        } else {
            val err = (res as com.smartfinance.planner.core.Result.Failure).error
            // best-effort cleanup of partial/empty destination SAF file (never mask original error)
            withContext(Dispatchers.IO) {
                runCatching { android.provider.DocumentsContract.deleteDocument(context.contentResolver, uri) }
            }
            viewModel.reportExportError(err)
        }
    }

    val jsonExportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) scope.launch {
            runExport(
                uri = uri,
                generate = { viewModel.generateJsonBackup() },
                onSuccessMessage = "Exported JSON backup"
            )
        }
    }
    val reqCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            runExport(
                uri = uri,
                generate = { viewModel.generateRequirementsCsv() },
                onSuccessMessage = "Exported Requirements CSV"
            )
        }
    }
    val txCsvLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) scope.launch {
            runExport(
                uri = uri,
                generate = { viewModel.generateTransactionsCsv() },
                onSuccessMessage = "Exported Transactions CSV"
            )
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) scope.launch {
            val text = withContext(Dispatchers.IO) {
                runCatching { context.contentResolver.openInputStream(uri)?.use { it.readBytes().toString(Charsets.UTF_8) } }.getOrNull()
            }
            if (text != null) {
                pendingImportJson = text
                showImportModeDialog = true
            } else {
                viewModel.errorMessage = "Could not read file"
            }
        }
    }

    fun exportJson() = jsonExportLauncher.launch("smartfinance_backup.json")
    fun exportRequirementsCsv() = reqCsvLauncher.launch("smartfinance_requirements.csv")
    fun exportTransactionsCsv() = txCsvLauncher.launch("smartfinance_transactions.csv")

    LaunchedEffect(viewModel.statusMessage, viewModel.errorMessage) {
        viewModel.statusMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Short)
            viewModel.clearMessages()
        }
        viewModel.errorMessage?.let {
            snackbarHostState.showSnackbar(it, duration = SnackbarDuration.Long)
            viewModel.clearMessages()
        }
    }

    SmartFinanceTheme(darkTheme = viewModel.isDarkTheme) {
    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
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
                    valueColor = androidx.compose.material3.MaterialTheme.colorScheme.secondary
                ) {}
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
                SettingsActionRow("📤 Export JSON", icon = Icons.Filled.FileDownload) { exportJson() }
                SettingsActionRow("📊 Export CSV", icon = Icons.Filled.FileDownload) { showCsvModeDialog = true }
                SettingsActionRow("📥 Import JSON", icon = Icons.Filled.Upload) { importLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) }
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

            // Updates Section
            SettingsSection("Updates") {
                if (viewModel.isCheckingUpdate) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = "Checking for updates…", fontSize = 14.sp)
                    }
                } else {
                    SettingsActionRow("Check for Updates", icon = Icons.Filled.Refresh) {
                        viewModel.checkForUpdates()
                    }
                }
                viewModel.updateMessage?.let { msg ->
                    Text(
                        text = msg,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        color = if (viewModel.updateAvailableVersion != null)
                            androidx.compose.material3.MaterialTheme.colorScheme.primary
                        else androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (viewModel.updateAvailableVersion != null) {
                    SettingsActionRow("Download & Install Update", icon = Icons.Filled.FileDownload) {
                        viewModel.downloadAndInstallUpdate()
                    }
                }
                if (viewModel.isInstallingUpdate) {
                    Text(
                        text = "Downloading & verifying…",
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        color = androidx.compose.material3.MaterialTheme.colorScheme.secondary
                    )
                }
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

            // CSV export mode dialog
            if (showCsvModeDialog) {
                AlertDialog(
                    onDismissRequest = { showCsvModeDialog = false },
                    title = { Text("Export CSV") },
                    text = { Text("Choose which dataset to export:") },
                    confirmButton = {
                        TextButton(onClick = {
                            showCsvModeDialog = false
                            exportRequirementsCsv()
                        }) { Text("Requirements CSV") }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showCsvModeDialog = false
                            exportTransactionsCsv()
                        }) { Text("Transactions CSV") }
                    }
                )
            }

            // Import mode dialog (Replace vs Merge)
            if (showImportModeDialog) {
                AlertDialog(
                    onDismissRequest = { showImportModeDialog = false },
                    title = { Text("Import JSON — choose mode") },
                    text = {
                        Text(
                            "REPLACE: clears all local data and restores this backup (lossless).\n" +
                            "MERGE: keeps existing local data; inserts imported rows with new IDs and remaps links; does not overwrite the existing balance."
                        )
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            showImportModeDialog = false
                            pendingImportJson?.let { text ->
                                scope.launch { viewModel.importJson(text, ImportMode.REPLACE) }
                            }
                        }) { Text("Replace") }
                    },
                    dismissButton = {
                        TextButton(onClick = {
                            showImportModeDialog = false
                            pendingImportJson?.let { text ->
                                scope.launch { viewModel.importJson(text, ImportMode.MERGE) }
                            }
                        }) { Text("Merge") }
                    }
                )
            }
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
    action: @Composable () -> Unit = {}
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
            action()
        }
    }
}

@Composable
fun SettingsActionRow(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, destructive: Boolean = false, action: () -> Unit) {
    val color = if (destructive) androidx.compose.material3.MaterialTheme.colorScheme.error else androidx.compose.material3.MaterialTheme.colorScheme.onSurface
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { action() }
            .padding(16.dp)
            .background(androidx.compose.material3.MaterialTheme.colorScheme.surface)
    ) {
        icon?.let { androidx.compose.material3.Icon(it, contentDescription = "", tint = color) }
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = label, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = color)
    }
}