package com.smartfinance.planner.domain.expense.model

import java.util.Calendar
import java.util.Locale

enum class ExpensePeriod { WEEK, MONTH, YEAR }

/**
 * Pure aggregation helpers for [ExpenseEntry]. Kept free of Android/DB deps so they
 * can be unit-tested deterministically with fixed timestamps.
 */
object ExpenseAggregator {

    /** Half-open [start, end) millis bounds for the period containing [now]. */
    fun periodBounds(period: ExpensePeriod, now: Long = System.currentTimeMillis()): Pair<Long, Long> {
        val cal = Calendar.getInstance(Locale.US).apply { timeInMillis = now }
        return when (period) {
            ExpensePeriod.WEEK -> {
                // Monday-start week. Normalize to midnight, then step back to Monday.
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val dow = cal.get(Calendar.DAY_OF_WEEK) // Sunday=1 .. Saturday=7
                val daysFromMonday = (dow + 5) % 7        // Monday=2 -> 0, Sunday=1 -> 6
                cal.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_MONTH, 7)
                start to cal.timeInMillis
            }
            ExpensePeriod.MONTH -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                start to cal.timeInMillis
            }
            ExpensePeriod.YEAR -> {
                cal.set(Calendar.MONTH, Calendar.JANUARY)
                cal.set(Calendar.DAY_OF_MONTH, 1)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                val start = cal.timeInMillis
                cal.add(Calendar.YEAR, 1)
                start to cal.timeInMillis
            }
        }
    }

    /** Total spend and entry count within [start, end). */
    fun summarize(entries: List<ExpenseEntry>, startMillis: Long, endMillis: Long, label: String): ExpensePeriodSummary {
        val inRange = entries.filter { it.timestamp >= startMillis && it.timestamp < endMillis }
        return ExpensePeriodSummary(
            label = label,
            total = inRange.sumOf { it.amount },
            count = inRange.size
        )
    }

    /** Daily totals for a range, sorted ascending by day start. */
    fun dailyTotals(entries: List<ExpenseEntry>, startMillis: Long, endMillis: Long): List<ExpenseDayTotal> {
        val byDay = LinkedHashMap<Long, MutableList<ExpenseEntry>>()
        for (e in entries) {
            if (e.timestamp < startMillis || e.timestamp >= endMillis) continue
            val cal = Calendar.getInstance(Locale.US).apply { timeInMillis = e.timestamp }
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            byDay.getOrPut(cal.timeInMillis) { mutableListOf() }.add(e)
        }
        return byDay.entries
            .sortedBy { it.key }
            .map { (day, list) -> ExpenseDayTotal(day, list.sumOf { it.amount }, list.size) }
    }

    /** Filter entries by category (case-insensitive) and period bounds. */
    fun filterByCategory(entries: List<ExpenseEntry>, category: String?): List<ExpenseEntry> =
        if (category.isNullOrBlank()) entries
        else entries.filter { it.category.equals(category, ignoreCase = true) }
}
