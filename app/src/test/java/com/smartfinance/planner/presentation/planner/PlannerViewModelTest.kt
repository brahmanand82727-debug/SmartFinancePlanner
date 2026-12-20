package com.smartfinance.planner.presentation.planner

import com.smartfinance.planner.FakeBalanceRepository
import com.smartfinance.planner.FakeRequirementRepository
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.planner.KnapsackEngine
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.usecase.ConfirmPurchaseUseCase
import com.smartfinance.planner.domain.planner.usecase.GeneratePlanUseCase
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Phase 9.3 regression: the budget entered on the planner inputs screen (budgetText
 * "500" -> budgetPaise 50000) must reach GeneratePlanUseCase as overrideBalance so the
 * engine plans against ₹500 — NOT the full ₹1000 account balance. This mirrors the live
 * bug where Plan Results showed Available=₹1000 because the budget was dropped.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class PlannerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(testDispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun req(
        id: Long,
        price: Long,
        qty: Int = 1,
        priority: Priority = Priority.MEDIUM
    ) = Requirement(
        id = id,
        name = "req$id",
        expectedPrice = price,
        quantity = qty,
        purchasedUnits = 0,
        category = "test",
        priority = priority,
        needWant = NeedWant.NEED,
        status = RequirementStatus.PLANNED
    )

    @Test
    fun `generatePlans with budget 500 plans against 50000 paise not full balance`() = runTest {
        // 10 requirements: five cheap (20/30/25/15/40 = ₹130) + expensive ones
        // (₹450, ₹500, ₹600, ₹800, ₹1000). Full balance is ₹1000.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, 2000), req(2, 3000), req(3, 2500), req(4, 1500), req(5, 4000),
                req(6, 45000), req(7, 50000), req(8, 60000), req(9, 80000), req(10, 100000),
            )
        )
        val balanceRepo = FakeBalanceRepository(100000L, useLedger = false) // Balance ₹1000
        val generatePlan = GeneratePlanUseCase(KnapsackEngine(), reqRepo, balanceRepo)
        val confirmPurchase = ConfirmPurchaseUseCase(reqRepo, balanceRepo, object : TransactionRunner {
            override suspend fun <T> inTransaction(block: suspend () -> T): T = block()
        })
        val vm = PlannerViewModel(generatePlan, confirmPurchase)

        // budgetText "500" -> 500 * 100 = 50000 paise; MAX_ITEMS.
        vm.generatePlans(PlanStrategy.MAX_ITEMS, 50000L)
        advanceUntilIdle()
        val content = vm.uiState as PlannerViewModel.UiState.Content
        val plan = content.planOutput

        // The budget must be respected: available == 500 rupees, NOT the 1000 balance.
        assertEquals("available (budget) must be 500 rupees (₹500), got ${plan.totalCost + plan.remainingBalance}", 500, plan.totalCost + plan.remainingBalance)
        assertTrue("totalCost must not exceed 500 rupees, got ${plan.totalCost}", plan.totalCost <= 500)
        // MAX_ITEMS must select the max COUNT of cheap items (5 x cheap = ₹130), not a single ₹600 item.
        assertEquals("MAX_ITEMS should select 5 cheap items within ₹500, got ${plan.selectedItems.size}", 5, plan.selectedItems.size)
        // No expensive over-budget item (₹600+) selected.
        assertTrue("no ₹600+ item selected", plan.selectedItems.none { it.unitPrice >= 600 })
        // Totals consistent.
        assertEquals(500 - plan.totalCost, plan.remainingBalance)
    }
}