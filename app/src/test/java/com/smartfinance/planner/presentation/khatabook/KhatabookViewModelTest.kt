package com.smartfinance.planner.presentation.khatabook

import com.smartfinance.planner.FakeKhatabookRepository
import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Unit tests for KhatabookViewModel covering:
 *  - GAVE/GOT balance calculation (Receivable / Payable / Settled badges, dashboard net)
 *  - adding an entry updates the balance
 *  - editing an entry changes the balance
 *  - deleting an entry removes its effect on the balance
 *  - deleting a party cascades its entries (no orphan balances)
 *  - party search filters by name/phone
 *  - party create/update with whitespace trimming
 *  - non-positive entry amounts rejected
 */
@OptIn(ExperimentalCoroutinesApi::class)
class KhatabookViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `summary reflects receivable payable and net across parties`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()

        val alice = repo.addParty("Alice", "555-0101")
        val bob = repo.addParty("Bob", "555-0102")
        // Alice: GAVE 500 then GOT 500 -> settled (net 0).
        repo.addEntry(alice, 500, EntryType.GAVE, "")
        repo.addEntry(alice, 500, EntryType.GOT, "")
        // Bob: GAVE 200 -> receivable 200.
        repo.addEntry(bob, 200, EntryType.GAVE, "")
        runCurrent()

        val summary = vm.summary.value
        assertEquals(200L, summary.totalReceivable)
        assertEquals(0L, summary.totalPayable)
        assertEquals(200L, summary.netBalance)

        val aliceParty = vm.parties.value.first { it.party.id == alice }
        val bobParty = vm.parties.value.first { it.party.id == bob }
        assertEquals(0L, aliceParty.netBalance)
        assertEquals("Settled", aliceParty.label)
        assertEquals(200L, bobParty.netBalance)
        assertEquals("Receivable", bobParty.label)
    }

    @Test
    fun `payable appears when party net is negative`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()

        val bob = repo.addParty("Bob", "")
        repo.addEntry(bob, 400, EntryType.GAVE, "")   // we gave Bob 400
        repo.addEntry(bob, 100, EntryType.GOT, "")    // Bob paid 100 back -> net 300 receivable
        val carol = repo.addParty("Carol", "")
        repo.addEntry(carol, 100, EntryType.GOT, "")  // Carol paid 100, we gave 0 -> net -100 payable
        runCurrent()

        // Gross totals across parties: receivable 300, payable 100, net 200.
        val summary = vm.summary.value
        assertEquals(300L, summary.totalReceivable)
        assertEquals(100L, summary.totalPayable)
        assertEquals(200L, summary.netBalance)

        val carolParty = vm.parties.value.first { it.party.id == carol }
        assertEquals(-100L, carolParty.netBalance)
        assertEquals("Payable", carolParty.label)

        val bobParty = vm.parties.value.first { it.party.id == bob }
        assertEquals(300L, bobParty.netBalance)
        assertEquals("Receivable", bobParty.label)
    }

    @Test
    fun `adding entry updates balance reactively`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        val party = repo.addParty("X", "")
        runCurrent()
        assertEquals(0L, vm.summary.value.netBalance)

        repo.addEntry(party, 250, EntryType.GAVE, "")
        runCurrent()
        assertEquals(250L, vm.summary.value.netBalance)
        assertEquals(250L, vm.parties.value.first().netBalance)
    }

    @Test
    fun `editing entry changes balance`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        val party = repo.addParty("X", "")
        runCurrent()
        val id = repo.addEntry(party, 100, EntryType.GAVE, "")
        runCurrent()
        assertEquals(100L, vm.summary.value.netBalance)

        repo.updateEntry(
            LedgerEntry(id = id, partyId = party, amount = 400, entryType = EntryType.GAVE, note = "")
        )
        runCurrent()
        assertEquals(400L, vm.summary.value.netBalance)
    }

    @Test
    fun `deleting entry removes its effect on balance`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        val party = repo.addParty("X", "")
        runCurrent()
        val id = repo.addEntry(party, 100, EntryType.GAVE, "")
        runCurrent()
        assertEquals(100L, vm.summary.value.netBalance)

        repo.deleteEntry(id)
        runCurrent()
        assertEquals(0L, vm.summary.value.netBalance)
    }

    @Test
    fun `deleting party cascades entries`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        val party = repo.addParty("X", "")
        runCurrent()
        repo.addEntry(party, 100, EntryType.GAVE, "")
        repo.addEntry(party, 50, EntryType.GOT, "")
        runCurrent()
        assertEquals(50L, vm.summary.value.netBalance)

        repo.deleteParty(party)
        runCurrent()
        assertEquals(0L, vm.summary.value.netBalance)
        assertTrue(vm.parties.value.none { it.party.id == party })
    }

    @Test
    fun `search filters parties by name and phone`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        repo.addParty("Alice", "555-0101")
        repo.addParty("Bob", "555-0202")
        runCurrent()
        assertEquals(2, vm.parties.value.size)

        vm.onSearchChange("ali")
        runCurrent()
        assertEquals(listOf("Alice"), vm.parties.value.map { it.party.name })

        vm.onSearchChange("555-0202")
        runCurrent()
        assertEquals(listOf("Bob"), vm.parties.value.map { it.party.name })
    }

    @Test
    fun `create and update party`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        val id = vm.createParty("  New  ", "  note  ")
        runCurrent()
        val created = vm.parties.value.first { it.party.id == id }
        assertEquals("New", created.party.name)
        assertEquals("note", created.party.phoneOrNote)

        vm.updateParty(created.party.copy(name = "Renamed"))
        runCurrent()
        assertEquals("Renamed", vm.parties.value.first { it.party.id == id }.party.name)
    }

    @Test
    fun `add entry rejects non-positive amount`() = runTest(dispatcher) {
        val repo = FakeKhatabookRepository()
        val vm = KhatabookViewModel(repo)
        runCurrent()
        val party = repo.addParty("X", "")
        runCurrent()
        var threw = false
        try {
            vm.addEntry(party, 0, EntryType.GAVE, "")
        } catch (e: IllegalArgumentException) {
            threw = true
        }
        assertTrue("ViewModel must reject non-positive amounts", threw)
    }
}
