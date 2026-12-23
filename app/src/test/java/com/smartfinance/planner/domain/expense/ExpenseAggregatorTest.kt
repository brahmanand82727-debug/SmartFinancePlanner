package com.smartfinance.planner.domain.expense

import com.smartfinance.planner.domain.expense.model.ExpenseAggregator
import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.expense.model.ExpensePeriod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class ExpenseAggregatorTest {

    private fun at(year: Int, month: Int, day: Int, hour: Int = 12): Long {
        val c = Calendar.getInstance(Locale.US)
        c.clear()
        c.set(year, month - 1, day, hour, 0, 0)
        c.set(Calendar.MILLISECOND, 0)
        return c.timeInMillis
    }

    private fun entry(amount: Long, ts: Long, category: String = "food") =
        ExpenseEntry(id = 0, amount = amount, category = category, timestamp = ts)

    @Test
    fun `monthly bounds are first of month to first of next month`() {
        val now = at(2026, 3, 15, 10)
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.MONTH, now)
        assertEquals(at(2026, 3, 1, 0), start)
        assertEquals(at(2026, 4, 1, 0), end)
    }

    @Test
    fun `yearly bounds are Jan 1 to Jan 1 next year`() {
        val now = at(2026, 7, 4, 10)
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.YEAR, now)
        assertEquals(at(2026, 1, 1, 0), start)
        assertEquals(at(2027, 1, 1, 0), end)
    }

    @Test
    fun `weekly bounds are Monday-start half-open`() {
        // 2026-03-15 is a Sunday; Monday is 2026-03-09.
        val now = at(2026, 3, 15, 23)
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.WEEK, now)
        assertEquals(at(2026, 3, 9, 0), start)
        assertEquals(at(2026, 3, 16, 0), end)
        // Entry exactly at end (next Monday) is excluded.
        assertTrue(at(2026, 3, 16, 0) >= end)
    }

    @Test
    fun `monthly aggregation sums entries in range and counts them`() {
        val entries = listOf(
            entry(100, at(2026, 3, 5)),
            entry(250, at(2026, 3, 20)),
            entry(999, at(2026, 2, 28)), // previous month
            entry(1, at(2026, 4, 1))     // next month boundary
        )
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.MONTH, at(2026, 3, 15, 12))
        val s = ExpenseAggregator.summarize(entries, start, end, "This Month")
        assertEquals(350L, s.total)
        assertEquals(2, s.count)
    }

    @Test
    fun `yearly aggregation includes only the current calendar year`() {
        val entries = listOf(
            entry(1000, at(2026, 12, 31)),
            entry(500, at(2025, 12, 31)), // prior year
            entry(250, at(2026, 6, 1))
        )
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.YEAR, at(2026, 8, 1, 12))
        val s = ExpenseAggregator.summarize(entries, start, end, "This Year")
        assertEquals(1250L, s.total)
        assertEquals(2, s.count)
    }

    @Test
    fun `weekly aggregation only includes the current week`() {
        val entries = listOf(
            entry(300, at(2026, 3, 10)), // this week (Mon 9th)
            entry(700, at(2026, 3, 20))  // next week
        )
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.WEEK, at(2026, 3, 15, 12))
        val s = ExpenseAggregator.summarize(entries, start, end, "This Week")
        assertEquals(300L, s.total)
        assertEquals(1, s.count)
    }

    @Test
    fun `daily totals bucket by calendar day ascending`() {
        val entries = listOf(
            entry(100, at(2026, 3, 10, 8)),
            entry(50, at(2026, 3, 10, 20)),
            entry(200, at(2026, 3, 11, 5))
        )
        val (start, end) = ExpenseAggregator.periodBounds(ExpensePeriod.MONTH, at(2026, 3, 15, 12))
        val days = ExpenseAggregator.dailyTotals(entries, start, end)
        assertEquals(2, days.size)
        assertEquals(at(2026, 3, 10, 0), days[0].dayMillis)
        assertEquals(150L, days[0].total)
        assertEquals(2, days[0].count)
        assertEquals(200L, days[1].total)
    }

    @Test
    fun `category filter is case insensitive`() {
        val entries = listOf(
            entry(100, at(2026, 3, 5), "Food"),
            entry(200, at(2026, 3, 6), "Transport")
        )
        val filtered = ExpenseAggregator.filterByCategory(entries, "food")
        assertEquals(1, filtered.size)
        assertEquals(100L, filtered[0].amount)
        // null/blank returns everything
        assertEquals(2, ExpenseAggregator.filterByCategory(entries, null).size)
    }
}
