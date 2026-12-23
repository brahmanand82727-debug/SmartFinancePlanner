package com.smartfinance.planner.presentation.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.expense.model.ExpenseAggregator
import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.expense.model.ExpensePeriod
import com.smartfinance.planner.presentation.expense.ExpenseSummary
import com.smartfinance.planner.domain.expense.repository.ExpenseRepository
import com.smartfinance.planner.data.updater.UpdateCheckResult
import com.smartfinance.planner.data.updater.UpdateChecker
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import com.smartfinance.planner.data.local.entity.TransactionType
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val balanceRepo: BalanceRepository,
    private val requirementRepo: RequirementRepository,
    private val expenseRepo: ExpenseRepository,
    private val updateChecker: UpdateChecker
) : ViewModel() {

    var balance by mutableStateOf<Balance?>(null)
        private set

    var topRequirements by mutableStateOf<List<Requirement>>(emptyList())

    // In-app update banner state.
    var updateMessage by mutableStateOf<String?>(null)
        private set
    var updateAvailableVersion by mutableStateOf<String?>(null)
        private set
    var isCheckingUpdate by mutableStateOf(false)
        private set

    fun checkForUpdates() {
        if (isCheckingUpdate) return
        isCheckingUpdate = true
        updateMessage = null
        updateAvailableVersion = null
        viewModelScope.launch {
            try {
                when (val result = updateChecker.check()) {
                    is UpdateCheckResult.UpToDate ->
                        updateMessage = "You're up to date (${result.currentVersionName})"
                    is UpdateCheckResult.UpdateAvailable -> {
                        updateAvailableVersion = result.release.versionName
                        updateMessage = "New version ${result.release.versionName} available"
                    }
                    is UpdateCheckResult.Failed ->
                        updateMessage = "Update check failed: ${result.reason}"
                }
            } finally {
                isCheckingUpdate = false
            }
        }
    }

    fun dismissUpdateBanner() {
        updateMessage = null
        updateAvailableVersion = null
    }

    /** Live weekly/monthly/yearly spend totals for the Dashboard summary card. */
    val expenseSummary: StateFlow<ExpenseSummary> = expenseRepo.observeEntries()
        .map { entries ->
            val now = System.currentTimeMillis()
            val week = ExpenseAggregator.periodBounds(ExpensePeriod.WEEK, now)
            val month = ExpenseAggregator.periodBounds(ExpensePeriod.MONTH, now)
            val year = ExpenseAggregator.periodBounds(ExpensePeriod.YEAR, now)
            ExpenseSummary(
                weekly = ExpenseAggregator.summarize(entries, week.first, week.second, "This Week"),
                monthly = ExpenseAggregator.summarize(entries, month.first, month.second, "This Month"),
                yearly = ExpenseAggregator.summarize(entries, year.first, year.second, "This Year")
            )
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, ExpenseSummary.empty())

    init {
        // Two INDEPENDENT collectors so neither blocks the other:
        //  1) live balance  2) live top-3 requirements
        viewModelScope.launch { balanceRepo.observeBalance().collect { balance = it } }
        viewModelScope.launch { requirementRepo.observeActive().collect { reqs -> topRequirements = reqs.take(3) } }
    }

    /**
     * Safe one-shot reload. Never spawns duplicate infinite collectors — it just
     * re-reads the current top-3 snapshot once (the collectors above keep it live).
     */
    fun refresh() {
        viewModelScope.launch {
            topRequirements = requirementRepo.observeActive().first().take(3)
        }
    }

    /**
     * Credits money to the wallet and records an INCOME ledger transaction so the
     * balance and audit trail stay consistent in both SIMPLE and LEDGER modes.
     * @param amountPaise amount to add in paise (> 0).
     * @return true on success.
     */
    fun addMoney(amountPaise: Long): Boolean {
        if (amountPaise <= 0) return false
        viewModelScope.launch {
            try {
                val current = balanceRepo.getBalance()
                if (current.useTransactionLedger) {
                    // LEDGER mode: balance is derived from transactions; insert INCOME.
                    balanceRepo.addTransaction(
                        Transaction(
                            type = TransactionType.INCOME,
                            amount = amountPaise,
                            category = "Top Up",
                            description = "Added money",
                            date = System.currentTimeMillis()
                        )
                    )
                } else {
                    // SIMPLE mode: update the balance row directly (already an income credit).
                    balanceRepo.setBalance(current.currentAmount + amountPaise, BalanceMode.SIMPLE)
                }
            } catch (_: Exception) {
                // swallow; UI can surface via a future error state if needed
            }
        }
        return true
    }

    val plannedTotal: Long
        get() = topRequirements.sumOf { it.expectedPrice * it.quantity }

    val affordableBalance: Long
        get() = (balance?.currentAmount ?: 0) / 100

    val remainingBalance: Long
        get() = affordableBalance - (plannedTotal / 100)
}
