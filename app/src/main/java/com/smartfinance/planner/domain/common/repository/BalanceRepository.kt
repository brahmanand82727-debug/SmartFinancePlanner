package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import kotlinx.coroutines.flow.Flow

interface BalanceRepository {
    fun observeBalance(): Flow<Balance>
    suspend fun getBalance(): Balance
    suspend fun setBalance(amount: Long, mode: BalanceMode)
    suspend fun addTransaction(transaction: Transaction)
    suspend fun computeLedgerBalance(): Long

    /**
     * Deducts [amountPaise] from the stored balance in SIMPLE mode (decrement the
     * balance row exactly once, in Long paise) and records an ADJUSTMENT ledger entry
     * so the audit trail stays complete. In LEDGER mode the row is derived and must
     * not be decremented; the caller inserts the EXPENSE transaction instead.
     * Intended to be called inside an atomic transaction.
     */
    suspend fun deductSimpleMode(
        amountPaise: Long,
        category: String,
        description: String?,
        requirementId: Long?
    ): DeductResult

    fun observeAllTransactions(): Flow<List<Transaction>>
    fun observeTransactionsInRange(start: Long, end: Long): Flow<List<Transaction>>

    /** Outcome of a SIMPLE-mode balance deduction. */
    enum class DeductResult { SUCCESS, LEDGER_MODE, INSUFFICIENT_FUNDS }
}