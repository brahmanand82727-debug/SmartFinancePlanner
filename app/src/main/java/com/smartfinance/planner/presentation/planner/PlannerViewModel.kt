package com.smartfinance.planner.presentation.planner

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.planner.model.PlanOutput
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import com.smartfinance.planner.domain.planner.usecase.GeneratePlanUseCase
import com.smartfinance.planner.domain.planner.usecase.ConfirmPurchaseUseCase
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val generatePlan: GeneratePlanUseCase,
    private val confirmPurchase: ConfirmPurchaseUseCase
) : ViewModel() {

    sealed interface UiState {
        object Loading : UiState
        data class Content(val planOutput: PlanOutput) : UiState
        object Confirming : UiState
        data class Error(val message: String) : UiState
    }

    var uiState by mutableStateOf<UiState>(UiState.Loading)
        private set

    var overrideBalance: Long? = null
        private set

    /** User-entered plan budget in paise (null = use actual account balance). */
    var budgetPaise: Long? = null
        private set

    init {
        generatePlans()
    }

    fun setOverrideBalance(balance: Long?) {
        overrideBalance = balance
    }

    /** Set the plan budget (paise). null falls back to the account balance. */
    fun setBudgetPaise(budgetPaise: Long?) {
        this.budgetPaise = budgetPaise
    }

    fun generatePlans(strategy: PlanStrategy = PlanStrategy.BALANCED, budgetPaise: Long? = null) {
        viewModelScope.launch {
            uiState = UiState.Loading
            val result = generatePlan.execute(overrideBalance = budgetPaise, strategy = strategy)
            uiState = UiState.Content(result)
        }
    }

    fun generateAllThreePlans() {
        // For now, just generate balanced. The UI will call generatePlans for each strategy
        generatePlans(PlanStrategy.BALANCED)
    }

    fun confirmPurchase(planType: PlanStrategy, selectedItems: List<SelectedItemQty>) {
        viewModelScope.launch {
            uiState = UiState.Confirming
            val result = confirmPurchase.execute(planType, selectedItems)
            when (result) {
                is Result.Success -> {
                    uiState = UiState.Loading
                    generatePlans()
                }
                is Result.Failure -> uiState = UiState.Error(result.error)
            }
        }
    }

    fun dismissError() {
        if (uiState is UiState.Error) {
            uiState = UiState.Loading
            generatePlans()
        }
    }
}