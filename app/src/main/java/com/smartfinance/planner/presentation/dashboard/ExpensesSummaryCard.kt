package com.smartfinance.planner.presentation.dashboard

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.smartfinance.planner.presentation.expense.ExpenseSummary

/**
 * Dashboard summary card for Expenses.
 * Shows this week / this month / this year spend totals and a clear action to
 * open the full Expense Tracker (or add a new expense).
 *
 * Mirrors the KhatabookDashboardCard pattern so both summary cards look alike.
 */
@Composable
fun ExpensesSummaryCard(
    summary: ExpenseSummary,
    onViewAll: () -> Unit,
    onAddExpense: () -> Unit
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
                text = "Expenses Summary",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            PeriodLine("This Week", summary.weekly.total, summary.weekly.count)
            PeriodLine("This Month", summary.monthly.total, summary.monthly.count)
            PeriodLine("This Year", summary.yearly.total, summary.yearly.count)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onViewAll) { Text("View All") }
                TextButton(onClick = onAddExpense) { Text("+ Add Expense") }
            }
        }
    }
}

@Composable
private fun PeriodLine(label: String, totalPaise: Long, count: Int) {
    val amount = totalPaise / 100
    Text(
        text = "$label: ₹$amount" + if (count > 0) " · $count entries" else "",
        style = MaterialTheme.typography.bodyMedium
    )
}
