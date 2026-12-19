package com.smartfinance.planner.domain.planner

import com.smartfinance.planner.domain.planner.model.PlanInput
import com.smartfinance.planner.domain.planner.model.PlanItem
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class KnapsackEngineTest {

    private val engine = KnapsackEngine()

    private fun item(
        id: Long,
        price: Int,
        qty: Int,
        purchased: Int = 0,
        priority: Priority = Priority.MEDIUM,
        need: NeedWant = NeedWant.NEED
    ) = PlanItem(
        id = id,
        name = "item$id",
        unitPrice = price,
        requiredQuantity = qty,
        purchasedUnits = purchased,
        priority = priority,
        needWant = need
    )

    // ---------- Basic correctness ----------

    @Test
    fun `priority_first selects highest priority weight within budget`() {
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(
                item(1, price = 40, qty = 1, priority = Priority.LOW),
                item(2, price = 40, qty = 1, priority = Priority.CRITICAL)
            ),
            strategy = PlanStrategy.PRIORITY_FIRST
        )
        val out = engine.solve(input)
        // Both fit within 100 (40+40=80); PRIORITY_FIRST picks the critical one and the affordable low one.
        assertEquals(setOf(1L, 2L), out.selectedItems.map { it.requirementId }.toSet())
        assertEquals(80, out.totalCost)
        assertEquals(20, out.remainingBalance)
    }

    @Test
    fun `max_items selects as many distinct items as fit`() {
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(
                item(1, price = 30, qty = 1),
                item(2, price = 30, qty = 1),
                item(3, price = 30, qty = 1),
                item(4, price = 30, qty = 1)
            ),
            strategy = PlanStrategy.MAX_ITEMS
        )
        val out = engine.solve(input)
        assertEquals(3, out.selectedItems.size) // 3*30=90 <= 100, 4*30=120 > 100
        assertEquals(90, out.totalCost)
    }

    @Test
    fun `balanced selects cheap high-value items prioritizing affordability`() {
        // Two cheap items vs one expensive; BALANCED value = importance + affordability.
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(
                item(1, price = 20, qty = 1, priority = Priority.LOW),
                item(2, price = 20, qty = 1, priority = Priority.LOW),
                item(3, price = 90, qty = 1, priority = Priority.CRITICAL)
            ),
            strategy = PlanStrategy.BALANCED
        )
        val out = engine.solve(input)
        // affordabilityScore(20)=min(1500,1500000/20=75000)=1500; importance(LOW,NEED)=100*15=1500 => value 3000 each.
        // item3: importance(CRITICAL,NEED)=1000*15=15000; affordability=min(1500,1500000/90)=1500 => 16500.
        // Budget 100: best is item3 alone (cost 90) OR item1+item2 (cost 40, value 6000). item3 value 16500 wins.
        assertEquals(listOf(3L), out.selectedItems.map { it.requirementId })
        assertEquals(90, out.totalCost)
    }

    // ---------- Bounded partial quantities ----------

    @Test
    fun `bounded quantity buys up to max qty of one item`() {
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(item(1, price = 10, qty = 5)),
            strategy = PlanStrategy.PRIORITY_FIRST
        )
        val out = engine.solve(input)
        assertEquals(5, out.selectedItems.single().plannedQuantity) // 5*10=50 <=100
        assertEquals(50, out.totalCost)
    }

    @Test
    fun `bounded partial quantity capped by budget not max qty`() {
        val input = PlanInput(
            usableBalance = 25,
            items = listOf(item(1, price = 10, qty = 5)),
            strategy = PlanStrategy.PRIORITY_FIRST
        )
        val out = engine.solve(input)
        assertEquals(2, out.selectedItems.single().plannedQuantity) // floor(25/10)=2
        assertEquals(20, out.totalCost)
    }

    @Test
    fun `remaining units subtracted from available quantity`() {
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(item(1, price = 10, qty = 5, purchased = 3)),
            strategy = PlanStrategy.PRIORITY_FIRST
        )
        val out = engine.solve(input)
        assertEquals(2, out.selectedItems.single().plannedQuantity) // only 2 remaining
        assertEquals(20, out.totalCost)
    }

    // ---------- Tie-breaking consistency (selection vs reconstruction) ----------

    @Test
    fun `tie-breaking selection and reconstruction agree on equal value items`() {
        // Two identical cheap items; tie should resolve deterministically (lower maxItemId tie-break
        // means the DP prefers the state with lower maxItemId, but both give 1 item). Ensure the
        // reconstructed items equal what the score DP would choose and that cost/value are consistent.
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(
                item(10, price = 25, qty = 1),
                item(20, price = 25, qty = 1)
            ),
            strategy = PlanStrategy.MAX_ITEMS
        )
        val out = engine.solve(input)
        // MAX_ITEMS with 2 identical affordable items and budget 100 picks BOTH (2*25=50<=100).
        assertEquals(setOf(10L, 20L), out.selectedItems.map { it.requirementId }.toSet())
        assertEquals(50, out.totalCost)
        // Deterministic: exactly the two items selected, total consistent.
        assertEquals(50, out.selectedItems.sumOf { it.unitPrice * it.plannedQuantity })
    }

    @Test
    fun `reconstructed totalCost equals sum of selected quantities times price`() {
        val input = PlanInput(
            usableBalance = 137,
            items = listOf(
                item(1, price = 13, qty = 4),
                item(2, price = 29, qty = 3),
                item(3, price = 7, qty = 6)
            ),
            strategy = PlanStrategy.BALANCED
        )
        val out = engine.solve(input)
        val sum = out.selectedItems.sumOf { it.plannedQuantity * it.unitPrice }
        assertEquals(sum, out.totalCost)
        assertTrue(out.totalCost <= input.usableBalance) // never exceed budget
        // Reconstruction must be internally consistent (remaining = budget - totalCost).
        assertEquals(input.usableBalance - out.totalCost, out.remainingBalance)
    }

    // ---------- Edge cases ----------

    @Test
    fun `zero budget returns empty plan without crash`() {
        val out = engine.solve(PlanInput(0, listOf(item(1, 10, 1)), PlanStrategy.BALANCED))
        assertTrue(out.selectedItems.isEmpty())
        assertEquals(0, out.totalCost)
        assertEquals(0, out.remainingBalance)
    }

    @Test
    fun `empty item list returns empty plan`() {
        val out = engine.solve(PlanInput(100, emptyList(), PlanStrategy.PRIORITY_FIRST))
        assertTrue(out.selectedItems.isEmpty())
        assertEquals(100, out.remainingBalance)
    }

    @Test
    fun `unit price greater than budget excludes it`() {
        val input = PlanInput(
            usableBalance = 10,
            items = listOf(item(1, price = 50, qty = 3), item(2, price = 5, qty = 1)),
            strategy = PlanStrategy.MAX_ITEMS
        )
        val out = engine.solve(input)
        assertTrue(out.selectedItems.none { it.requirementId == 1L })
        assertEquals(5, out.totalCost)
    }

    @Test
    fun `zero price item does not crash and is excluded`() {
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(item(1, price = 0, qty = 5), item(2, price = 10, qty = 1)),
            strategy = PlanStrategy.BALANCED
        )
        val out = engine.solve(input) // must not throw (no div-by-zero)
        assertTrue(out.selectedItems.none { it.requirementId == 1L })
        assertEquals(10, out.totalCost)
    }

    @Test
    fun `all zero price items yields empty plan with explanation`() {
        val out = engine.solve(PlanInput(100, listOf(item(1, 0, 3), item(2, -5, 2)), PlanStrategy.PRIORITY_FIRST))
        assertTrue(out.selectedItems.isEmpty())
        assertTrue(out.explanation.contains("valid", ignoreCase = true))
    }

    @Test
    fun `budget above ceiling is rejected without allocating huge array`() {
        val out = engine.solve(PlanInput(KnapsackEngine.MAX_BUDGET_RUPEES + 1, listOf(item(1, 10, 5)), PlanStrategy.BALANCED))
        assertTrue(out.selectedItems.isEmpty())
        assertTrue(out.explanation.contains("maximum", ignoreCase = true))
    }

    @Test
    fun `budget exactly at ceiling is allowed`() {
        val out = engine.solve(PlanInput(KnapsackEngine.MAX_BUDGET_RUPEES, listOf(item(1, 10, 3)), PlanStrategy.PRIORITY_FIRST))
        assertEquals(30, out.totalCost)
    }

    @Test
    fun `negative price item is excluded not crashing`() {
        val input = PlanInput(
            usableBalance = 100,
            items = listOf(item(1, price = -3, qty = 2), item(2, price = 20, qty = 1)),
            strategy = PlanStrategy.MAX_ITEMS
        )
        val out = engine.solve(input)
        assertTrue(out.selectedItems.none { it.requirementId == 1L })
        assertEquals(20, out.totalCost)
    }
}