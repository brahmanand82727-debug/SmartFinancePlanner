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

    fun loadTransactions() {
        viewModelScope.launch {
            if (filterStart > 0) {
                transactions = balanceRepo.observeTransactionsInRange(filterStart, filterEnd).first()
            } else {
                transactions = balanceRepo.observeAllTransactions().first()
            }
            if (filterCategory != null) {
                transactions = transactions.filter { it.category == filterCategory }
            }
            if (filterType != null) {
                val fType = filterType!!
                transactions = transactions.filter { it.type.name == fType.uppercase() }
            }
        }
    }

    fun setDateRange(start: Long, end: Long) {
        filterStart = start
        filterEnd = end
        loadTransactions()
    }

    fun setCategory(category: String?) {
        filterCategory = category
        loadTransactions()
    }

    fun setType(type: String?) {
        filterType = type
        loadTransactions()
    }

    val totalIncome: Long
        get() = transactions.filter { it.type.name == "INCOME" }.sumOf { it.amount }

    val totalExpense: Long
        get() = transactions.filter { it.type.name == "EXPENSE" }.sumOf { it.amount }

    val net: Long
        get() = totalIncome - totalExpense
}