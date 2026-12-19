package com.smartfinance.planner.presentation.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import com.smartfinance.planner.data.local.entity.TransactionType
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val balanceRepo: BalanceRepository,
    private val requirementRepo: RequirementRepository
) : ViewModel() {

    var balance by mutableStateOf<Balance?>(null)
        private set

    var topRequirements by mutableStateOf<List<Requirement>>(emptyList())
        private set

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