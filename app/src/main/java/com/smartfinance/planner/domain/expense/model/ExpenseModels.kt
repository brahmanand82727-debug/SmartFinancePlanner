package com.smartfinance.planner.domain.expense.model

import java.util.Calendar
import java.util.Locale

data class ExpenseEntry(
    val id: Long = 0,
    val amount: Long,
    val category: String,
    val note: String = "",
    val timestamp: Long = 0
) {
    val calendar: Calendar get() = Calendar.getInstance(Locale.US).apply { timeInMillis = timestamp }
}

/** A period bucket (Week / Month / Year) with its summed spend. */
data class ExpensePeriodSummary(
    val label: String,
    val total: Long,
    val count: Int
)

/** Daily rollup for a chart/list, ordered chronologically. */
data class ExpenseDayTotal(
    val dayMillis: Long,
    val total: Long,
    val count: Int
)
