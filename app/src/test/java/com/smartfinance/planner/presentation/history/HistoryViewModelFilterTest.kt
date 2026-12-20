package com.smartfinance.planner.presentation.history

import com.smartfinance.planner.FakeBalanceRepository
import com.smartfinance.planner.FakeRequirementRepository
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Phase 9.1 regression: History Category/Type dropdowns must actually filter the
 * DISPLAYED rows. The ViewModel derives `transactions` from the unfiltered source
 * + current filters (single pipeline), so setCategory/setType must narrow the list.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelFilterTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun tx(id: Long, type: TransactionType, amount: Long, category: String) = Transaction(
        id = id, type = type, amount = amount, category = category,
        description = "t$id", date = 1000L + id
    )

    @Test
    fun `category filter narrows displayed transactions`() = runTest {
        val balanceRepo = FakeBalanceRepository(0, useLedger = false)
        balanceRepo.addTransaction(tx(1, TransactionType.EXPENSE, 5000, "Food"))
        balanceRepo.addTransaction(tx(2, TransactionType.EXPENSE, 3000, "Transport"))
        balanceRepo.addTransaction(tx(3, TransactionType.INCOME, 10000, "Food"))

        val vm = HistoryViewModel(balanceRepo, FakeRequirementRepository())
        vm.loadTransactions()
        dispatcher.scheduler.advanceUntilIdle() // let the collector fire
        assertEquals(3, vm.transactions.size)

        vm.setCategory("Food")
        assertEquals("only Food rows after category filter", listOf(1L, 3L), vm.transactions.map { it.id })

        vm.setCategory("Transport")
        assertEquals("only Transport rows", listOf(2L), vm.transactions.map { it.id })

        vm.setCategory(null) // All
        assertEquals("back to all 3", 3, vm.transactions.size)
    }

    @Test
    fun `type filter narrows displayed transactions and combines with category`() = runTest {
        val balanceRepo = FakeBalanceRepository(0, useLedger = false)
        balanceRepo.addTransaction(tx(1, TransactionType.EXPENSE, 5000, "Food"))
        balanceRepo.addTransaction(tx(2, TransactionType.INCOME, 10000, "Food"))
        balanceRepo.addTransaction(tx(3, TransactionType.EXPENSE, 4000, "Transport"))

        val vm = HistoryViewModel(balanceRepo, FakeRequirementRepository())
        vm.loadTransactions()
        dispatcher.scheduler.advanceUntilIdle() // let the collector fire
        assertEquals(3, vm.transactions.size)

        vm.setType("INCOME")
        assertEquals("only INCOME rows", listOf(2L), vm.transactions.map { it.id })

        vm.setType(null)
        vm.setCategory("Food")
        assertEquals("Food with type All = 2", listOf(1L, 2L), vm.transactions.map { it.id })

        vm.setType("EXPENSE")
        // Food + EXPENSE = only the expense Food row (1)
        assertEquals("Food + EXPENSE intersection", listOf(1L), vm.transactions.map { it.id })
        assertTrue("totals reflect filtered list", vm.totalExpense == 5000L)
    }
}