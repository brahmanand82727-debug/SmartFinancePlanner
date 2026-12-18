package com.smartfinance.planner.domain.balance.model

data class Balance(
    val currentAmount: Long,
    val lastUpdated: Long,
    val useTransactionLedger: Boolean
)