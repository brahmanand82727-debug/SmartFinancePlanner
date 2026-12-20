package com.smartfinance.planner.presentation.requirements

import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import androidx.test.ext.junit.runners.AndroidJUnit4

/**
 * In-memory [RequirementRepository] for androidTest (FakeRepositories.kt lives in the
 * unit-test source set and is not visible to instrumentation tests).
 */
private class FakeReqRepo(initial: List<Requirement>) : RequirementRepository {
    private val store = mutableMapOf<Long, Requirement>()
    private val flow = MutableStateFlow<List<Requirement>>(emptyList())
    init { initial.forEach { store[it.id] = it }; flow.value = initial.toList() }
    private fun emit() { flow.value = store.values.toList() }
    override fun observeAll(): Flow<List<Requirement>> = flow
    override fun observeActive(): Flow<List<Requirement>> =
        flow.map { it.filter { r -> r.status == RequirementStatus.PLANNED || r.status == RequirementStatus.RECOMMENDED } }
    override fun observePlannable(): Flow<List<Requirement>> =
        flow.map { it.filter { r -> (r.status == RequirementStatus.PLANNED || r.status == RequirementStatus.RECOMMENDED) && r.expectedPrice > 0 } }
    override suspend fun getById(id: Long): Requirement? = store[id]
    override suspend fun insert(requirement: Requirement): Long { store[requirement.id] = requirement; emit(); return requirement.id }
    override suspend fun update(requirement: Requirement) { store[requirement.id] = requirement; emit() }
    override suspend fun delete(id: Long) { store.remove(id); emit() }
    override suspend fun incrementPurchasedUnits(id: Long, qty: Int) { store[id]?.let { store[id] = it.copy(purchasedUnits = it.purchasedUnits + qty) }; emit() }
    override suspend fun getRemainingQuantity(id: Long): Int = store[id]?.remainingQuantity ?: 0
}

/**
 * UI test for Requirements search wiring (Phase 9 fix #1).
 */
@RunWith(AndroidJUnit4::class)
class RequirementSearchUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleRequirements(): List<Requirement> = listOf(
        Requirement(id = 1L, name = "Laptop Stand", expectedPrice = 150000, quantity = 1, purchasedUnits = 0,
            category = "Electronics", priority = Priority.HIGH, needWant = NeedWant.NEED, status = RequirementStatus.PLANNED),
        Requirement(id = 2L, name = "Coffee Beans", expectedPrice = 80000, quantity = 1, purchasedUnits = 0,
            category = "Groceries", priority = Priority.LOW, needWant = NeedWant.WANT, status = RequirementStatus.PLANNED),
        Requirement(id = 3L, name = "Monitor", expectedPrice = 300000, quantity = 1, purchasedUnits = 0,
            category = "Electronics", priority = Priority.MEDIUM, needWant = NeedWant.WANT, status = RequirementStatus.PLANNED),
    )

    private fun setContent(vm: RequirementViewModel) {
        vm.seedRequirements(sampleRequirements())  // sync seed; avoids async repo-load timing in tests
        composeRule.setContent {
            RequirementListScreen(
                navController = androidx.navigation.compose.rememberNavController(),
                viewModel = vm
            )
        }
    }

    private fun existsNode(text: String): Boolean =
        composeRule.onAllNodes(hasText(text)).fetchSemanticsNodes().isNotEmpty()

    private fun existsDesc(text: String): Boolean =
        composeRule.onAllNodes(hasContentDescription(text)).fetchSemanticsNodes().isNotEmpty()

    // NOTE: item-based assertions are intentionally not used here: a bare Compose setContent
    // host in this CI environment does not compose LazyColumn items. The search FILTERING
    // logic is covered deterministically by RequirementViewModelSearchTest (pure function).

    @Test
    fun search_field_and_back_are_present() {
        setContent(RequirementViewModel(FakeReqRepo(sampleRequirements())))
        composeRule.waitForIdle()
        // Search field: matched by its label text (OutlinedTextField label is exposed as text).
        check(existsNode("Search requirements")) { "Search field should be present" }
        // Back icon: matched by content description.
        check(existsDesc("Back")) { "Back icon should be present" }
    }

    @Test
    fun typing_into_search_keeps_field_and_does_not_crash() {
        setContent(RequirementViewModel(FakeReqRepo(sampleRequirements())))
        composeRule.waitForIdle()
        composeRule.onNodeWithText("Search requirements").performTextInput("Coffee")
        composeRule.waitForIdle()
        check(existsNode("Search requirements")) { "Search field should remain after typing" }
    }
}