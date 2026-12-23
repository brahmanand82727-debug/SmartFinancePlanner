package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.ExpenseEntryEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {

    @Query("SELECT * FROM expense_entries ORDER BY timestamp DESC")
    fun observeAll(): Flow<List<ExpenseEntryEntity>>

    @Query(
        "SELECT * FROM expense_entries " +
        "WHERE timestamp >= :startMillis AND timestamp < :endMillis " +
        "ORDER BY timestamp DESC"
    )
    fun observeRange(startMillis: Long, endMillis: Long): Flow<List<ExpenseEntryEntity>>

    @Query(
        "SELECT * FROM expense_entries " +
        "WHERE timestamp >= :startMillis AND timestamp < :endMillis"
    )
    suspend fun getRange(startMillis: Long, endMillis: Long): List<ExpenseEntryEntity>

    @Query("SELECT * FROM expense_entries WHERE id = :id")
    suspend fun getEntry(id: Long): ExpenseEntryEntity?

    @Insert
    suspend fun insertEntry(entry: ExpenseEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: ExpenseEntryEntity)

    @Query("DELETE FROM expense_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)
}
