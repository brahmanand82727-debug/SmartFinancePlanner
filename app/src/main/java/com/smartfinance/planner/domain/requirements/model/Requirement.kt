package com.smartfinance.planner.domain.requirements.model

import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus

data class Requirement(
    val id: Long = 0,
    val name: String,
    val expectedPrice: Long,
    val quantity: Int = 1,
    val purchasedUnits: Int = 0,
    val category: String,
    val priority: Priority,
    val needWant: NeedWant,
    val desiredDate: Long? = null,
    val notes: String? = null,
    val status: RequirementStatus = RequirementStatus.PLANNED,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val remainingQuantity: Int get() = quantity - purchasedUnits
    val totalExpectedPrice: Long get() = expectedPrice * quantity
    val isFullyPurchased: Boolean get() = purchasedUnits >= quantity
}