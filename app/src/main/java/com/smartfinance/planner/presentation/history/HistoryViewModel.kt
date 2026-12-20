package com.smartfinance.planner.presentation.history

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val balanceRepo: BalanceRepository,
    private val requirementRepo: RequirementRepository
) : ViewModel() {

    var transactions by mutableStateOf<List<Transaction>>(emptyList())
        private set

    /** Unfiltered source; `transactions` is derived from it + filters (single pipeline). */
    private var allTransactions: List<Transaction> = emptyList()

    var filterStart: Long = 0
        private set

    var filterEnd: Long = System.currentTimeMillis()
        private set

    var filterCategory: String? = null
        private set

    var filterType: String? = null
        private set

    init {
        loadTransactions()
    }

    /** Re-derive the displayed list from the source + current category/type filters. */
    private fun applyFilters(source: List<Transaction>): List<Transaction> {
        var list = source
        if (filterCategory != null) {
            list = list.filter { it.category == filterCategory }
        }
        if (filterType != null) {
            val fType = filterType!!
            list = list.filter { it.type.name == fType.uppercase() }
        }
        return list
    }

    fun loadTransactions() {
        viewModelScope.launch {
            val source = if (filterStart > 0) {
                balanceRepo.observeTransactionsInRange(filterStart, filterEnd).first()
            } else {
                balanceRepo.observeAllTransactions().first()
            }
            allTransactions = source
            transactions = applyFilters(source)
        }
    }

    fun setDateRange(start: Long, end: Long) {
        filterStart = start
        filterEnd = end
        loadTransactions()
    }

    fun setCategory(category: String?) {
        filterCategory = category
        // Re-apply filters to the already-loaded source (no repo refetch needed).
        transactions = applyFilters(allTransactions)
    }

    fun setType(type: String?) {
        filterType = type
        // Re-apply filters to the already-loaded source (no repo refetch needed).
        transactions = applyFilters(allTransactions)
    }

    val totalIncome: Long
        get() = transactions.filter { it.type.name == "INCOME" }.sumOf { it.amount }

    val totalExpense: Long
        get() = transactions.filter { it.type.name == "EXPENSE" }.sumOf { it.amount }

    val net: Long
        get() = totalIncome - totalExpense
}