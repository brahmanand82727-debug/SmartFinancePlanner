package com.smartfinance.planner.presentation.dashboard

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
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
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            balance = balanceRepo.getBalance()
            val reqs = requirementRepo.observeActive().first()
            topRequirements = reqs.take(3)
        }
    }

    fun refresh() = loadData()

    val plannedTotal: Long
        get() = topRequirements.sumOf { it.expectedPrice * it.quantity }

    val affordableBalance: Long
        get() = (balance?.currentAmount ?: 0) / 100

    val remainingBalance: Long
        get() = affordableBalance - (plannedTotal / 100)
}