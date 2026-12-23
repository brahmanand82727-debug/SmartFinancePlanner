package com.smartfinance.planner.presentation.expense

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.domain.expense.model.ExpenseAggregator
import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.expense.model.ExpensePeriod
import com.smartfinance.planner.domain.expense.model.ExpensePeriodSummary
import com.smartfinance.planner.domain.expense.repository.ExpenseRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExpenseSummary(
    val weekly: ExpensePeriodSummary,
    val monthly: ExpensePeriodSummary,
    val yearly: ExpensePeriodSummary
) {
    companion object {
        fun empty() = ExpenseSummary(
            ExpensePeriodSummary("This Week", 0, 0),
            ExpensePeriodSummary("This Month", 0, 0),
            ExpensePeriodSummary("This Year", 0, 0)
        )
    }
}

data class CategoryTotal(
    val category: String,
    val total: Long,
    val count: Int
)

@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repo: ExpenseRepository
) : ViewModel() {

    private val allEntries: StateFlow<List<ExpenseEntry>> = repo.observeEntries()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val periodFlow = MutableStateFlow(ExpensePeriod.MONTH)
    private val categoryFlow = MutableStateFlow<String?>(null)

    var currentPeriod by mutableStateOf(ExpensePeriod.MONTH)
        private set

    var selectedCategory by mutableStateOf<String?>(null)
        private set

    fun setPeriod(period: ExpensePeriod) {
        currentPeriod = period
        periodFlow.value = period
    }

    fun setCategory(category: String?) {
        selectedCategory = category
        categoryFlow.value = category
    }

    val categories: StateFlow<List<String>> = allEntries
        .map { list -> list.map { it.category }.distinct().sorted() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Weekly / Monthly / Yearly summary cards (independent of the filter). */
    val summary: StateFlow<ExpenseSummary> = allEntries.map { list ->
        val now = System.currentTimeMillis()
        val week = ExpenseAggregator.periodBounds(ExpensePeriod.WEEK, now)
        val month = ExpenseAggregator.periodBounds(ExpensePeriod.MONTH, now)
        val year = ExpenseAggregator.periodBounds(ExpensePeriod.YEAR, now)
        ExpenseSummary(
            weekly = ExpenseAggregator.summarize(list, week.first, week.second, "This Week"),
            monthly = ExpenseAggregator.summarize(list, month.first, month.second, "This Month"),
            yearly = ExpenseAggregator.summarize(list, year.first, year.second, "This Year")
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ExpenseSummary.empty())

    /** Unified dashboard entries list, filtered by selected period + category, newest first. */
    val entries: StateFlow<List<ExpenseEntry>> = combine(allEntries, periodFlow, categoryFlow) { list, period, category ->
        val now = System.currentTimeMillis()
        val (start, end) = ExpenseAggregator.periodBounds(period, now)
        val inRange = list.filter { it.timestamp >= start && it.timestamp < end }
        ExpenseAggregator.filterByCategory(inRange, category)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    /** Per-category breakdown within the current period (for a filter chips row). */
    val categoryTotals: StateFlow<List<CategoryTotal>> = allEntries.map { list ->
        val now = System.currentTimeMillis()
        val (start, end) = ExpenseAggregator.periodBounds(currentPeriod, now)
        val inRange = list.filter { it.timestamp >= start && it.timestamp < end }
        inRange.groupingBy { it.category }
            .eachCount()
            .map { (cat, count) ->
                CategoryTotal(cat, inRange.filter { it.category == cat }.sumOf { it.amount }, count)
            }
            .sortedByDescending { it.total }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ---- CRUD ----
    suspend fun addEntry(amount: Long, category: String, note: String): Long {
        require(amount > 0) { "Amount must be greater than zero" }
        require(category.isNotBlank()) { "Category cannot be empty" }
        return repo.addEntry(amount, category, note)
    }

    suspend fun updateEntry(entry: ExpenseEntry) {
        require(entry.amount > 0) { "Amount must be greater than zero" }
        require(entry.category.isNotBlank()) { "Category cannot be empty" }
        repo.updateEntry(entry)
    }

    suspend fun deleteEntry(id: Long) = repo.deleteEntry(id)
}
