package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.data.model.toEntity
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BalanceRepositoryImpl @Inject constructor(
    private val balanceDao: BalanceDao,
    private val transactionDao: TransactionDao
) : BalanceRepository {

    override fun observeBalance(): Flow<Balance> {
        // Mode-aware: in LEDGER mode any inserted/updated/deleted transaction must
        // immediately emit the recomputed ledger balance (never stale). In SIMPLE mode
        // emit the stored balance row currentAmount only.
        val rowFlow = balanceDao.observeBalance()
        val txnFlow = transactionDao.observeAllTransactions()
        return kotlinx.coroutines.flow.combine(rowFlow, txnFlow) { row, txns ->
            val useLedger = row?.useTransactionLedger ?: true
            val lastUpdated = row?.lastUpdated ?: 0L
            if (useLedger) {
                // Recompute from the transaction entities directly (equivalent to the
                // computeLedgerBalance SQL: +INCOME - EXPENSE + ADJUSTMENT). ADJUSTMENT
                // entries already store the signed delta (e.g. -amountPaise).
                val ledger = txns.sumOf { t ->
                    when (t.type) {
                        TransactionType.INCOME -> t.amount
                        TransactionType.EXPENSE -> -t.amount
                        TransactionType.ADJUSTMENT -> t.amount
                    }
                }
                Balance(ledger, lastUpdated, true)
            } else {
                Balance(row?.currentAmount ?: 0L, lastUpdated, false)
            }
        }
    }

    override suspend fun getBalance(): Balance {
        val row = balanceDao.getBalance()
        val mode = row?.useTransactionLedger ?: true
        val lastUpdated = row?.lastUpdated ?: 0L
        return if (mode) {
            // LEDGER mode: derived, cached balance = ledger sum (never stale).
            Balance(balanceDao.computeLedgerBalance(), lastUpdated, true)
        } else {
            // SIMPLE mode: manual currentAmount field; transactions do not affect it.
            Balance(row?.currentAmount ?: 0L, lastUpdated, false)
        }
    }

    override suspend fun setBalance(amount: Long, mode: BalanceMode) {
        val now = System.currentTimeMillis()
        val entity = BalanceEntity(1, amount, now, mode == BalanceMode.LEDGER)
        balanceDao.upsertBalance(entity)
    }

    override suspend fun addTransaction(transaction: Transaction) {
        val entity = transaction.toEntity()
        transactionDao.insertTransaction(entity)
    }

    override suspend fun computeLedgerBalance(): Long = balanceDao.computeLedgerBalance()

    override suspend fun deductSimpleMode(
        amountPaise: Long,
        category: String,
        description: String?,
        requirementId: Long?
    ): BalanceRepository.DeductResult {
        val row = balanceDao.getBalance() ?: return BalanceRepository.DeductResult.INSUFFICIENT_FUNDS
        if (row.useTransactionLedger) return BalanceRepository.DeductResult.LEDGER_MODE
        val newAmount = row.currentAmount - amountPaise
        if (newAmount < 0L) return BalanceRepository.DeductResult.INSUFFICIENT_FUNDS
        val now = System.currentTimeMillis()
        balanceDao.updateBalance(row.copy(currentAmount = newAmount, lastUpdated = now))
        transactionDao.insertTransaction(
            TransactionEntity(
                type = TransactionType.ADJUSTMENT,
                amount = -amountPaise,
                category = category,
                description = description,
                date = now,
                linkedRequirementId = requirementId,
                createdAt = now
            )
        )
        return BalanceRepository.DeductResult.SUCCESS
    }

    override fun observeAllTransactions(): Flow<List<Transaction>> = transactionDao.observeAllTransactions()
        .map { it.map { it.toDomain() } }

    override fun observeTransactionsInRange(start: Long, end: Long): Flow<List<Transaction>> = transactionDao.observeTransactionsInRange(start, end)
        .map { it.map { it.toDomain() } }
}