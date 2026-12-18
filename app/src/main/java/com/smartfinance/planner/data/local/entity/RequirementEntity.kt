package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus

@Entity(
    tableName = "requirements",
    indices = [
        Index(value = ["category"]),
        Index(value = ["priority"]),
        Index(value = ["status"]),
        Index(value = ["needWant"])
    ]
)
data class RequirementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
)