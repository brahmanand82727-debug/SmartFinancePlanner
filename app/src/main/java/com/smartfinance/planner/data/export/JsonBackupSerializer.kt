package com.smartfinance.planner.data.export

import com.smartfinance.planner.core.Result
import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.domain.backup.BackupPayload
import com.smartfinance.planner.domain.backup.BackupVersions
import com.smartfinance.planner.domain.backup.BalanceBackupDto
import com.smartfinance.planner.domain.backup.PlanResultBackupDto
import com.smartfinance.planner.domain.backup.RequirementBackupDto
import com.smartfinance.planner.domain.backup.TransactionBackupDto
import com.smartfinance.planner.domain.planner.model.PlanType
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.serialization.json.Json

/**
 * Pure, testable JSON backup serializer: build/export, validate, and (de)serialize.
 * All money is Long paise; enums are serialized by their stable names.
 */
object JsonBackupSerializer {

    val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun export(payload: BackupPayload): String = json.encodeToString(BackupPayload.serializer(), payload)

    fun parse(text: String): Result<BackupPayload> = try {
        val payload = json.decodeFromString(BackupPayload.serializer(), text)
        validate(payload)
    } catch (e: Exception) {
        Result.Failure("Malformed JSON backup: ${e.message}")
    }

    fun <T> decodeListItems(text: String, serializer: kotlinx.serialization.KSerializer<List<T>>): List<T> =
        json.decodeFromString(serializer, text)
    fun <T> encodeListItems(items: List<T>, serializer: kotlinx.serialization.KSerializer<List<T>>): String =
        json.encodeToString(serializer, items)

    /**
     * Structural validation BEFORE any database write. Returns Failure with a
     * descriptive message and touches nothing.
     */
    fun validate(payload: BackupPayload): Result<BackupPayload> {
        if (payload.backupVersion != BackupVersions.CURRENT) {
            return Result.Failure("Unsupported backupVersion ${payload.backupVersion} (expected ${BackupVersions.CURRENT})")
        }
        // Enums already deserialize by name; validate money invariants.
        payload.requirements.forEach { r ->
            if (r.expectedPrice < 0) return Result.Failure("Requirement '${r.name}' has negative expectedPrice")
            if (r.quantity <= 0) return Result.Failure("Requirement '${r.name}' has quantity <= 0")
            if (r.purchasedUnits < 0) return Result.Failure("Requirement '${r.name}' has negative purchasedUnits")
        }
        payload.transactions.forEach { t ->
            when (t.type) {
                TransactionType.INCOME, TransactionType.EXPENSE ->
                    if (t.amount < 0) return Result.Failure("Transaction ${t.id} (${t.type}) has negative amount")
                TransactionType.ADJUSTMENT -> { /* signed allowed */ }
            }
        }
        // PlanResult totalCost/remainingBalance/inputBalance are arithmetic; sanity only.
        payload.planResults.forEach { p ->
            if (p.totalCost < 0 || p.remainingBalance < 0 || p.inputBalance < 0)
                return Result.Failure("PlanResult ${p.id} has negative monetary value")
        }
        payload.balance?.let {
            if (it.currentAmount < 0) return Result.Failure("Balance has negative currentAmount")
        }
        return Result.Success(payload)
    }

    fun toBalanceDto(e: BalanceEntity) = BalanceBackupDto(e.id, e.currentAmount, e.lastUpdated, e.useTransactionLedger)
    fun toRequirementDto(e: RequirementEntity) = RequirementBackupDto(
        e.id, e.name, e.expectedPrice, e.quantity, e.purchasedUnits, e.category,
        e.priority, e.needWant, e.desiredDate, e.notes, e.status, e.createdAt, e.updatedAt
    )
    fun toTransactionDto(e: TransactionEntity) = TransactionBackupDto(
        e.id, e.type, e.amount, e.category, e.description, e.date, e.linkedRequirementId, e.createdAt
    )
    fun toPlanResultDto(e: PlanResultEntity) = PlanResultBackupDto(
        e.id, e.planType, e.inputBalance, e.selectedItemIds, e.totalCost, e.remainingBalance, e.explanation, e.createdAt
    )

    fun toBalanceEntity(d: BalanceBackupDto) = BalanceEntity(d.id, d.currentAmount, d.lastUpdated, d.useTransactionLedger)
    fun toRequirementEntity(d: RequirementBackupDto) = RequirementEntity(
        d.id, d.name, d.expectedPrice, d.quantity, d.purchasedUnits, d.category,
        d.priority, d.needWant, d.desiredDate, d.notes, d.status, d.createdAt, d.updatedAt
    )
    fun toTransactionEntity(d: TransactionBackupDto) = TransactionEntity(
        d.id, d.type, d.amount, d.category, d.description, d.date, d.linkedRequirementId, d.createdAt
    )
    fun toPlanResultEntity(d: PlanResultBackupDto) = PlanResultEntity(
        d.id, d.planType, d.inputBalance, d.selectedItemIds, d.totalCost, d.remainingBalance, d.explanation, d.createdAt
    )
}