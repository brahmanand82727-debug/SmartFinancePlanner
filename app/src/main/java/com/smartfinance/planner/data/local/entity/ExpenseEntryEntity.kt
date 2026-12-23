package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "expense_entries",
    indices = [
        Index(value = ["category"]),
        Index(value = ["timestamp"]),
        Index(value = ["category", "timestamp"])
    ]
)
data class ExpenseEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Long,
    val category: String,
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)
