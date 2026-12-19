package com.smartfinance.planner.domain.planner.usecase

import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.data.local.entity.TransactionType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ConfirmPurchaseUseCase @Inject constructor(
    private val requirementRepo: RequirementRepository,
    private val balanceRepo: BalanceRepository,
    private val transactionRunner: TransactionRunner
) {

    /**
     * Thrown inside [TransactionRunner.inTransaction] so Room rolls back all writes
     * performed by the block (returning a Result.Failure would COMMIT them). Caught
     * outside the block and converted back to the original failure.
     */
    private class ConfirmationAbortException(val failure: Result.Failure) : RuntimeException(failure.error)

    private fun paise(rupees: Long, paise: Long): String =
        "₹${rupees}.${paise.toString().padStart(2, '0')}"

    suspend fun execute(planStrategy: PlanStrategy, selectedItems: List<SelectedItemQty>): Result<Unit> {
        return try {
            // --- Validation (exact Long paise arithmetic; no floating point for money) ---
            if (selectedItems.isEmpty()) return Result.Failure("No items selected")

            val itemsWithQty = selectedItems.filter { it.actualQuantity > 0 }
            if (itemsWithQty.size != selectedItems.size) {
                return Result.Failure("Actual quantity must be greater than 0 for every selected item")
            }

            // Total cost in paise = sum(qty * unitPrice(rupees) * 100). No rounding loss.
            val totalCostPaise = selectedItems.sumOf { it.actualQuantity.toLong() * it.unitPrice.toLong() * 100L }

            // Mode-aware reconciled balance in paise (LEDGER = ledger sum; SIMPLE = stored row).
            val currentBalPaise = balanceRepo.getBalance().currentAmount
            if (totalCostPaise > currentBalPaise) {
                return Result.Failure(
                    "Total exceeds available balance of ${paise(currentBalPaise / 100, currentBalPaise % 100)}"
                )
            }

            // --- Atomic confirmation: balance + ledger + requirement updates in one transaction ---
            // Any mid-transaction failure throws ConfirmationAbortException so Room genuinely
            // rolls back all prior writes; it is caught outside the block and returned as the failure.
            val outcome = try {
                transactionRunner.inTransaction {
                    for (item in itemsWithQty) {
                        val reqId = item.requirementId
                        val qty = item.actualQuantity
                        val unitPriceRupees = item.unitPrice
                        val actualAmountPaise = qty.toLong() * unitPriceRupees.toLong() * 100L // paise

                        // Verify remaining quantity before confirming.
                        val remainingBefore = requirementRepo.getRemainingQuantity(reqId)
                        if (remainingBefore < qty) {
                            throw ConfirmationAbortException(
                                Result.Failure(
                                    "Insufficient remaining quantity for requirement $reqId (remaining=$remainingBefore, requested=$qty)"
                                )
                            )
                        }

                        // Increment purchased units (atomic SQL), then fetch the updated requirement.
                        requirementRepo.incrementPurchasedUnits(reqId, qty)
                        val updatedReq = requirementRepo.getById(reqId)
                            ?: throw ConfirmationAbortException(Result.Failure("Requirement $reqId not found after increment"))

                        // Partial -> PLANNED (per PRD §FR-CONF-03: partial stays PLANNED, quantity unchanged).
                        // Full -> PURCHASED. (No PARTIAL status exists in PRD/enum.)
                        val newStatus = if (updatedReq.purchasedUnits >= updatedReq.quantity)
                            RequirementStatus.PURCHASED else RequirementStatus.PLANNED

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
                                updatedAt = System.currentTimeMillis()
                            )
                        )

                        val expense = Transaction(
                            type = TransactionType.EXPENSE,
                            amount = actualAmountPaise,
                            category = "Purchase",
                            description = "Purchase: ${updatedReq.name} × $qty",
                            date = System.currentTimeMillis(),
                            linkedRequirementId = reqId
                        )

                        // Single deduction per mode, inside the same transaction.
                        when (balanceRepo.deductSimpleMode(actualAmountPaise, "Purchase", expense.description, reqId)) {
                            BalanceRepository.DeductResult.SUCCESS -> { /* balance row + ADJUSTMENT written */ }
                            BalanceRepository.DeductResult.LEDGER_MODE -> balanceRepo.addTransaction(expense)
                            BalanceRepository.DeductResult.INSUFFICIENT_FUNDS ->
                                throw ConfirmationAbortException(Result.Failure("Insufficient balance for requirement $reqId"))
                        }
                    }
                    Result.Success(Unit)
                }
            } catch (e: ConfirmationAbortException) {
                return e.failure
            }
            outcome
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Unknown error during purchase confirmation")
        }
    }
}