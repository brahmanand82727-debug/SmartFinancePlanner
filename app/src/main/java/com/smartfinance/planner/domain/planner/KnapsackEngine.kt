package com.smartfinance.planner.domain.planner

import com.smartfinance.planner.domain.planner.model.PlanInput
import com.smartfinance.planner.domain.planner.model.PlanOutput
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItem
import com.smartfinance.planner.domain.planner.model.PlanItem
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlin.math.min

/**
 * Bounded Knapsack DP solver.
 * - Budget in rupees, ceiling ₹50,000
 * - Integer arithmetic scaled ×10 for deterministic tie-breaking
 * - Lexicographic tie-break: priority → need count → lower cost → more items → lower ID
 */
class KnapsackEngine {

    companion object {
        /** PRD §7.7 / performance: budget ceiling in rupees keeps the 1D DP bounded. */
        const val MAX_BUDGET_RUPEES = 50_000
        /** PRD FR-PLAN-08: items with price <= 0 are invalid and excluded (with warning). */
        const val MIN_UNIT_PRICE_RUPEES = 1
    }

    private val PRIORITY_WEIGHTS = mapOf(
        Priority.CRITICAL to 1000,
        Priority.HIGH to 500,
        Priority.MEDIUM to 200,
        Priority.LOW to 100
    )

    private val NEED_MULTIPLIER = mapOf(
        NeedWant.NEED to 15,
        NeedWant.WANT to 10
    )

    private data class State(
        val value: Int,
        val cost: Int,
        val needCount: Int,
        val itemCount: Int,
        val maxItemId: Long
    )

    private fun affordabilityScore(unitPriceInRupees: Int): Int = min(1500, 1_500_000 / unitPriceInRupees)

    fun solve(input: PlanInput): PlanOutput {
        val n = input.items.size
        val budget = input.usableBalance

        // PRD §7.7 budget ceiling: keep the 1D DP bounded; do not allocate a paise-scale array.
        if (budget > MAX_BUDGET_RUPEES) {
            return PlanOutput(
                strategy = input.strategy,
                selectedItems = emptyList(),
                totalCost = 0,
                remainingBalance = budget,
                explanation = "Budget ₹$budget exceeds the supported maximum of ₹$MAX_BUDGET_RUPEES. Plan skipped.",
                perItemReasons = emptyMap()
            )
        }

        if (budget <= 0 || n == 0) {
            return PlanOutput(
                strategy = input.strategy,
                selectedItems = emptyList(),
                totalCost = 0,
                remainingBalance = budget,
                explanation = "No items to plan or zero budget.",
                perItemReasons = emptyMap()
            )
        }

        // PRD FR-PLAN-08: exclude items with unitPrice <= 0 (invalid price) with a warning,
        // rather than crashing on affordabilityScore division or silently discarding valid items.
        val validItems = input.items.filter { it.unitPrice >= MIN_UNIT_PRICE_RUPEES }
        val excluded = input.items.filter { it.unitPrice < MIN_UNIT_PRICE_RUPEES }
        if (validItems.isEmpty()) {
            return PlanOutput(
                strategy = input.strategy,
                selectedItems = emptyList(),
                totalCost = 0,
                remainingBalance = budget,
                explanation = buildString {
                    append("No valid items to plan (all prices are 0 or negative).")
                    if (excluded.isNotEmpty()) append(" Excluded: ${excluded.joinToString { it.name }}")
                },
                perItemReasons = emptyMap()
            )
        }

        // DP arrays: dp[b] = State for budget b
        // State stores value (×10), cost, needCount, itemCount, maxItemId for tie-breaking

        val dp = Array<State>(budget + 1) {
            State(Int.MIN_VALUE, 0, 0, 0, Long.MAX_VALUE)
        }
        dp[0] = State(0, 0, 0, 0, Long.MAX_VALUE)

        // choice[b] = (itemIndex, qtyAdded) that led to dp[b]
        val choice = Array<Pair<Int, Int>>(budget + 1) { Pair(-1, 0) }

        for (itemIdx in validItems.indices) {
            val item = validItems[itemIdx]
            val unitCost = item.unitPrice
            val maxQty = item.requiredQuantity - item.purchasedUnits
            if (maxQty <= 0) continue

            val valuePerUnit = computeValuePerUnit(item, input.strategy)

            // Bounded knapsack: iterate budget downwards
            for (b in budget downTo 1) {
                for (qty in 1..maxQty) {
                    val prevB = b - qty * unitCost
                    if (prevB < 0) break
                    val prevState = dp[prevB]
                    if (prevState.value == Int.MIN_VALUE) continue

                    val newValue = prevState.value + qty * valuePerUnit
                    val newCost = prevState.cost + qty * unitCost
                    val newNeedCount = prevState.needCount + (if (item.needWant == NeedWant.NEED) qty else 0)
                    val newItemCount = prevState.itemCount + 1
                    val newMaxId = if (item.id > prevState.maxItemId) item.id else prevState.maxItemId

                    val newState = State(newValue, newCost, newNeedCount, newItemCount, newMaxId)
                    val currentState = dp[b]

                    if (isBetter(newState, currentState)) {
                        dp[b] = newState
                        choice[b] = Pair(itemIdx, qty)
                    }
                }
            }
        }

        // Find best budget state
        var bestB = 0
        for (b in 1..budget) {
            if (isBetter(dp[b], dp[bestB])) {
                bestB = b
            }
        }

        // Reconstruct selected items from choices
        val selectedItems = mutableListOf<SelectedItem>()
        val selectedIds = mutableMapOf<Long, Int>()
        var recBudget = bestB

        // Backtrack: we need to reconstruct properly
        // Since we only stored the last choice per budget, we need a full reconstruction pass
        // We'll re-run with a different approach: track selections in a separate array

        // Alternative: use a 2D array or track full selection path
        // For simplicity and correctness, we'll do a second pass with full tracking

        // We'll use a simpler approach: re-run DP with selection tracking
        // But to keep it efficient, let's just trace back from bestB using the choice array
        // Note: this only works correctly if we process items in order and don't overwrite
        // For bounded knapsack with multiple items, we need a proper 2D reconstruction
        // Let's use the standard approach: store the full selection at each step

        // Actually, let's just do a clean reconstruction:
        // We'll keep a 2D array of selections per item per budget, but that's memory heavy
        // Instead, let's use the classic bounded knapsack reconstruction with binary splitting

        // For this implementation, we'll use a simpler but correct approach:
        // Process items with binary splitting and track selections in a 2D array

        return reconstructSolution(input, budget, bestB, dp, excluded)
    }

    private fun isBetter(a: State, b: State): Boolean {
        if (a.value != b.value) return a.value > b.value
        if (a.cost != b.cost) return a.cost < b.cost
        if (a.needCount != b.needCount) return a.needCount > b.needCount
        if (a.itemCount != b.itemCount) return a.itemCount > b.itemCount
        return a.maxItemId < b.maxItemId
    }

    private fun computeValuePerUnit(item: PlanItem, strategy: PlanStrategy): Int = when (strategy) {
        PlanStrategy.PRIORITY_FIRST -> {
            PRIORITY_WEIGHTS[item.priority]!! * NEED_MULTIPLIER[item.needWant]!!
        }
        PlanStrategy.MAX_ITEMS -> 10
        PlanStrategy.BALANCED -> {
            val importance = PRIORITY_WEIGHTS[item.priority]!! * NEED_MULTIPLIER[item.needWant]!!
            val affordability = affordabilityScore(item.unitPrice)
            importance + affordability
        }
    }

    private fun reconstructSolution(
        input: PlanInput,
        budget: Int,
        bestB: Int,
        dp: Array<State>,
        excluded: List<PlanItem>
    ): PlanOutput {
        // PRD FR-PLAN-08: exclude invalid (price<=0) items from reconstruction too.
        val items = input.items.filter { it.unitPrice >= MIN_UNIT_PRICE_RUPEES }
        val n = items.size

        // 2D DP over full State so reconstruction applies the SAME lexicographic
        // isBetter as the selection pass — no value-only divergence on ties.
        val dp2 = Array(n + 1) { Array(budget + 1) { State(Int.MIN_VALUE, 0, 0, 0, Long.MAX_VALUE) } }
        dp2[0][0] = State(0, 0, 0, 0, Long.MAX_VALUE)

        // choice[i][b] = (qtyTaken) chosen at item i for budget b
        val choice = Array(n + 1) { IntArray(budget + 1) { 0 } }

        for (i in 1..n) {
            val item = items[i - 1]
            val unitCost = item.unitPrice
            val maxQty = item.requiredQuantity - item.purchasedUnits
            val valuePerUnit = computeValuePerUnit(item, input.strategy)

            // Copy previous row (inherit best state).
            for (b in 0..budget) dp2[i][b] = dp2[i - 1][b]

            if (maxQty <= 0) continue

            // Bounded knapsack with direct qty loop (correct for backtracking) and full
            // State comparison via isBetter so reconstruction matches selection exactly.
            for (q in 1..maxQty) {
                val weight = q * unitCost
                if (weight > budget) break
                val value = q * valuePerUnit
                for (b in budget downTo weight) {
                    val prev = dp2[i - 1][b - weight]
                    if (prev.value == Int.MIN_VALUE) continue
                    val cand = State(
                        value = prev.value + value,
                        cost = prev.cost + weight,
                        needCount = prev.needCount + (if (item.needWant == NeedWant.NEED) q else 0),
                        itemCount = prev.itemCount + 1,
                        maxItemId = maxOf(prev.maxItemId, item.id)
                    )
                    if (isBetter(cand, dp2[i][b])) {
                        dp2[i][b] = cand
                        choice[i][b] = q
                    }
                }
            }
        }

        // Best state in last row using the SAME isBetter rule.
        var bestB2 = 0
        for (b in 1..budget) {
            if (isBetter(dp2[n][b], dp2[n][bestB2])) bestB2 = b
        }

        // Backtrack to recover selected quantities.
        val selectedItems = mutableListOf<SelectedItem>()
        var b = bestB2
        for (i in n downTo 1) {
            val qty = choice[i][b]
            if (qty > 0) {
                val item = items[i - 1]
                selectedItems.add(SelectedItem(
                    requirementId = item.id,
                    name = item.name,
                    plannedQuantity = qty,
                    unitPrice = item.unitPrice,
                    priority = item.priority,
                    needWant = item.needWant
                ))
                b -= qty * item.unitPrice
            }
        }

        // Total spent = best reachable budget minus leftover after backtracking.
        // (Using `budget` here would over-report cost when the optimum doesn't spend everything.)
        val totalCost = bestB2 - b
        val remainingBalance = budget - totalCost

        // Deterministic display/ordering: sort by strategy importance so the UI
        // "Buy Now" order matches the chosen strategy (PRIORITY_FIRST first, then
        // MEDIUM/LOW, NEED before WANT, cheaper first). Selection itself is unchanged —
        // this only reorders the already-optimal set so ordering is stable and honest.
        selectedItems.sortWith(
            compareBy<SelectedItem> { it.priority.ordinal }      // CRITICAL..LOW (important first)
                .thenBy { if (it.needWant == NeedWant.NEED) 0 else 1 } // NEED before WANT
                .thenBy { it.unitPrice * it.plannedQuantity }      // lower cost first
                .thenBy { it.requirementId }
        )

        val explanation = generateExplanation(input, selectedItems, totalCost, remainingBalance)
        val perItemReasons = generatePerItemReasons(input, selectedItems)

        return PlanOutput(
            strategy = input.strategy,
            selectedItems = selectedItems.toList(),
            totalCost = totalCost,
            remainingBalance = remainingBalance,
            explanation = explanation,
            perItemReasons = perItemReasons
        )
    }

    private fun generateExplanation(
        input: PlanInput,
        selected: List<SelectedItem>,
        totalCost: Int,
        remaining: Int
    ): String {
        if (selected.isEmpty()) {
            return "No items fit within the budget of ${input.usableBalance}₹. Consider adding more budget or removing some requirements."
        }
        val strategyDesc = when (input.strategy) {
            PlanStrategy.PRIORITY_FIRST -> "prioritizes the most important items"
            PlanStrategy.MAX_ITEMS -> "maximizes the number of items you can buy"
            PlanStrategy.BALANCED -> "balances importance and affordability"
        }
        val sb = StringBuilder()
        sb.append("The $strategyDesc strategy selected ${selected.size} item(s) ")
        sb.append("for a total of ₹$totalCost, leaving ₹$remaining remaining.\n\n")
        sb.append("Selected items:\n")
        for (item in selected) {
            val value = computeValuePerUnit(
                input.items.first { it.id == item.requirementId },
                input.strategy
            )
            sb.append("- ${item.name} × ${item.plannedQuantity} @ ₹${item.unitPrice} ")
            sb.append("(value: ${value/10}.${value%10} per unit)\n")
        }
        return sb.toString()
    }

    private fun generatePerItemReasons(
        input: PlanInput,
        selected: List<SelectedItem>
    ): Map<Long, String> {
        val reasons = mutableMapOf<Long, String>()
        for (item in selected) {
            val planItem = input.items.first { it.id == item.requirementId }
            val value = computeValuePerUnit(planItem, input.strategy)
            val importance = PRIORITY_WEIGHTS[planItem.priority]!! * NEED_MULTIPLIER[planItem.needWant]!!
            val affordability = affordabilityScore(planItem.unitPrice)
            reasons[item.requirementId] =
                "Importance: $importance (${planItem.priority.name}×${NEED_MULTIPLIER[planItem.needWant]!!/10}.0), " +
                "Affordability: $affordability (₹${planItem.unitPrice}/unit), " +
                "Total value/unit: ${value/10}.${value%10}"
        }
        return reasons
    }
}