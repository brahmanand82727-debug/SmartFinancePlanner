package com.smartfinance.planner.domain.backup

import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.domain.planner.model.PlanType
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.serialization.Serializable

/**
 * Version 1 lossless JSON backup DTO. Every money value is a [Long] in paise
 * (integer math only — never Float/Double).
 */
@Serializable
data class BackupPayload(
    val backupVersion: Int,
    val exportedAt: Long,
    val balance: BalanceBackupDto?,
    val requirements: List<RequirementBackupDto>,
    val transactions: List<TransactionBackupDto>,
    val planResults: List<PlanResultBackupDto>
)

@Serializable
data class BalanceBackupDto(
    val id: Int,
    val currentAmount: Long,
    val lastUpdated: Long,
    val useTransactionLedger: Boolean
)

@Serializable
data class RequirementBackupDto(
    val id: Long,
    val name: String,
    val expectedPrice: Long,
    val quantity: Int,
    val purchasedUnits: Int,
    val category: String,
    val priority: Priority,
    val needWant: NeedWant,
    val desiredDate: Long?,
    val notes: String?,
    val status: RequirementStatus,
    val createdAt: Long,
    val updatedAt: Long
)

@Serializable
data class TransactionBackupDto(
    val id: Long,
    val type: TransactionType,
    val amount: Long,
    val category: String,
    val description: String?,
    val date: Long,
    val linkedRequirementId: Long?,
    val createdAt: Long
)

@Serializable
data class PlanResultBackupDto(
    val id: Long,
    val planType: PlanType,
    val inputBalance: Long,
    val selectedItemIds: String,
    val totalCost: Long,
    val remainingBalance: Long,
    val explanation: String,
    val createdAt: Long
)

object BackupVersions {
    const val CURRENT = 1
}