package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["date"]),
        Index(value = ["category"]),
        Index(value = ["linkedRequirementId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    val category: String,
    val description: String? = null,
    val date: Long,
    val linkedRequirementId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

enum class TransactionType { INCOME, EXPENSE, ADJUSTMENT }