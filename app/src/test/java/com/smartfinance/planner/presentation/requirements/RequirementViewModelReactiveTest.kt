package com.smartfinance.planner.presentation.requirements

import com.smartfinance.planner.FakeRequirementRepository
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Phase 9.1 regression: the Requirements list must refresh REACTIVELY after an
 * add (or update/delete) WITHOUT reopening the screen. The ViewModel now collects
 * the repository Flow; this test asserts that inserting via the repo updates the VM's
 * `requirements` even though no reload() is called.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class RequirementViewModelReactiveTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun req(id: Long, name: String, status: RequirementStatus = RequirementStatus.PLANNED) = Requirement(
        id = id, name = name, expectedPrice = 10000, quantity = 1, purchasedUnits = 0,
        category = "Test", priority = Priority.MEDIUM, needWant = NeedWant.NEED, status = status
    )

    @Test
    fun `list updates reactively after insert without explicit reload`() = runTest(dispatcher) {
        val repo = FakeRequirementRepository(listOf(req(1L, "Coffee")))
        val vm = RequirementViewModel(repo)
        // Let the collector collect the initial emission.
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(1, vm.requirements.size)
        assertEquals("Coffee", vm.requirements.first().name)

        // Simulate a Save (insert) — the screen does NOT call loadRequirements().
        vm.addRequirement(req(2L, "Tea"))
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals("list must include the new requirement after insert (reactive)",
            2, vm.requirements.size)
        assertTrue(vm.requirements.any { it.name == "Tea" })
    }

    @Test
    fun `filter and sort apply to the reactive list`() = runTest(dispatcher) {
        val repo = FakeRequirementRepository(
            listOf(
                req(1L, "Zeta", RequirementStatus.PLANNED),
                req(2L, "Alpha", RequirementStatus.PURCHASED),
            )
        )
        val vm = RequirementViewModel(repo)
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals(2, vm.requirements.size)

        vm.setFilter("PLANNED")
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("only PLANNED after filter", listOf("Zeta"), vm.requirements.map { it.name })

        vm.setFilter(null)
        vm.setSort("name")
        dispatcher.scheduler.advanceUntilIdle()
        assertEquals("sorted by name ascending", listOf("Alpha", "Zeta"), vm.requirements.map { it.name })
    }
}