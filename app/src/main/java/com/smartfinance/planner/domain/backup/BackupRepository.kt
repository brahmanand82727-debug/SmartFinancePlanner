package com.smartfinance.planner.domain.backup

import com.smartfinance.planner.core.Result

interface BackupRepository {
    suspend fun exportJson(): Result<String>
    suspend fun exportRequirementsCsv(): Result<String>
    suspend fun exportTransactionsCsv(): Result<String>
    suspend fun importJson(jsonText: String, mode: ImportMode): Result<Unit>
    suspend fun deleteAllData(): Result<Unit>
}

enum class ImportMode { REPLACE, MERGE }