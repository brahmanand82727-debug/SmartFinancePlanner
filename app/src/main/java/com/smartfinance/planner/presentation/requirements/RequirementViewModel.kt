package com.smartfinance.planner.presentation.requirements

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.requirements.model.Requirement
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class RequirementViewModel @Inject constructor(
    private val requirementRepo: RequirementRepository
) : ViewModel() {

    var requirements by mutableStateOf<List<Requirement>>(emptyList())
        private set

    var filterStatus: String? = null
        private set

    var sortBy: String = "priority"
        private set

    init {
        loadRequirements()
    }

    fun loadRequirements() {
        viewModelScope.launch {
            val allReqs = requirementRepo.observeAll().first()
            val filtered = when (val status = filterStatus) {
                null -> allReqs
                else -> allReqs.filter { it.status.name == status.uppercase() }
            }
            val sorted = when (sortBy) {
                "name" -> filtered.sortedBy { it.name }
                "price" -> filtered.sortedByDescending { it.expectedPrice }
                "category" -> filtered.sortedBy { it.category }
                else -> filtered.sortedByDescending { it.priority.ordinal }
            }
            requirements = sorted
        }
    }

    fun setFilter(status: String?) {
        filterStatus = status
        loadRequirements()
    }

    fun setSort(sort: String) {
        sortBy = sort
        loadRequirements()
    }

    /** Test/preview helper: inject the full list synchronously (bypasses the async repo load). */
    fun seedRequirements(list: List<Requirement>) {
        requirements = list
        filterStatus = null
        sortBy = "priority"
    }

    companion object {
        /** Pure search filter (static, testable): matches name, category or status. */
        fun filterRequirements(list: List<Requirement>, query: String): List<Requirement> {
            val q = query.trim().lowercase()
            if (q.isEmpty()) return list
            return list.filter {
                it.name.contains(q, ignoreCase = true) ||
                it.category.contains(q, ignoreCase = true) ||
                it.status.name.contains(q, ignoreCase = true)
            }
        }
    }

    suspend fun addRequirement(requirement: Requirement): Result<Long> {
        return try {
            val id = requirementRepo.insert(requirement)
            Result.Success(id)
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Failed to add requirement")
        }
    }

    suspend fun updateRequirement(requirement: Requirement): Result<Unit> {
        return try {
            requirementRepo.update(requirement)
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Failed to update requirement")
        }
    }

    suspend fun deleteRequirement(id: Long): Result<Unit> {
        requirementRepo.delete(id)
        loadRequirements()
        return Result.Success(Unit)
    }
}