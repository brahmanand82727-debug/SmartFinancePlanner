package com.smartfinance.planner.domain.planner.model

import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority

data class PlanInput(
    val usableBalance: Int,
    val items: List<PlanItem>,
    val strategy: PlanStrategy
)

data class PlanItem(
    val id: Long,
    val name: String,
    val unitPrice: Int,
    val requiredQuantity: Int,
    val purchasedUnits: Int,
    val priority: Priority,
    val needWant: NeedWant
)

enum class PlanStrategy { PRIORITY_FIRST, MAX_ITEMS, BALANCED }