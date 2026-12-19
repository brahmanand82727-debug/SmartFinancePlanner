package com.smartfinance.planner.domain.common

import kotlinx.coroutines.CoroutineScope

/**
 * Abstraction over an atomic database write transaction.
 *
 * Domain stays pure Kotlin: it depends on this interface rather than on Room,
 * so the atomic purchase-confirmation flow (balance update + ledger insert +
 * requirement status/purchasedUnits update) is testable with a fake runner
 * that simulates mid-transaction rollback.
 *
 * Implementations must execute [block] within a single atomic transaction so
 * that any failure rolls back every write performed inside [block].
 */
interface TransactionRunner {
    suspend fun <T> inTransaction(block: suspend () -> T): T
}