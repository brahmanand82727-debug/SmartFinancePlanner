package com.smartfinance.planner.domain.planner.usecase

import com.smartfinance.planner.FakeBalanceRepository
import com.smartfinance.planner.FakeRequirementRepository
import com.smartfinance.planner.domain.planner.KnapsackEngine
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GeneratePlanUseCaseTest {

    private fun req(
        id: Long,
        price: Long,
        qty: Int,
        purchased: Int = 0,
        status: RequirementStatus = RequirementStatus.PLANNED
    ) = Requirement(
        id = id,
        name = "req$id",
        expectedPrice = price,
        quantity = qty,
        purchasedUnits = purchased,
        category = "test",
        priority = Priority.MEDIUM,
        needWant = NeedWant.NEED,
        status = status
    )

    private fun uc(reqRepo: FakeRequirementRepository, balancePaise: Long, useLedger: Boolean = false) =
        GeneratePlanUseCase(KnapsackEngine(), reqRepo, FakeBalanceRepository(balancePaise, useLedger))

    @Test
    fun `paise to rupee conversion floors at DP boundary`() = runTest {
        // ₹19.99 = 1999 paise -> 19 rupees (floor). Budget 100 rupees should afford 5 x ₹19 = 95.
        val reqRepo = FakeRequirementRepository(listOf(req(1, price = 1999, qty = 5)))
        val out = uc(reqRepo, balancePaise = 10000).execute() // override? no, uses balance 10000 paise = 100 rupees
        // Balance 10000 paise -> 100 rupees; item unitPrice 19 rupees; max affordable = floor(100/19)=5.
        assertEquals(5, out.selectedItems.single().plannedQuantity)
        assertEquals(5 * 19, out.totalCost) // 95 rupees
        assertEquals(5, out.remainingBalance) // 100 - 95
    }

    @Test
    fun `override balance in paise is converted and used`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, price = 500, qty = 3))) // ₹5.00 each
        val out = uc(reqRepo, balancePaise = 0).execute(overrideBalance = 1234500L) // override ₹12345.00 -> 12345 rupees
        // 12345 rupees / 5 = 2469, but qty caps at 3.
        assertEquals(3, out.selectedItems.single().plannedQuantity)
        assertEquals(15, out.totalCost)
        assertEquals(12330, out.remainingBalance) // 12345 - 15
    }

    @Test
    fun `partial item uses remaining quantity not full quantity`() = runTest {
        // qty 4, purchased 2 -> only 2 more can be planned. ₹100 each.
        val reqRepo = FakeRequirementRepository(listOf(req(1, price = 10000, qty = 4, purchased = 2)))
        val out = uc(reqRepo, balancePaise = 100000).execute() // ₹1000 balance
        assertEquals(2, out.selectedItems.single().plannedQuantity) // remaining, not 4
        assertEquals(200, out.totalCost) // 2 * ₹100
    }

    @Test
    fun `purchased items are excluded from plan`() = runTest {
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 100, qty = 1, purchased = 1, status = RequirementStatus.PURCHASED),
                req(2, price = 200, qty = 1)
            )
        )
        val out = uc(reqRepo, balancePaise = 10000).execute()
        assertEquals(listOf(2L), out.selectedItems.map { it.requirementId })
        assertTrue(out.selectedItems.none { it.requirementId == 1L })
    }

    @Test
    fun `zero price item excluded by plannable filter and knapsack`() = runTest {
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 0, qty = 5),
                req(2, price = 30000, qty = 1) // ₹300.00
            )
        )
        val out = uc(reqRepo, balancePaise = 100000).execute() // ₹1000 balance
        assertEquals(listOf(2L), out.selectedItems.map { it.requirementId })
        assertEquals(300, out.totalCost) // ₹300
    }

    @Test
    fun `large balance above ceiling is clamped to 50000 rupees`() = runTest {
        // Balance ₹1,000,000 (100,000,000 paise) must clamp to ₹50,000, not overflow.
        val reqRepo = FakeRequirementRepository(listOf(req(1, price = 100000, qty = 1))) // ₹1000 each
        val out = uc(reqRepo, balancePaise = 100_000_000L).execute()
        // 50000 rupees budget; item 1000 each -> 50 items capped by qty=1 -> 1 item.
        assertEquals(1, out.selectedItems.size)
        assertEquals(1000, out.totalCost)
    }

    @Test
    fun `large balance above ceiling reports full remaining balance and cap notice`() = runTest {
        // Balance ₹1,00,000 (10,000,000 paise) > ₹50,000 ceiling.
        // DP runs on 50,000 but remainingBalance must be TRUE remaining (100000 - totalCost),
        // and explanation must carry the explicit cap notice.
        val reqRepo = FakeRequirementRepository(listOf(req(1, price = 100000, qty = 1))) // ₹1000.00
        val out = uc(reqRepo, balancePaise = 10_000_000L).execute() // ₹1,00,000

        // DP budget is capped at 50000; one ₹1000 item is affordable within 50000.
        assertEquals(1000, out.totalCost)
        // Honest remaining = 100000 - 1000 = 99000 (NOT 50000 - 1000 = 49000).
        assertEquals(99000, out.remainingBalance)
        // Cap notice present.
        assertTrue("explanation should mention the ₹50000 optimizer cap, got: ${out.explanation}",
            out.explanation.contains("50000") || out.explanation.contains("₹50,000") || out.explanation.contains("capped"))
    }

    @Test
    fun `priority first under tight budget prioritizes high priority over low priority`() = runTest {
        // Budget ₹500. Items:
        //  - HIGH priority, NEED, ₹400 (important but expensive)
        //  - LOW priority, NEED, ₹100 (cheap but low priority)
        // Under PRIORITY_FIRST the HIGH item should win when budget can only fit one-ish;
        // with ₹500 both fit, but with ₹400 only the HIGH ₹400 item fits and low ₹100 is excluded.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 40000, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.NEED),
                req(2, price = 10000, qty = 1).copy(priority = Priority.LOW, needWant = NeedWant.NEED)
            )
        )
        val out = uc(reqRepo, balancePaise = 40000).execute(strategy = PlanStrategy.PRIORITY_FIRST) // ₹400 budget
        val ids = out.selectedItems.map { it.requirementId }
        assertTrue("HIGH priority (1) should be selected first, got ids=$ids", ids.contains(1L))
        // With a ₹400 budget and a ₹400 high item, low ₹100 cannot also fit comfortably -
        // the point is HIGH is chosen and total cost stays within budget.
        assertTrue("total cost must not exceed budget 400, got ${out.totalCost}", out.totalCost <= 400)
    }

    @Test
    fun `priority first respects an explicit budget override`() = runTest {
        // Budget override ₹300 with a HIGH ₹250 item and a LOW ₹200 item.
        // Budget can fit the HIGH item (250) but not both (450). Priority First should pick HIGH.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 25000, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.NEED),
                req(2, price = 20000, qty = 1).copy(priority = Priority.LOW, needWant = NeedWant.NEED)
            )
        )
        val out = uc(reqRepo, balancePaise = 0).execute(overrideBalance = 30000L, strategy = PlanStrategy.PRIORITY_FIRST) // override ₹300 (30000 paise)
        val ids = out.selectedItems.map { it.requirementId }
        assertTrue("HIGH priority item should be selected under budget override, got ids=$ids", ids.contains(1L))
        // Budget ₹300 can fit HIGH ₹250 but NOT both (250+200=450 > 300).
        assertTrue("total cost must not exceed override budget 300, got ${out.totalCost}", out.totalCost <= 300)
        assertEquals("with ₹300 budget only the HIGH ₹250 item fits", listOf(1L), ids)
    }
}