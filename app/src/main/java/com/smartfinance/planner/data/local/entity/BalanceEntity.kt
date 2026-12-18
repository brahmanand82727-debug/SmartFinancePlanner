package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "balance")
data class BalanceEntity(
    @PrimaryKey val id: Int = 1,
    val currentAmount: Long = 0,
    val lastUpdated: Long = 0,
    val useTransactionLedger: Boolean = true
)