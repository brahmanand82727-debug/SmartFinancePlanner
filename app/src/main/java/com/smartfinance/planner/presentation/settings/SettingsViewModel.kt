package com.smartfinance.planner.presentation.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.core.Result
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    var isDarkTheme by mutableStateOf(false)
        private set

    fun toggleTheme() {
        isDarkTheme = !isDarkTheme
    }

    fun exportJson(): Result<String> {
        return Result.Success("export.json")
    }

    fun exportCsv(): Result<String> {
        return Result.Success("export.csv")
    }

    fun importJson(): Result<Unit> {
        return Result.Success(Unit)
    }

    fun deleteAllData(): Result<Unit> {
        return Result.Success(Unit)
    }
}