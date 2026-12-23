package com.smartfinance.planner.domain.expense.repository

import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    fun observeEntries(): Flow<List<ExpenseEntry>>
    fun observeEntriesForRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntry>>

    suspend fun getEntriesForRange(startMillis: Long, endMillis: Long): List<ExpenseEntry>
    suspend fun addEntry(amount: Long, category: String, note: String): Long
    suspend fun updateEntry(entry: ExpenseEntry)
    suspend fun deleteEntry(id: Long)
}
