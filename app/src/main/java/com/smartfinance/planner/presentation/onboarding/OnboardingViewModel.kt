package com.smartfinance.planner.presentation.onboarding

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val balanceRepo: BalanceRepository
) : ViewModel() {

    var openingBalance by mutableStateOf<String>("")
        private set

    fun updateOpeningBalance(balance: String) {
        openingBalance = balance
    }

    suspend fun completeOnboarding(): Result<Unit> {
        return try {
            val amount = openingBalance.replace("[^0-9.]".toRegex(), "").toDoubleOrNull() ?: 0.0
            val paise = (amount * 100).toLong()
            balanceRepo.setBalance(paise, BalanceMode.LEDGER)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Invalid balance")
        }
    }
}