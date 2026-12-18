package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "plan_results",
    indices = [Index(value = ["createdAt"])]
)
data class PlanResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planType: PlanType,
    val inputBalance: Long,
    val selectedItemIds: String,
    val totalCost: Long,
    val remainingBalance: Long,
    val explanation: String,
    val createdAt: Long = System.currentTimeMillis()
)

enum class PlanType { PRIORITY_FIRST, MAX_ITEMS, BALANCED }