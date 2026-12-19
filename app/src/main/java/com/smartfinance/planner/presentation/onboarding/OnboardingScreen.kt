package com.smartfinance.planner.presentation.onboarding
import androidx.lifecycle.viewModelScope

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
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
import androidx.compose.material3.Text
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.CheckCircle
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import com.smartfinance.planner.presentation.common.navigation.AppRoute
import kotlinx.coroutines.launch
import com.smartfinance.planner.presentation.common.composables.PrimaryButton
import com.smartfinance.planner.presentation.common.theme.SmartFinanceTheme

@Composable
fun OnboardingScreen(
    navController: NavController,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    var balanceText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Logo / Title
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Finance", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary, modifier = Modifier.size(64.dp))
            Text(text = "Smart Finance", fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text(text = "Purchase Planner", fontSize = 18.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "Plan what you can afford today", fontSize = 14.sp, color = androidx.compose.material3.MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // Opening Balance Input
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = androidx.compose.material3.CardDefaults.cardElevation(defaultElevation = 4.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                Text("Set Your Opening Balance", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                androidx.compose.foundation.layout.Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = balanceText,
                    onValueChange = {
                        balanceText = it
                        viewModel.updateOpeningBalance(it)
                    },
                    label = { Text("Opening Balance (₹)") },
                    leadingIcon = { Icon(Icons.Default.CurrencyRupee, contentDescription = "Rupees") },
                    singleLine = true,
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Privacy Features
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = androidx.compose.material3.CardDefaults.cardColors(
                containerColor = androidx.compose.material3.MaterialTheme.colorScheme.surfaceContainerHighest
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                PrivacyRow(icon = Icons.Default.Lock, text = "Your data stays on this phone")
                PrivacyRow(icon = Icons.Default.FileDownload, text = "Export / Import anytime")
                PrivacyRow(icon = Icons.Default.CheckCircle, text = "No login required")
                PrivacyRow(icon = Icons.Default.CheckCircle, text = "INR (₹) only")
            }
        }

        // Continue Button
        PrimaryButton(
            "Get Started",
            onClick = {
                viewModel.viewModelScope.launch {
                    val result = viewModel.completeOnboarding()
                    if (result is com.smartfinance.planner.core.Result.Success) {
                        navController.navigate(AppRoute.Dashboard.toString()) {
                            popUpTo(navController.graph.findStartDestination().id) { inclusive = true }
                        }
                    }
                }
            },
            enabled = balanceText.isNotBlank() && balanceText.toDoubleOrNull() != null
        )
    }
}

@Composable
fun PrivacyRow(icon: androidx.compose.ui.graphics.vector.ImageVector, text: String) {
    Row(
        modifier = Modifier.padding(vertical = 4.dp).fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = "", tint = androidx.compose.material3.MaterialTheme.colorScheme.primary)
        androidx.compose.foundation.layout.Spacer(modifier = Modifier.width(12.dp))
        Text(text = text, fontSize = 14.sp)
    }
}