package com.smartfinance.planner.domain.planner.model

import kotlinx.serialization.Serializable

@Serializable
data class SelectedItemQty(
    val requirementId: Long,
    val plannedQuantity: Int,
    val actualQuantity: Int,
    val unitPrice: Int
)