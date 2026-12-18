package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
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

    override fun observeBalance(): Flow<Balance> = balanceDao.observeBalance()
        .map { it?.toDomain() ?: Balance(0, 0, true) }

    override suspend fun getBalance(): Balance = balanceDao.getBalance()?.toDomain() ?: Balance(0, 0, true)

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

    override fun observeAllTransactions(): Flow<List<Transaction>> = transactionDao.observeAllTransactions()
        .map { it.map { it.toDomain() } }

    override fun observeTransactionsInRange(start: Long, end: Long): Flow<List<Transaction>> = transactionDao.observeTransactionsInRange(start, end)
        .map { it.map { it.toDomain() } }
}