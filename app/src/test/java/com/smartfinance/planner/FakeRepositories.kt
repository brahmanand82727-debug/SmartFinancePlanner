package com.smartfinance.planner

import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.khatabook.model.PartyWithBalance
import com.smartfinance.planner.domain.khatabook.repository.KhatabookRepository
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [RequirementRepository] with full read/write semantics so the use case
 * logic (increment, remaining, status transitions) can be exercised deterministically.
 */
class FakeRequirementRepository(
    initial: List<Requirement> = emptyList()
) : RequirementRepository {
    private val store = mutableMapOf<Long, Requirement>()
    private val flow = MutableStateFlow<List<Requirement>>(emptyList())

    init { initial.forEach { store[it.id] = it }; flow.value = initial.toList() }

    private fun emit() { flow.value = store.values.toList() }

    override fun observeAll(): Flow<List<Requirement>> = flow
    override fun observeActive(): Flow<List<Requirement>> =
        flow.map { list -> list.filter { it.status == RequirementStatus.PLANNED || it.status == RequirementStatus.RECOMMENDED } }
    override fun observePlannable(): Flow<List<Requirement>> =
        flow.map { list -> list.filter { (it.status == RequirementStatus.PLANNED || it.status == RequirementStatus.RECOMMENDED) && it.expectedPrice > 0 } }

    override suspend fun getById(id: Long): Requirement? = store[id]
    override suspend fun insert(requirement: Requirement): Long {
        store[requirement.id] = requirement
        emit()
        return requirement.id
    }
    override suspend fun update(requirement: Requirement) {
        store[requirement.id] = requirement
        emit()
    }
    override suspend fun delete(id: Long) {
        store.remove(id)
        emit()
    }

    override suspend fun incrementPurchasedUnits(id: Long, qty: Int) {
        val cur = store[id] ?: return
        val newPurchased = cur.purchasedUnits + qty
        val newStatus = if (newPurchased >= cur.quantity) RequirementStatus.PURCHASED else RequirementStatus.PLANNED
        val updated = cur.copy(purchasedUnits = newPurchased, status = newStatus, updatedAt = System.currentTimeMillis())
        store[id] = updated
        emit()
    }

    override suspend fun getRemainingQuantity(id: Long): Int = store[id]?.remainingQuantity ?: 0

    /** Snapshot of mutable state, for atomic-rollback tests. */
    fun snapshot(): Map<Long, Requirement> = store.toMap()
    fun restore(snap: Map<Long, Requirement>) {
        store.clear(); store.putAll(snap); emit()
    }
}

/**
 * In-memory [BalanceRepository] that behaves like the real one: SIMPLE reads the
 * stored row, LEDGER reads the ledger sum; [deductSimpleMode] decrements the row and
 * records an ADJUSTMENT, and records the ledger transactions passed via [expenses].
 */
class FakeBalanceRepository(
    private var balancePaise: Long,
    private val useLedger: Boolean
) : BalanceRepository {
    val ledger = mutableListOf<Transaction>()
    val simpleRow = MutableStateFlow(balancePaise)

    init {
        // If ledger-derived, seed an opening balance so getBalance() reflects the
        // initial balance (mirrors a real ledger that has an opening entry).
        if (useLedger) {
            ledger.add(Transaction(type = com.smartfinance.planner.data.local.entity.TransactionType.ADJUSTMENT, amount = balancePaise, category = "Opening Balance", description = null, date = 0L))
        }
    }

    override fun observeBalance(): Flow<Balance> = simpleRow.map { Balance(it, 0L, useLedger) }

    override suspend fun getBalance(): Balance {
        val amount = if (useLedger) ledgerSum() else simpleRow.value
        return Balance(amount, 0L, useLedger)
    }

    override suspend fun setBalance(amount: Long, mode: BalanceMode) {
        simpleRow.value = amount
        if (mode == BalanceMode.LEDGER) ledger.add(Transaction(type = com.smartfinance.planner.data.local.entity.TransactionType.ADJUSTMENT, amount = amount, category = "Opening Balance", description = null, date = 0L))
    }

    override suspend fun addTransaction(transaction: Transaction) {
        ledger.add(transaction)
        // Keep simple row in sync with ledger so simple-mode reads remain coherent in tests.
        if (!useLedger) simpleRow.value = ledgerSum()
    }

    override suspend fun computeLedgerBalance(): Long = ledgerSum()

    override suspend fun deductSimpleMode(
        amountPaise: Long,
        category: String,
        description: String?,
        requirementId: Long?
    ): BalanceRepository.DeductResult {
        if (useLedger) return BalanceRepository.DeductResult.LEDGER_MODE
        val newAmount = simpleRow.value - amountPaise
        if (newAmount < 0L) return BalanceRepository.DeductResult.INSUFFICIENT_FUNDS
        simpleRow.value = newAmount
        ledger.add(Transaction(type = com.smartfinance.planner.data.local.entity.TransactionType.ADJUSTMENT, amount = -amountPaise, category = category, description = description, date = 0L, linkedRequirementId = requirementId))
        return BalanceRepository.DeductResult.SUCCESS
    }

    private fun ledgerSum(): Long = ledger.sumOf { when (it.type) {
        com.smartfinance.planner.data.local.entity.TransactionType.INCOME -> it.amount
        com.smartfinance.planner.data.local.entity.TransactionType.EXPENSE -> -it.amount
        com.smartfinance.planner.data.local.entity.TransactionType.ADJUSTMENT -> it.amount
    }}

    override fun observeAllTransactions(): Flow<List<Transaction>> = kotlinx.coroutines.flow.flow { emit(ledger.toList()) }
    override fun observeTransactionsInRange(start: Long, end: Long): Flow<List<Transaction>> =
        kotlinx.coroutines.flow.flow { emit(ledger.filter { it.date in start..end }) }

    /** Snapshot of mutable state (ledger + simpleRow), for atomic-rollback tests. */
    fun snapshot(): Pair<List<Transaction>, Long> = ledger.toList() to simpleRow.value
    fun restore(snap: Pair<List<Transaction>, Long>) {
        ledger.clear(); ledger.addAll(snap.first); simpleRow.value = snap.second
    }
}

/**
 * [TransactionRunner] that runs the block but rolls back both repos when the block
 * throws (mimicking Room's atomic rollback): it snapshots before and restores on any
 * exception, so partial writes from earlier items are undone.
 */
class RollbackFakeTransactionRunner(
    private val balanceRepo: FakeBalanceRepository,
    private val requirementRepo: FakeRequirementRepository
) : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T {
        val balSnap = balanceRepo.snapshot()
        val reqSnap = requirementRepo.snapshot()
        try {
            return block()
        } catch (t: Throwable) {
            balanceRepo.restore(balSnap)
            requirementRepo.restore(reqSnap)
            throw t
        }
    }
}

/** Fake [TransactionRunner] that either runs the block or, when [fail], rolls back (throws). */
class FakeTransactionRunner(
    private val fail: Boolean = false,
    private val onBlock: (suspend () -> Any?)? = null
) : TransactionRunner {
    var blockEntered = false
    override suspend fun <T> inTransaction(block: suspend () -> T): T {
        blockEntered = true
        if (fail) throw IllegalStateException("simulated mid-transaction failure")
        onBlock?.let { it() }
        return block()
    }
}