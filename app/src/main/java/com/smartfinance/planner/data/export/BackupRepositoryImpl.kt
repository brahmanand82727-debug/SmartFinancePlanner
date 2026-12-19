package com.smartfinance.planner.data.export

import com.smartfinance.planner.core.Result
import com.smartfinance.planner.core.onFailure
import com.smartfinance.planner.core.onSuccess
import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.PlanResultDao
import com.smartfinance.planner.data.local.dao.RequirementDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.domain.backup.BackupPayload
import com.smartfinance.planner.domain.backup.BackupRepository
import com.smartfinance.planner.domain.backup.BackupVersions
import com.smartfinance.planner.domain.backup.ImportMode
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import kotlinx.serialization.builtins.ListSerializer

/**
 * Coordinates export/import/delete. All DB mutations happen inside a single
 * [TransactionRunner.inTransaction] using throw-on-abort semantics so Room rolls
 * back on any failure. Validation runs BEFORE any write (0 writes on failure).
 */
class BackupRepositoryImpl(
    private val balanceDao: BalanceDao,
    private val transactionDao: TransactionDao,
    private val requirementDao: RequirementDao,
    private val planResultDao: PlanResultDao,
    private val transactionRunner: TransactionRunner
) : BackupRepository {

    override suspend fun exportJson(): Result<String> = try {
        val payload = BackupPayload(
            backupVersion = BackupVersions.CURRENT,
            exportedAt = System.currentTimeMillis(),
            balance = balanceDao.getBalance()?.let { JsonBackupSerializer.toBalanceDto(it) },
            requirements = requirementDao.getAllRequirements().map { JsonBackupSerializer.toRequirementDto(it) },
            transactions = transactionDao.getAllTransactions().map { JsonBackupSerializer.toTransactionDto(it) },
            planResults = planResultDao.getAllPlanResults().map { JsonBackupSerializer.toPlanResultDto(it) }
        )
        Result.Success(JsonBackupSerializer.export(payload))
    } catch (e: Exception) {
        Result.Failure("Export failed: ${e.message}")
    }

    override suspend fun exportRequirementsCsv(): Result<String> = try {
        Result.Success(CsvExporter.requirementsCsv(requirementDao.getAllRequirements()))
    } catch (e: Exception) {
        Result.Failure("CSV export failed: ${e.message}")
    }

    override suspend fun exportTransactionsCsv(): Result<String> = try {
        Result.Success(CsvExporter.transactionsCsv(transactionDao.getAllTransactions()))
    } catch (e: Exception) {
        Result.Failure("CSV export failed: ${e.message}")
    }

    override suspend fun importJson(jsonText: String, mode: ImportMode): Result<Unit> {
        // 1) Parse + validate BEFORE any write. On failure => 0 writes.
        val parsed = JsonBackupSerializer.parse(jsonText)
        return when (parsed) {
            is Result.Failure -> Result.Failure(parsed.error)
            is Result.Success -> {
                val payload = parsed.value
                try {
                    transactionRunner.inTransaction {
                        when (mode) {
                            ImportMode.REPLACE -> importReplace(payload)
                            ImportMode.MERGE -> importMerge(payload)
                        }
                    }
                    Result.Success(Unit)
                } catch (e: Exception) {
                    Result.Failure("Import failed (rolled back): ${e.message}")
                }
            }
        }
    }

    override suspend fun deleteAllData(): Result<Unit> = try {
        transactionRunner.inTransaction {
            planResultDao.deleteAllPlanResults()
            transactionDao.deleteAllTransactions()
            requirementDao.deleteAllRequirements()
            balanceDao.deleteAllBalance()
        }
        Result.Success(Unit)
    } catch (e: Exception) {
        Result.Failure("Delete failed: ${e.message}")
    }

    private suspend fun importReplace(payload: BackupPayload) {
        // clear all 4 tables (plan_results -> transactions -> requirements -> balance)
        planResultDao.deleteAllPlanResults()
        transactionDao.deleteAllTransactions()
        requirementDao.deleteAllRequirements()
        balanceDao.deleteAllBalance()
        // insert requirements preserving original IDs
        requirementDao.insertRequirements(payload.requirements.map { JsonBackupSerializer.toRequirementEntity(it) })
        // insert transactions preserving original IDs
        transactionDao.insertTransactions(payload.transactions.map { JsonBackupSerializer.toTransactionEntity(it) })
        // insert plan results preserving original IDs
        planResultDao.insertAllPlanResults(payload.planResults.map { JsonBackupSerializer.toPlanResultEntity(it) })
        // insert balance if non-null
        payload.balance?.let { balanceDao.insertBalance(JsonBackupSerializer.toBalanceEntity(it)) }
    }

    private suspend fun importMerge(payload: BackupPayload) {
        // Keep existing records. Insert imported requirements with id=0 (auto-generate)
        // and build oldId -> newId map.
        val idMap = mutableMapOf<Long, Long>()
        val insertedReqIds = requirementDao.insertRequirements(
            payload.requirements.map { JsonBackupSerializer.toRequirementEntity(it.copy(id = 0)) }
        )
        payload.requirements.forEachIndexed { i, old -> idMap[old.id] = insertedReqIds[i] }

        // Insert imported transactions with id=0, remapping linkedRequirementId.
        val txs = payload.transactions.map { old ->
            JsonBackupSerializer.toTransactionEntity(old.copy(id = 0, linkedRequirementId = old.linkedRequirementId?.let { idMap[it] }))
        }
        transactionDao.insertTransactions(txs)

        // Insert imported plan results with id=0, remap requirementId inside selectedItemIds JSON.
        val plans = payload.planResults.map { old ->
            JsonBackupSerializer.toPlanResultEntity(old.copy(id = 0, selectedItemIds = remapSelectedItemIds(old.selectedItemIds, idMap)))
        }
        planResultDao.insertAllPlanResults(plans)

        // Balance: only insert if local row absent; never overwrite existing.
        if (balanceDao.getBalance() == null) {
            payload.balance?.let { balanceDao.insertBalance(JsonBackupSerializer.toBalanceEntity(it.copy(id = 1))) }
        }
    }

    private val selectedItemListSerializer = ListSerializer(SelectedItemQty.serializer())

    private fun remapSelectedItemIds(json: String, idMap: Map<Long, Long>): String {
        if (idMap.isEmpty()) return json
        return try {
            val items = JsonBackupSerializer.decodeListItems<SelectedItemQty>(json, selectedItemListSerializer)
            val remapped = items.map { it.copy(requirementId = idMap[it.requirementId] ?: it.requirementId) }
            JsonBackupSerializer.encodeListItems(remapped, selectedItemListSerializer)
        } catch (e: Exception) {
            json
        }
    }
}