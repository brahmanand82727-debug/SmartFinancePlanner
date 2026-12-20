package com.smartfinance.planner.presentation.requirements

import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RequirementViewModelSearchTest {

    private fun sample(): List<Requirement> = listOf(
        Requirement(id = 1L, name = "Laptop Stand", expectedPrice = 150000, quantity = 1, purchasedUnits = 0,
            category = "Electronics", priority = Priority.HIGH, needWant = NeedWant.NEED, status = RequirementStatus.PLANNED),
        Requirement(id = 2L, name = "Coffee Beans", expectedPrice = 80000, quantity = 1, purchasedUnits = 0,
            category = "Groceries", priority = Priority.LOW, needWant = NeedWant.WANT, status = RequirementStatus.PLANNED),
        Requirement(id = 3L, name = "Monitor", expectedPrice = 300000, quantity = 1, purchasedUnits = 0,
            category = "Electronics", priority = Priority.MEDIUM, needWant = NeedWant.WANT, status = RequirementStatus.RECOMMENDED),
    )

    @Test
    fun empty_query_returns_all() {
        assertEquals(3, RequirementViewModel.filterRequirements(sample(), "").size)
        assertEquals(3, RequirementViewModel.filterRequirements(sample(), "   ").size)
    }

    @Test
    fun search_by_name_is_case_insensitive() {
        assertEquals(listOf(2L), RequirementViewModel.filterRequirements(sample(), "COFFEE").map { it.id })
        assertEquals(listOf(2L), RequirementViewModel.filterRequirements(sample(), "coffee").map { it.id })
        assertEquals(listOf(2L), RequirementViewModel.filterRequirements(sample(), " coffee ").map { it.id })
    }

    @Test
    fun search_by_category_and_status() {
        assertEquals(listOf(1L, 3L), RequirementViewModel.filterRequirements(sample(), "electronics").map { it.id }.sorted())
        assertEquals(listOf(3L), RequirementViewModel.filterRequirements(sample(), "recommended").map { it.id })
    }

    @Test
    fun no_match_returns_empty() {
        assertTrue(RequirementViewModel.filterRequirements(sample(), "zzz").isEmpty())
    }

    @Test
    fun filter_then_search_composes() {
        val filtered = RequirementViewModel.filterRequirements(sample(), "electronics")
        assertEquals(listOf(1L, 3L), filtered.map { it.id }.sorted())
        val searched = RequirementViewModel.filterRequirements(filtered, "stand")
        assertEquals(listOf(1L), searched.map { it.id })
    }
}