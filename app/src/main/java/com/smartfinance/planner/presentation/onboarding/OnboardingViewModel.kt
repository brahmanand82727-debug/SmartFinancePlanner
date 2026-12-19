package com.smartfinance.planner.presentation.onboarding

import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.di.AppPrefs
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val balanceRepo: BalanceRepository,
    private val transactionRunner: TransactionRunner,
    private val prefs: SharedPreferences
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

            // Atomic setup: write the balance snapshot AND, in LEDGER mode, seed the
            // opening balance as an INCOME transaction so computeLedgerBalance()
            // (which sums transactions only) reflects the opening balance instead of 0.
            transactionRunner.inTransaction {
                balanceRepo.setBalance(paise, BalanceMode.LEDGER)
                if (paise > 0L) {
                    val now = System.currentTimeMillis()
                    balanceRepo.addTransaction(
                        Transaction(
                            type = TransactionType.INCOME,
                            amount = paise,
                            category = "Opening Balance",
                            description = "Initial balance",
                            date = now,
                            linkedRequirementId = null,
                            createdAt = now
                        )
                    )
                }
            }

            // Only after the DB writes succeed, mark onboarding complete so a
            // force-stop/relaunch opens Dashboard directly instead of looping.
            prefs.edit().putBoolean(AppPrefs.KEY_FIRST_LAUNCH, false).apply()
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Invalid balance")
        }
    }
}