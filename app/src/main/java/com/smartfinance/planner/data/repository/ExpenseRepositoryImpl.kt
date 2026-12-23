package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.ExpenseDao
import com.smartfinance.planner.data.local.entity.ExpenseEntryEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.data.model.toEntity
import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.expense.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ExpenseRepositoryImpl @Inject constructor(
    private val dao: ExpenseDao
) : ExpenseRepository {

    override fun observeEntries(): Flow<List<ExpenseEntry>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    override fun observeEntriesForRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntry>> =
        dao.observeRange(startMillis, endMillis).map { list -> list.map { it.toDomain() } }

    override suspend fun getEntriesForRange(startMillis: Long, endMillis: Long): List<ExpenseEntry> =
        dao.getRange(startMillis, endMillis).map { it.toDomain() }

    override suspend fun addEntry(amount: Long, category: String, note: String): Long =
        dao.insertEntry(ExpenseEntryEntity(amount = amount, category = category.trim(), note = note.trim()))

    override suspend fun updateEntry(entry: ExpenseEntry) =
        dao.updateEntry(entry.toEntity())

    override suspend fun deleteEntry(id: Long) = dao.deleteEntry(id)
}
