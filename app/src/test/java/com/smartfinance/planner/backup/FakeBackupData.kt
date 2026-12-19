package com.smartfinance.planner.backup

import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.PlanResultDao
import com.smartfinance.planner.data.local.dao.RequirementDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.local.dao.TypeTotal
import com.smartfinance.planner.data.local.dao.CategoryTotal
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.planner.model.PlanType
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * In-memory DAOs mirroring real semantics: id=0 auto-generates, REPLACE conflict,
 * getAll* ORDER BY id ASC, full deletes.
 */
class FakeDataStore {
    val balance = mutableMapOf<Int, BalanceEntity>()
    val requirements = mutableMapOf<Long, RequirementEntity>()
    val transactions = mutableMapOf<Long, TransactionEntity>()
    val planResults = mutableMapOf<Long, PlanResultEntity>()
    private var reqSeq = 100L
    private var txSeq = 100L
    private var planSeq = 100L

    /** When set, the next insertRequirement throws (simulates mid-import failure). */
    var failNextRequirementInsert: Boolean = false

    fun nextReqId(): Long = reqSeq++
    fun nextTxId(): Long = txSeq++
    fun nextPlanId(): Long = planSeq++

    fun snapshot(): Triple<Map<Int, BalanceEntity>, Map<Long, RequirementEntity>, Map<Long, TransactionEntity>> =
        Triple(balance.toMap(), requirements.toMap(), transactions.toMap())

    fun restore(s: Triple<Map<Int, BalanceEntity>, Map<Long, RequirementEntity>, Map<Long, TransactionEntity>>) {
        balance.clear(); balance.putAll(s.first)
        requirements.clear(); requirements.putAll(s.second)
        transactions.clear(); transactions.putAll(s.third)
    }

    fun snapshotAll(): FourWay {
        return FourWay(
            balance.toMap(), requirements.toMap(), transactions.toMap(), planResults.toMap()
        )
    }

    fun restoreAll(s: FourWay) {
        balance.clear(); balance.putAll(s.balance)
        requirements.clear(); requirements.putAll(s.requirements)
        transactions.clear(); transactions.putAll(s.transactions)
        planResults.clear(); planResults.putAll(s.planResults)
    }
}

class FourWay(
    val balance: Map<Int, BalanceEntity>,
    val requirements: Map<Long, RequirementEntity>,
    val transactions: Map<Long, TransactionEntity>,
    val planResults: Map<Long, PlanResultEntity>
)

class FakeDaos(private val store: FakeDataStore) {
    val balanceDao = object : BalanceDao {
        override fun observeBalance(): Flow<BalanceEntity?> = flow { emit(store.balance[1]) }
        override suspend fun getBalance(): BalanceEntity? = store.balance[1]
        override suspend fun insertBalance(balance: BalanceEntity) { store.balance[balance.id] = balance }
        override suspend fun updateBalance(balance: BalanceEntity) { store.balance[balance.id] = balance }
        override suspend fun upsertBalance(balance: BalanceEntity) { store.balance[balance.id] = balance }
        override suspend fun computeLedgerBalance(): Long {
            val income = store.transactions.values.filter { it.type.name == "INCOME" }.sumOf { it.amount }
            val expense = store.transactions.values.filter { it.type.name == "EXPENSE" }.sumOf { it.amount }
            val adj = store.transactions.values.filter { it.type.name == "ADJUSTMENT" }.sumOf { it.amount }
            return income - expense + adj
        }
        override suspend fun deleteAllBalance() { store.balance.clear() }
    }
    val transactionDao = object : TransactionDao {
        override suspend fun insertTransaction(t: TransactionEntity): Long { val id = store.nextTxId(); val e = t.copy(id = id); store.transactions[id] = e; return id }
        override suspend fun insertTransactions(list: List<TransactionEntity>): List<Long> =
            list.map { t ->
                val id = if (t.id == 0L) store.nextTxId() else t.id
                val e = t.copy(id = id)
                store.transactions[id] = e
                id
            }
        override suspend fun updateTransaction(t: TransactionEntity) { store.transactions[t.id] = t }
        override suspend fun deleteTransaction(id: Long) { store.transactions.remove(id) }
        override fun observeAllTransactions(): Flow<List<TransactionEntity>> = flow { emit(store.transactions.values.sortedBy { it.id }) }
        override fun observeTransactionsInRange(start: Long, end: Long): Flow<List<TransactionEntity>> =
            flow { emit(store.transactions.values.filter { it.date in start..end }.sortedBy { it.id }) }
        override fun observeTransactionsByCategory(category: String): Flow<List<TransactionEntity>> =
            flow { emit(store.transactions.values.filter { it.category == category }.sortedBy { it.id }) }
        override fun observeTransactionsByRequirement(reqId: Long): Flow<List<TransactionEntity>> =
            flow { emit(store.transactions.values.filter { it.linkedRequirementId == reqId }.sortedBy { it.id }) }
        override suspend fun getTypeTotals(): List<TypeTotal> =
            store.transactions.values.groupBy { it.type.name }.map { (k, v) -> TypeTotal(k, v.sumOf { it.amount }) }
        override suspend fun getExpenseByCategory(): List<CategoryTotal> =
            store.transactions.values.filter { it.type.name == "EXPENSE" }.groupBy { it.category }.map { (k, v) -> CategoryTotal(k, v.sumOf { it.amount }) }
        override suspend fun getTransactionCount(): Int = store.transactions.size
        override suspend fun getAllTransactions(): List<TransactionEntity> = store.transactions.values.sortedBy { it.id }
        override suspend fun deleteAllTransactions() { store.transactions.clear() }
    }
    val requirementDao = object : RequirementDao {
        override suspend fun insertRequirement(r: RequirementEntity): Long {
            if (store.failNextRequirementInsert) throw IllegalStateException("simulated mid-insert failure")
            val id = store.nextReqId(); val e = r.copy(id = id); store.requirements[id] = e; return id
        }
        override suspend fun insertRequirements(list: List<RequirementEntity>): List<Long> =
            list.mapIndexed { idx, r ->
                if (store.failNextRequirementInsert && idx > 0) throw IllegalStateException("simulated mid-insert failure")
                val id = if (r.id == 0L) store.nextReqId() else r.id
                val e = r.copy(id = id)
                store.requirements[id] = e
                id
            }
        override suspend fun updateRequirement(r: RequirementEntity) { store.requirements[r.id] = r }
        override suspend fun deleteRequirement(id: Long) { store.requirements.remove(id) }
        override fun observeAllRequirements(): Flow<List<RequirementEntity>> = flow { emit(store.requirements.values.sortedBy { it.id }) }
        override fun observeRequirementsByStatus(status: RequirementStatus): Flow<List<RequirementEntity>> =
            flow { emit(store.requirements.values.filter { it.status == status }.sortedBy { it.id }) }
        override fun observeRequirementsByCategory(category: String): Flow<List<RequirementEntity>> =
            flow { emit(store.requirements.values.filter { it.category == category }.sortedBy { it.id }) }
        override suspend fun getRequirement(id: Long): RequirementEntity? = store.requirements[id]
        override fun observeActiveRequirements(): Flow<List<RequirementEntity>> =
            flow { emit(store.requirements.values.filter { it.status == RequirementStatus.PLANNED || it.status == RequirementStatus.RECOMMENDED }.sortedBy { it.id }) }
        override fun observePlannableRequirements(): Flow<List<RequirementEntity>> =
            flow { emit(store.requirements.values.filter { (it.status == RequirementStatus.PLANNED || it.status == RequirementStatus.RECOMMENDED) && it.expectedPrice > 0 }.sortedBy { it.id }) }
        override suspend fun incrementPurchasedUnits(id: Long, qty: Int, now: Long): Int {
            val r = store.requirements[id] ?: return 0
            val newPurchased = r.purchasedUnits + qty
            val newStatus = if (newPurchased >= r.quantity) RequirementStatus.PURCHASED else RequirementStatus.PLANNED
            store.requirements[id] = r.copy(purchasedUnits = newPurchased, status = newStatus, updatedAt = now)
            return newPurchased
        }
        override suspend fun getRemainingQuantity(id: Long): Int? = store.requirements[id]?.let { it.quantity - it.purchasedUnits }
        override suspend fun getAllRequirements(): List<RequirementEntity> = store.requirements.values.sortedBy { it.id }
        override suspend fun deleteAllRequirements() { store.requirements.clear() }
    }
    val planResultDao = object : PlanResultDao {
        override suspend fun insertPlanResult(r: PlanResultEntity): Long { val id = store.nextPlanId(); val e = r.copy(id = id); store.planResults[id] = e; return id }
        override fun observeRecentPlans(): Flow<List<PlanResultEntity>> = flow { emit(store.planResults.values.sortedByDescending { it.createdAt }.take(20)) }
        override fun observePlansByType(type: PlanType): Flow<List<PlanResultEntity>> =
            flow { emit(store.planResults.values.filter { it.planType == type }.sortedByDescending { it.createdAt }.take(10)) }
        override suspend fun deleteOldPlans(cutoff: Long): Int {
            val n = store.planResults.values.count { it.createdAt < cutoff }
            store.planResults.entries.removeAll { it.value.createdAt < cutoff }
            return n
        }
        override suspend fun getAllPlanResults(): List<PlanResultEntity> = store.planResults.values.sortedBy { it.id }
        override suspend fun insertAllPlanResults(plans: List<PlanResultEntity>): List<Long> = plans.map { p ->
            val id = if (p.id == 0L) store.nextPlanId() else p.id
            val e = p.copy(id = id)
            store.planResults[id] = e
            id
        }
        override suspend fun deleteAllPlanResults() { store.planResults.clear() }
    }
}

/**
 * TransactionRunner that snapshots the store and restores on exception (atomic rollback).
 * All writes are real (against [store]); any escaped exception rolls back everything.
 */
class FakeBackupTransactionRunner(
    private val store: FakeDataStore
) : TransactionRunner {
    var blockEntered = false
    override suspend fun <T> inTransaction(block: suspend () -> T): T {
        blockEntered = true
        val snap = store.snapshotAll()
        try {
            return block()
        } catch (t: Throwable) {
            store.restoreAll(snap)
            throw t
        }
    }
}