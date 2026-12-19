package com.smartfinance.planner.domain.planner.usecase

import com.smartfinance.planner.domain.planner.KnapsackEngine
import com.smartfinance.planner.domain.planner.model.PlanInput
import com.smartfinance.planner.domain.planner.model.PlanItem
import com.smartfinance.planner.domain.planner.model.PlanOutput
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.balance.model.Balance
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GeneratePlanUseCase @Inject constructor(
    private val engine: KnapsackEngine,
    private val requirementRepo: RequirementRepository,
    private val balanceRepo: BalanceRepository
) {

    suspend fun execute(overrideBalance: Long? = null, strategy: PlanStrategy = PlanStrategy.BALANCED): PlanOutput {
        val balance = balanceRepo.getBalance()
        // True, unclamped available balance in paise (SIMPLE row or LEDGER sum, per getBalance()).
        val actualBalancePaise = overrideBalance ?: balance.currentAmount
        val actualBalanceRupees = actualBalancePaise / 100

        // Paise -> rupees at the DP boundary. Integer division is safe because the
        // knapsack works in rupees. The DP is hard-clamped to the supported ₹50,000
        // ceiling (PRD §7.7) to keep DP memory bounded; see the cap note below.
        val dpBudgetRupees = actualBalanceRupees.coerceAtMost(KnapsackEngine.MAX_BUDGET_RUPEES.toLong()).toInt()

        val activeReqs = requirementRepo.observePlannable().first()

        val items = activeReqs.map { req ->
            PlanItem(
                id = req.id,
                name = req.name,
                // expectedPrice is paise; convert to rupees for the DP (floor division).
                // Items with expectedPrice<=0 are excluded by observePlannable AND re-checked
                // by KnapsackEngine (FR-PLAN-08); a 0-rupee item here would be excluded there.
                unitPrice = (req.expectedPrice / 100).toInt(),
                requiredQuantity = req.quantity,
                purchasedUnits = req.purchasedUnits,
                priority = req.priority,
                needWant = req.needWant
            )
        }

        val input = PlanInput(
            usableBalance = dpBudgetRupees,
            items = items,
            strategy = strategy
        )

        val plan = engine.solve(input)

        // Honest ceiling handling: when the real balance exceeds the ₹50,000 DP cap, run
        // DP on 50_000 but report the FULL remaining balance and surface an explicit notice.
        // (Remaining balance is not silently hidden or mis-reported.)
        return if (actualBalanceRupees > KnapsackEngine.MAX_BUDGET_RUPEES) {
            val cappedTotalCost = plan.totalCost.toLong()
            val trueRemainingBalance = (actualBalanceRupees - cappedTotalCost).toInt()
            plan.copy(
                remainingBalance = trueRemainingBalance,
                explanation = plan.explanation + "\nNote: planning was capped at the ₹${KnapsackEngine.MAX_BUDGET_RUPEES} optimizer limit because the available balance (₹$actualBalanceRupees) exceeds it; remainingBalance reflects the full available balance (₹$trueRemainingBalance)."
            )
        } else {
            plan
        }
    }
}