package com.smartfinance.planner.presentation.requirements

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.requirements.model.Requirement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class RequirementViewModel @Inject constructor(
    private val requirementRepo: RequirementRepository
) : ViewModel() {

    /**
     * Displayed list: repository source (live) combined with filter+sort state,
     * so it updates REACTIVELY on any add/update/delete AND on filter/sort changes
     * — no screen reopen and no manual reload needed. (Phase 9.1 P1.)
     */
    var requirements by mutableStateOf<List<Requirement>>(emptyList())
        private set

    var filterStatus: String? = null
        private set

    var sortBy: String = "priority"
        private set

    private val filterFlow = MutableStateFlow<String?>(null)
    private val sortFlow = MutableStateFlow("priority")

    init {
        viewModelScope.launch {
            combine(requirementRepo.observeAll(), filterFlow, sortFlow) { list, filter, sort ->
                applyFilterAndSort(list, filter, sort)
            }
                .distinctUntilChanged()
                .collect { requirements = it }
        }
    }

    /** Single source of truth for filter+sort; shared by the collector and seedRequirements. */
    private fun applyFilterAndSort(
        list: List<Requirement>,
        filter: String?,
        sort: String
    ): List<Requirement> {
        val filtered = when (filter) {
            null -> list
            else -> list.filter { it.status.name == filter.uppercase() }
        }
        return when (sort) {
            "name" -> filtered.sortedBy { it.name }
            "price" -> filtered.sortedByDescending { it.expectedPrice }
            "category" -> filtered.sortedBy { it.category }
            else -> filtered.sortedByDescending { it.priority.ordinal }
        }
    }

    fun setFilter(status: String?) {
        filterStatus = status
        filterFlow.value = status // re-applies filter+sort reactively
    }

    fun setSort(sort: String) {
        sortBy = sort
        sortFlow.value = sort // re-applies filter+sort reactively
    }

    /** Test/preview helper: inject the full list synchronously (bypasses the async repo load). */
    fun seedRequirements(list: List<Requirement>) {
        requirements = applyFilterAndSort(list, null, "priority")
        filterStatus = null
        sortBy = "priority"
        filterFlow.value = null
        sortFlow.value = "priority"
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
        return try {
            requirementRepo.delete(id)
            // The combined Flow updates `requirements` reactively; no manual reload needed.
            Result.Success(Unit)
        } catch (e: Exception) {
            Result.Failure(e.message ?: "Failed to delete requirement")
        }
    }
}
