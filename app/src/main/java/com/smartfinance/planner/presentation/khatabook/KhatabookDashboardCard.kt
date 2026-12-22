package com.smartfinance.planner.presentation.khatabook

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Dashboard summary card for Khatabook / Ledger.
 * Shows total receivable, total payable and the net balance across all parties.
 */
@Composable
fun KhatabookDashboardCard(
    totalReceivable: Long,
    totalPayable: Long,
    netBalance: Long,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "Khatabook Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text("Total receivable: ₹${formatAmount(totalReceivable)}", color = MaterialTheme.colorScheme.primary)
            Text("Total payable: ₹${formatAmount(totalPayable)}", color = MaterialTheme.colorScheme.error)
            Text(
                text = "Net balance: ₹${formatAmount(netBalance)}",
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Tap to open Khatabook",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}