package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.flow.Flow

interface BalanceRepository {
    fun observeBalance(): Flow<Balance>
    suspend fun getBalance(): Balance
    suspend fun setBalance(amount: Long, mode: BalanceMode)
    suspend fun addTransaction(transaction: Transaction)
    suspend fun computeLedgerBalance(): Long
    fun observeAllTransactions(): Flow<List<Transaction>>
    fun observeTransactionsInRange(start: Long, end: Long): Flow<List<Transaction>>
}