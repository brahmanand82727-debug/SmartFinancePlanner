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

    // ---- Phase 9.1 regression: ordering / budget consistency / empty results ----

    @Test
    fun `priority first returns items ordered by priority descending`() = runTest {
        // Budget large enough to afford both; assert the SELECTED list is ordered
        // CRITICAL/HIGH before LOW (engine ordering fix), not reverse input order.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 10000, qty = 1).copy(priority = Priority.LOW, needWant = NeedWant.WANT),
                req(2, price = 10000, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.NEED),
                req(3, price = 10000, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.NEED),
            )
        )
        val out = uc(reqRepo, balancePaise = 1000000).execute(strategy = PlanStrategy.PRIORITY_FIRST) // ₹10000 budget
        val priorities = out.selectedItems.map { it.priority }
        assertEquals("selected order must be CRITICAL,HIGH,LOW (important first), got $priorities",
            listOf(Priority.CRITICAL, Priority.HIGH, Priority.LOW), priorities)
        // Budget accuracy: totalCost <= budget and remaining = budget - totalCost.
        assertEquals(300, out.totalCost) // 3 x ₹100
        assertEquals(9700, out.remainingBalance) // 10000 - 300
    }

    @Test
    fun `empty result when budget below cheapest item returns no selections and full remaining`() = runTest {
        // Budget ₹100; cheapest item ₹500. DP should select nothing, spend 0, keep full budget.
        val reqRepo = FakeRequirementRepository(listOf(req(1, price = 50000, qty = 1))) // ₹500
        val out = uc(reqRepo, balancePaise = 10000).execute(strategy = PlanStrategy.PRIORITY_FIRST) // ₹100 budget
        assertTrue("expected empty selection when budget < cheapest, got ${out.selectedItems}", out.selectedItems.isEmpty())
        assertEquals(0, out.totalCost)
        assertEquals(100, out.remainingBalance)
        assertTrue("explanation should explain nothing fit", out.explanation.contains("budget", ignoreCase = true))
    }

    @Test
    fun `budget always respected and totals consistent across strategies`() = runTest {
        // ₹5000 budget; several mixed priorities/needs. For every strategy:
        // totalCost <= 5000, remaining = 5000 - totalCost, sum(line items) == totalCost.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 12000, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.NEED),
                req(2, price = 8000, qty = 1).copy(priority = Priority.LOW, needWant = NeedWant.WANT),
                req(3, price = 3000, qty = 2).copy(priority = Priority.MEDIUM, needWant = NeedWant.NEED),
                req(4, price = 4500, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.WANT),
            )
        )
        for (strategy in listOf(PlanStrategy.PRIORITY_FIRST, PlanStrategy.MAX_ITEMS, PlanStrategy.BALANCED)) {
            val out = uc(reqRepo, balancePaise = 500000).execute(strategy = strategy) // ₹5000
            assertTrue("[$strategy] totalCost must not exceed 5000, got ${out.totalCost}", out.totalCost <= 5000)
            assertEquals("[$strategy] remaining must equal budget-total", 5000 - out.totalCost, out.remainingBalance)
            val sumLines = out.selectedItems.sumOf { it.unitPrice * it.plannedQuantity }
            assertEquals("[$strategy] line items must sum to totalCost", out.totalCost, sumLines)
        }
    }

    // ---- Phase 9.3 regression: MAX_ITEMS / PRIORITY_FIRST count & budget consistency ----

    private fun scenItems(): List<Requirement> = listOf(
        req(1, price = 2000, qty = 1),   // ₹20 cheap
        req(2, price = 3000, qty = 1),   // ₹30 cheap
        req(3, price = 2500, qty = 1),   // ₹25 cheap
        req(4, price = 1500, qty = 1),   // ₹15 cheap
        req(5, price = 4000, qty = 1),   // ₹40 cheap
        req(6, price = 50000, qty = 1),  // ₹500 expensive (exactly budget)
        req(7, price = 80000, qty = 1),  // ₹800 expensive (over budget)
        req(8, price = 60000, qty = 1),  // ₹600 expensive (over budget)
        req(9, price = 100000, qty = 1), // ₹1000 expensive (over budget)
        req(10, price = 45000, qty = 1)  // ₹450 (over budget alone-ish but affordable alone)
    )

    @Test
    fun `MAX_ITEMS picks max count fitting 500 rupees across 10 items`() = runTest {
        val reqRepo = FakeRequirementRepository(scenItems())
        // Balance ₹1000, Budget ₹500 via overrideBalance=50000 paise
        val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = PlanStrategy.MAX_ITEMS)
        // Five cheapest: 20+30+25+15+40 = 130 (5 items); six cheapest would be 130+450=580 > 500.
        // So MAX_ITEMS should select exactly the 5 cheap items (count 5), NOT drop any fitting item.
        assertEquals("MAX_ITEMS should pick max count (5) within ₹500, got ${out.selectedItems.size}",
            5, out.selectedItems.size)
        // Every selected item must individually fit and the sum must be <= 500.
        assertTrue("totalCost must not exceed budget 500, got ${out.totalCost}", out.totalCost <= 500)
        assertEquals("remaining must equal 500 - total", 500 - out.totalCost, out.remainingBalance)
        val sumLines = out.selectedItems.sumOf { it.unitPrice * it.plannedQuantity }
        assertEquals("line items must sum to totalCost", out.totalCost, sumLines)
        // The expensive over-budget items (7,8,9 at 800/600/1000) must NOT be selected.
        assertTrue("₹800 item (7) must be excluded, got ${out.selectedItems.map { it.requirementId }}",
            out.selectedItems.none { it.requirementId == 7L })
        assertTrue("₹600 item (8) must be excluded", out.selectedItems.none { it.requirementId == 8L })
        assertTrue("₹1000 item (9) must be excluded", out.selectedItems.none { it.requirementId == 9L })
        // id 6 (₹500) and id 10 (₹450) are affordable alone but MAX_ITEMS maximizes COUNT,
        // so the 5 cheap ₹130 items should win over the single ₹500/₹450 items.
        assertTrue("MAX_ITEMS should prefer count over the single ₹500/₹450 items",
            out.selectedItems.none { it.requirementId == 6L || it.requirementId == 10L })
    }

    @Test
    fun `PRIORITY_FIRST picks highest-priority subset within 500 rupees and stays consistent`() = runTest {
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 2000, qty = 1).copy(priority = Priority.LOW, needWant = NeedWant.WANT),
                req(2, price = 3000, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.NEED),
                req(3, price = 2500, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.NEED),
                req(4, price = 1500, qty = 1).copy(priority = Priority.MEDIUM, needWant = NeedWant.WANT),
                req(5, price = 4000, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.WANT),
                req(6, price = 50000, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.NEED),
                req(7, price = 80000, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.NEED),
                req(8, price = 60000, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.NEED),
                req(9, price = 100000, qty = 1).copy(priority = Priority.CRITICAL, needWant = NeedWant.NEED),
                req(10, price = 45000, qty = 1).copy(priority = Priority.HIGH, needWant = NeedWant.NEED),
            )
        )
        val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = PlanStrategy.PRIORITY_FIRST)
        assertTrue("PRIORITY_FIRST total must not exceed 500, got ${out.totalCost}", out.totalCost <= 500)
        assertEquals("remaining must equal 500 - total", 500 - out.totalCost, out.remainingBalance)
        val sumLines = out.selectedItems.sumOf { it.unitPrice * it.plannedQuantity }
        assertEquals("line items must sum to totalCost", out.totalCost, sumLines)
        // CRITICAL ₹800/₹1000 items are unaffordable; must be excluded.
        assertTrue("₹800/₹1000 CRITICAL items must be excluded",
            out.selectedItems.none { it.requirementId == 7L || it.requirementId == 9L })
        // Selected order should be importance-first (CRITICAL before HIGH before MEDIUM before LOW).
        val prioOrder = out.selectedItems.map { it.priority.ordinal }
        assertTrue("selected order must be importance-descending, got $prioOrder",
            prioOrder == prioOrder.sorted())
    }

    @Test
    fun `budget always respected and totals consistent across strategies for the 10-item scenario`() = runTest {
        val reqRepo = FakeRequirementRepository(scenItems())
        for (strategy in listOf(PlanStrategy.PRIORITY_FIRST, PlanStrategy.MAX_ITEMS, PlanStrategy.BALANCED)) {
            val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = strategy)
            assertTrue("[$strategy] totalCost must not exceed 500, got ${out.totalCost}", out.totalCost <= 500)
            assertEquals("[$strategy] remaining must equal budget-total", 500 - out.totalCost, out.remainingBalance)
            val sumLines = out.selectedItems.sumOf { it.unitPrice * it.plannedQuantity }
            assertEquals("[$strategy] line items must sum to totalCost", out.totalCost, sumLines)
            // available (budget) == remaining + total
            assertEquals("[$strategy] available == remaining+total", 500, out.remainingBalance + out.totalCost)
        }
    }

    @Test
    fun `MAX_ITEMS does not truncate the fitting set - all items under 500 are selectable`() = runTest {
        // Regression: earlier concern was some fitting items missing from results.
        // 8 cheap items totaling 300 + one cheap 100 = 9 items well under 500; MAX_ITEMS must take all 9.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 1000, qty = 1), req(2, price = 2000, qty = 1), req(3, price = 3000, qty = 1),
                req(4, price = 4000, qty = 1), req(5, price = 5000, qty = 1), req(6, price = 6000, qty = 1),
                req(7, price = 7000, qty = 1), req(8, price = 8000, qty = 1), req(9, price = 10000, qty = 1),
            ) // 10+20+30+40+50+60+70+80+100 = 460 rupees, all under 500
        )
        val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = PlanStrategy.MAX_ITEMS)
        assertEquals("all 9 affordable items should be selected, got ${out.selectedItems.map { it.requirementId }}",
            9, out.selectedItems.size)
        assertEquals(460, out.totalCost)
        assertEquals(40, out.remainingBalance)
    }

    @Test
    fun `MAX_ITEMS with quantities greater than 1 selects max total units within 500`() = runTest {
        // Bounded knapsack with qty>1: each item qty 3. ₹100 each x3 = ₹300 per item.
        // Budget ₹500 -> one full item (300, qty3) + one partial (200, qty2) = 5 units total,
        // count of UNITS maximized. Verify reconstruction handles multi-qty correctly.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, price = 10000, qty = 3),  // ₹100 x3 = 300
                req(2, price = 10000, qty = 3),  // ₹100 x3 = 300
                req(3, price = 10000, qty = 3),  // ₹100 x3 = 300
            )
        )
        val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = PlanStrategy.MAX_ITEMS)
        // 500 rupees / 100 = 5 units max. Reconstruction must produce total units == 5.
        val units = out.selectedItems.sumOf { it.plannedQuantity }
        assertEquals("MAX_ITEMS must maximize total units to 5 within ₹500, got units=$units total=${out.totalCost}", 5, units)
        assertTrue("totalCost must not exceed 500", out.totalCost <= 500)
        assertEquals("remaining must equal 500-total", 500 - out.totalCost, out.remainingBalance)
        val sumLines = out.selectedItems.sumOf { it.unitPrice * it.plannedQuantity }
        assertEquals("line items must sum to totalCost", out.totalCost, sumLines)
    }

    @Test
    fun `MAX_ITEMS selects all 15 cheap items when they all fit within 500`() = runTest {
        // 15 items at ₹32 each = ₹480 total, all under ₹500. MAX_ITEMS must select ALL 15 (no hidden cap).
        val items = (1..15).map { req(it.toLong(), price = 3200, qty = 1) }
        val reqRepo = FakeRequirementRepository(items)
        val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = PlanStrategy.MAX_ITEMS)
        assertEquals("MAX_ITEMS must select all 15 fitting items, got ${out.selectedItems.size}", 15, out.selectedItems.size)
        assertEquals(480, out.totalCost)
        assertEquals(20, out.remainingBalance)
    }

    @Test
    fun `MAX_ITEMS boundary - 11 items of 45 rupees fits 495 but 12th does not`() = runTest {
        // 11 x ₹45 = ₹495 (11 items), a 12th ₹45 would be ₹540 > 500. Expect 11 items, total 495.
        val items = (1..15).map { req(it.toLong(), price = 4500, qty = 1) }
        val reqRepo = FakeRequirementRepository(items)
        val out = uc(reqRepo, balancePaise = 100000L).execute(overrideBalance = 50000L, strategy = PlanStrategy.MAX_ITEMS)
        assertEquals("MAX_ITEMS should select exactly 11 x ₹45 = ₹495, got ${out.selectedItems.size} total ${out.totalCost}", 11, out.selectedItems.size)
        assertEquals(495, out.totalCost)
        assertEquals(5, out.remainingBalance)
    }
}