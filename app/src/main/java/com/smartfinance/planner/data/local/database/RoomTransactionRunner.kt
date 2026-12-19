package com.smartfinance.planner.data.local.database

import androidx.room.withTransaction
import com.smartfinance.planner.domain.common.TransactionRunner

/**
 * Room-backed [TransactionRunner].
 *
 * Delegates every block to [RoomDatabase.withTransaction], which executes the
 * block inside a single ACID transaction and rolls back on any exception.
 */
class RoomTransactionRunner(private val database: AppDatabase) : TransactionRunner {
    override suspend fun <T> inTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }
}