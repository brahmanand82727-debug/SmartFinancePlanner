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
        val usableBalance = (overrideBalance ?: balance.currentAmount) / 100 // paise to rupees

        val activeReqs = requirementRepo.observePlannable().first()

        val items = activeReqs.map { req ->
            PlanItem(
                id = req.id,
                name = req.name,
                unitPrice = (req.expectedPrice / 100).toInt(), // paise to rupees
                requiredQuantity = req.quantity,
                purchasedUnits = req.purchasedUnits,
                priority = req.priority,
                needWant = req.needWant
            )
        }

        val input = PlanInput(
            usableBalance = usableBalance.toInt(),
            items = items,
            strategy = strategy
        )

        return engine.solve(input)
    }
}