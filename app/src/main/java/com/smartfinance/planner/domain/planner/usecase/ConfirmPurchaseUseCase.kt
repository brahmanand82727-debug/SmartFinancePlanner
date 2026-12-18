package com.smartfinance.planner.domain.planner.usecase

import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItem
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.data.local.entity.TransactionType
import javax.inject.Inject
import javax.inject.Singleton

data class SelectedItemQty(
    val requirementId: Long,
    val plannedQuantity: Int,
    val actualQuantity: Int,
    val unitPrice: Int
)

@Singleton
class ConfirmPurchaseUseCase @Inject constructor(
    private val requirementRepo: RequirementRepository,
    private val balanceRepo: BalanceRepository
) {

    suspend fun execute(planStrategy: PlanStrategy, selectedItems: List<SelectedItemQty>): Result<Unit> {
        return try {
            val totalActualCost = selectedItems.sumOf { it.actualQuantity * it.unitPrice }

            val currentBal = balanceRepo.getBalance().currentAmount / 100 // paise to rupees

            if (totalActualCost > currentBal) {
                return Result.Failure("Total exceeds available balance of ${currentBal}₹")
            }

            val now = System.currentTimeMillis()

            for (item in selectedItems) {
                if (item.actualQuantity <= 0) continue

                val reqId = item.requirementId
                val qty = item.actualQuantity
                val unitPrice = item.unitPrice
                val actualAmount = (qty * unitPrice.toLong()) * 100 // rupees to paise

                // Increment purchased units
                requirementRepo.incrementPurchasedUnits(reqId, qty)

                // Fetch updated requirement
                val updatedReq = requirementRepo.getById(reqId)
                    ?: return Result.Failure("Requirement $reqId not found after increment")

                // Determine new status
                val newStatus = if (updatedReq.purchasedUnits >= updatedReq.quantity)
                    RequirementStatus.PURCHASED else RequirementStatus.PLANNED

                // Update requirement status
                requirementRepo.update(
                    Requirement(
                        id = reqId,
                        name = updatedReq.name,
                        expectedPrice = updatedReq.expectedPrice,
                        quantity = updatedReq.quantity,
                        purchasedUnits = updatedReq.purchasedUnits,
                        category = updatedReq.category,
                        priority = updatedReq.priority,
                        needWant = updatedReq.needWant,
                        desiredDate = updatedReq.desiredDate,
                        notes = updatedReq.notes,
                        status = newStatus,
                        createdAt = updatedReq.createdAt,
                        updatedAt = now
                    )
                )

                // Create EXPENSE transaction
                val expense = Transaction(
                    type = TransactionType.EXPENSE,
                    amount = actualAmount,
                    category = "Purchase",
                    description = "Purchase: ${updatedReq.name} × ${qty}",
                    date = now,
                    linkedRequirementId = reqId
                )
                balanceRepo.addTransaction(expense)
            }

            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Unknown error during purchase confirmation")
        }
    }
}