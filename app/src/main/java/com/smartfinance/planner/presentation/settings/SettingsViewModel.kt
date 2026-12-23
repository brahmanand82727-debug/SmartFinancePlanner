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
import com.smartfinance.planner.data.updater.UpdateCheckResult
import com.smartfinance.planner.data.updater.UpdateChecker
import com.smartfinance.planner.domain.backup.BackupRepository
import com.smartfinance.planner.domain.backup.ImportMode
import dagger.hilt.android.lifecycle.HiltViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val backupRepository: BackupRepository,
    private val prefs: SharedPreferences,
    private val updateChecker: UpdateChecker
) : ViewModel() {

    var isDarkTheme by mutableStateOf(prefs.getBoolean(AppPrefs.KEY_DARK_THEME, false))
        private set

    var isBusy by mutableStateOf(false)
        private set

    var statusMessage by mutableStateOf<String?>(null)
    var errorMessage by mutableStateOf<String?>(null)

    // In-app update state (observed by SettingsScreen; banner can reuse).
    var updateMessage by mutableStateOf<String?>(null)
        private set
    var updateAvailableVersion by mutableStateOf<String?>(null)
        private set
    var isCheckingUpdate by mutableStateOf(false)
        private set
    var isInstallingUpdate by mutableStateOf(false)
        private set

    /** Check for a newer release; sets updateMessage / updateAvailableVersion. */
    fun checkForUpdates() {
        isCheckingUpdate = true
        updateMessage = null
        updateAvailableVersion = null
        viewModelScope.launch {
            try {
                when (val result = updateChecker.check()) {
                    is UpdateCheckResult.UpToDate ->
                        updateMessage = "You're up to date (${result.currentVersionName})"
                    is UpdateCheckResult.UpdateAvailable -> {
                        updateAvailableVersion = result.release.versionName
                        updateMessage = "New version ${result.release.versionName} available"
                    }
                    is UpdateCheckResult.Failed ->
                        updateMessage = "Update check failed: ${result.reason}"
                }
            } finally {
                isCheckingUpdate = false
            }
        }
    }

    /** Download (verify SHA-256) and launch the installer prompt for the update. */
    fun downloadAndInstallUpdate() {
        val version = updateAvailableVersion ?: return
        isInstallingUpdate = true
        viewModelScope.launch {
            try {
                // Re-check to get the full release info (url/sha/notes).
                val release = when (val r = updateChecker.check()) {
                    is UpdateCheckResult.UpdateAvailable -> r.release
                    else -> { isInstallingUpdate = false; return@launch }
                }
                val apk = updateChecker.downloadAndVerify(release)
                updateChecker.launchInstaller(apk)
                updateMessage = "Starting installer for ${release.versionName}"
            } catch (e: Exception) {
                errorMessage = e.message ?: "Update download failed"
                updateMessage = null
            } finally {
                isInstallingUpdate = false
            }
        }
    }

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