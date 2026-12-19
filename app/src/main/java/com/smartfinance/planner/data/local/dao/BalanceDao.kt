package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.BalanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BalanceDao {
    @Query("SELECT * FROM balance WHERE id = 1")
    fun observeBalance(): Flow<BalanceEntity?>

    @Query("SELECT * FROM balance WHERE id = 1")
    suspend fun getBalance(): BalanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBalance(balance: BalanceEntity)

    @Update
    suspend fun updateBalance(balance: BalanceEntity)

    @Transaction
    suspend fun upsertBalance(balance: BalanceEntity) {
        if (getBalance() == null) insertBalance(balance) else updateBalance(balance)
    }

    @Query("SELECT COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) - " +
           "COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) + " +
           "COALESCE(SUM(CASE WHEN type = 'ADJUSTMENT' THEN amount ELSE 0 END), 0) " +
           "FROM transactions")
    suspend fun computeLedgerBalance(): Long

    @Query("DELETE FROM balance")
    suspend fun deleteAllBalance()
}