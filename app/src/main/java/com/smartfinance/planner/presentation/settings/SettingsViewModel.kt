package com.smartfinance.planner.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.core.onFailure
import com.smartfinance.planner.core.onSuccess
import com.smartfinance.planner.di.AppPrefs
import com.smartfinance.planner.domain.backup.BackupRepository
import com.smartfinance.planner.domain.backup.ImportMode
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    private val prefs: SharedPreferences
) : ViewModel() {

    var isDarkTheme by mutableStateOf(prefs.getBoolean(AppPrefs.KEY_DARK_THEME, false))
        private set

    var isBusy by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
    var errorMessage by mutableStateOf<String?>(null)

    fun toggleTheme() {
        isDarkTheme = !isDarkTheme
        prefs.edit().putBoolean(AppPrefs.KEY_DARK_THEME, isDarkTheme).apply()
    }

    fun clearMessages() {
        statusMessage = null
        errorMessage = null
    }

    /** Explicit state-reporting helper so callers never assign UI state fields directly. */
    fun reportExportSuccess(message: String) {
        errorMessage = null
        statusMessage = message
    }

    /** Explicit state-reporting helper for export failures (surfaces real error, never a false success). */
    fun reportExportError(message: String) {
        statusMessage = null
        errorMessage = message
    }

    suspend fun generateJsonBackup(): Result<String> = runAction { backupRepository.exportJson() }
    suspend fun generateRequirementsCsv(): Result<String> = runAction { backupRepository.exportRequirementsCsv() }
    suspend fun generateTransactionsCsv(): Result<String> = runAction { backupRepository.exportTransactionsCsv() }
    suspend fun importJson(jsonText: String, mode: ImportMode): Result<Unit> = runAction { backupRepository.importJson(jsonText, mode) }
    suspend fun deleteAllData(): Result<Unit> = runAction { backupRepository.deleteAllData() }

    private suspend fun <T> runAction(block: suspend () -> Result<T>): Result<T> {
        isBusy = true
        errorMessage = null
        return try {
            val result = block()
            result.onSuccess { statusMessage = "Success" }
                .onFailure { errorMessage = it }
            result
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Unexpected error")
        } finally {
            isBusy = false
        }
    }
}