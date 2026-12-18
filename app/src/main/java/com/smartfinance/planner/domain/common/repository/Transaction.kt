package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.data.local.entity.TransactionType

data class Transaction(
    val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    val category: String,
    val description: String?,
    val date: Long,
    val linkedRequirementId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)