package com.smartfinance.planner

import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.expense.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** In-memory [ExpenseRepository] with full semantics for deterministic ViewModel tests. */
class FakeExpenseRepository : ExpenseRepository {
    private val entries = mutableMapOf<Long, ExpenseEntry>()
    private val flow = MutableStateFlow<List<ExpenseEntry>>(emptyList())
    private var nextId = 1L

    private fun recompute() {
        flow.value = entries.values.sortedByDescending { it.timestamp }
    }

    override fun observeEntries(): Flow<List<ExpenseEntry>> = flow

    override fun observeEntriesForRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntry>> =
        flow.map { list ->
            list.filter { it.timestamp >= startMillis && it.timestamp < endMillis }
        }

    override suspend fun getEntriesForRange(startMillis: Long, endMillis: Long): List<ExpenseEntry> =
        entries.values.filter { it.timestamp >= startMillis && it.timestamp < endMillis }

    override suspend fun addEntry(amount: Long, category: String, note: String): Long {
        val id = nextId++
        val e = ExpenseEntry(id = id, amount = amount, category = category, note = note, timestamp = System.currentTimeMillis())
        entries[id] = e
        recompute()
        return id
    }

    override suspend fun updateEntry(entry: ExpenseEntry) {
        entries[entry.id] = entry
        recompute()
    }

    override suspend fun deleteEntry(id: Long) {
        entries.remove(id)
        recompute()
    }
}
