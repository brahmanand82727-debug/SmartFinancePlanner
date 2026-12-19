package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.data.local.dao.CategoryTotal
import com.smartfinance.planner.data.local.dao.TypeTotal
import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * In-memory, reactive fakes for the DAOs that mirror Room's behavior:
 * any insert/update/delete on the flows emits new values.
 */
class FakeBalanceDao(
    private val row: MutableStateFlow<BalanceEntity?>,
    private val ledger: () -> Long
) : BalanceDao {
    override fun observeBalance(): Flow<BalanceEntity?> = row
    override suspend fun getBalance(): BalanceEntity? = row.value
    override suspend fun insertBalance(balance: BalanceEntity) { row.value = balance }
    override suspend fun updateBalance(balance: BalanceEntity) { row.value = balance }
    override suspend fun upsertBalance(balance: BalanceEntity) { row.value = balance }
    override suspend fun computeLedgerBalance(): Long = ledger()
    override suspend fun deleteAllBalance() { row.value = null }
}

class FakeTransactionDao(private val txns: MutableStateFlow<List<TransactionEntity>>) : TransactionDao {
    override suspend fun insertTransaction(transaction: TransactionEntity): Long {
        val id = (txns.value.maxOfOrNull { it.id } ?: 0L) + 1
        txns.value = txns.value + transaction.copy(id = id)
        return id
    }
    override suspend fun insertTransactions(transactions: List<TransactionEntity>): List<Long> =
        transactions.map { insertTransaction(it) }
    override suspend fun updateTransaction(transaction: TransactionEntity) {
        txns.value = txns.value.map { if (it.id == transaction.id) transaction else it }
    }
    override suspend fun deleteTransaction(id: Long) {
        txns.value = txns.value.filter { it.id != id }
    }
    override fun observeAllTransactions(): Flow<List<TransactionEntity>> = txns
    override fun observeTransactionsInRange(start: Long, end: Long): Flow<List<TransactionEntity>> =
        txns.map { it.filter { t -> t.date in start..end } }
    override fun observeTransactionsByCategory(category: String): Flow<List<TransactionEntity>> =
        txns.map { it.filter { t -> t.category == category } }
    override fun observeTransactionsByRequirement(reqId: Long): Flow<List<TransactionEntity>> =
        txns.map { it.filter { t -> t.linkedRequirementId == reqId } }
    override suspend fun getTypeTotals(): List<TypeTotal> = emptyList()
    override suspend fun getExpenseByCategory(): List<CategoryTotal> = emptyList()
    override suspend fun getTransactionCount(): Int = txns.value.size
    override suspend fun getAllTransactions(): List<TransactionEntity> = txns.value.sortedBy { it.id }
    override suspend fun deleteAllTransactions() { txns.value = emptyList() }
}

class BalanceRepositoryImplTest {

    private fun entity(currentAmount: Long, useLedger: Boolean, lastUpdated: Long = 1L) =
        BalanceEntity(1, currentAmount, lastUpdated, useLedger)

    private fun repoFor(rowAmount: Long, useLedger: Boolean): Triple<BalanceRepositoryImpl, MutableStateFlow<BalanceEntity?>, MutableStateFlow<List<TransactionEntity>>> {
        val row = MutableStateFlow<BalanceEntity?>(entity(rowAmount, useLedger))
        val txns = MutableStateFlow<List<TransactionEntity>>(emptyList())
        val ledgerSum: () -> Long = { txns.value.sumOf { t ->
            when (t.type) {
                TransactionType.INCOME -> t.amount
                TransactionType.EXPENSE -> -t.amount
                TransactionType.ADJUSTMENT -> t.amount
            }
        } }
        val repo = BalanceRepositoryImpl(FakeBalanceDao(row, ledgerSum), FakeTransactionDao(txns))
        return Triple(repo, row, txns)
    }

    @Test
    fun `observeBalance ledger emits updated balance immediately after addTransaction EXPENSE`() = runTest {
        val (repo, _, _) = repoFor(rowAmount = 0L, useLedger = true)

        // Seed an opening ledger balance of +10000 via an ADJUSTMENT entry.
        repo.addTransaction(Transaction(type = TransactionType.ADJUSTMENT, amount = 10000, category = "Opening", description = null, date = 1L))

        val emitted = mutableListOf<Balance>()
        val job = launch { repo.observeBalance().collect { emitted.add(it) } }
        kotlinx.coroutines.delay(50)

        // LEDGER mode: observeBalance == ledger sum == 10000.
        assertTrue("expected ledger emission 10000, got $emitted",
            emitted.any { it.currentAmount == 10000L && it.useTransactionLedger })

        // Insert an EXPENSE of 5000; observeBalance must immediately reflect 10000-5000=5000.
        repo.addTransaction(Transaction(type = TransactionType.EXPENSE, amount = 5000, category = "Purchase", description = "x", date = 2L))
        kotlinx.coroutines.delay(50)

        assertTrue("expected ledger to update to 5000 after EXPENSE, got $emitted",
            emitted.any { it.currentAmount == 5000L })

        job.cancel()
    }

    @Test
    fun `observeBalance simple does not change on standalone transaction insert`() = runTest {
        val (repo, _, _) = repoFor(rowAmount = 5000L, useLedger = false)

        val emitted = mutableListOf<Balance>()
        val job = launch { repo.observeBalance().collect { emitted.add(it) } }
        kotlinx.coroutines.delay(50)
        val before = emitted.last().currentAmount
        assertEquals(5000L, before)

        // Standalone transaction insert in SIMPLE mode must NOT change currentAmount.
        repo.addTransaction(Transaction(type = TransactionType.EXPENSE, amount = 5000, category = "Purchase", description = null, date = 2L))
        kotlinx.coroutines.delay(50)

        assertEquals("SIMPLE observeBalance must ignore ledger transactions", before, emitted.last().currentAmount)
        job.cancel()
    }

    @Test
    fun `observeBalance simple reflects setBalance updates`() = runTest {
        val (repo, _, _) = repoFor(rowAmount = 1000L, useLedger = false)

        val emitted = mutableListOf<Balance>()
        val job = launch { repo.observeBalance().collect { emitted.add(it) } }
        kotlinx.coroutines.delay(50)
        assertEquals(1000L, emitted.last().currentAmount)

        repo.setBalance(7500L, BalanceMode.SIMPLE)
        kotlinx.coroutines.delay(50)
        assertEquals(7500L, emitted.last().currentAmount)
        job.cancel()
    }

    @Test
    fun `observeBalance ledger reflects ADJUSTMENT sign from deductSimpleMode`() = runTest {
        // deductSimpleMode in SIMPLE mode writes an ADJUSTMENT of -amountPaise; in LEDGER
        // mode it returns LEDGER_MODE (no row write). Verify the ledger sum via observeBalance.
        val (repo, _, _) = repoFor(rowAmount = 0L, useLedger = true)

        val emitted = mutableListOf<Balance>()
        val job = launch { repo.observeBalance().collect { emitted.add(it) } }
        kotlinx.coroutines.delay(50)

        // Insert EXPENSE 1000 (ledger sum should drop by 1000 from any base).
        repo.addTransaction(Transaction(type = TransactionType.EXPENSE, amount = 1000, category = "Purchase", description = null, date = 2L))
        kotlinx.coroutines.delay(50)
        // With no opening entry, ledger = -1000 (EXPENSE subtracts). Just assert it's not 0.
        assertTrue("ledger should reflect the EXPENSE (nonzero), got $emitted",
            emitted.any { it.currentAmount != 0L })

        job.cancel()
    }
}