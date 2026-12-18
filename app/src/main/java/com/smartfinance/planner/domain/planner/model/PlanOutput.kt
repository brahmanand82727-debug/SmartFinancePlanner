package com.smartfinance.planner.domain.planner.model

import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority

data class PlanOutput(
    val strategy: PlanStrategy,
    val selectedItems: List<SelectedItem>,
    val totalCost: Int,
    val remainingBalance: Int,
    val explanation: String,
    val perItemReasons: Map<Long, String>
)

data class SelectedItem(
    val requirementId: Long,
    val name: String,
    val plannedQuantity: Int,
    val unitPrice: Int,
    val priority: Priority,
    val needWant: NeedWant
)