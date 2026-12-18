package com.smartfinance.planner.domain.planner.model

import com.smartfinance.planner.domain.planner.model.PlanType

data class PlanResult(
    val id: Long = 0,
    val planType: PlanType,
    val inputBalance: Long,
    val selectedItemIds: String,
    val totalCost: Long,
    val remainingBalance: Long,
    val explanation: String,
    val createdAt: Long = System.currentTimeMillis()
)