package com.smartfinance.planner.presentation.khatabook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.khatabook.model.PartyWithBalance
import com.smartfinance.planner.domain.khatabook.repository.KhatabookRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardSummary(
    val totalReceivable: Long,
    val totalPayable: Long,
    val netBalance: Long
)

@HiltViewModel
class KhatabookViewModel @Inject constructor(
    private val repo: KhatabookRepository
) : ViewModel() {

    var searchQuery by mutableStateOf("")
        private set

    // Currently selected party for the ledger screen (null = on the list).
    var selectedPartyId by mutableStateOf<Long?>(null)
        private set

    // Search query as a Flow so `parties` stays reactive (searchQuery is mutable state).
    private val searchFlow: MutableStateFlow<String> = MutableStateFlow("")

    // Raw party+balance list (filtered in the UI by searchQuery to keep reactivity simple).
    private val allParties: StateFlow<List<PartyWithBalance>> =
        repo.observePartiesWithBalance()
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.Eagerly,
                initialValue = emptyList<PartyWithBalance>()
            )

    val parties: StateFlow<List<PartyWithBalance>> =
        combine(allParties, searchFlow) { list, q ->
            if (q.isBlank()) list
            else list.filter {
                it.party.name.contains(q, ignoreCase = true) ||
                    it.party.phoneOrNote.contains(q, ignoreCase = true)
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = emptyList<PartyWithBalance>()
        )

    // Dashboard totals across all parties. Derived directly from the Eagerly-backed
    // `parties` flow so it is populated before any subscriber attaches (tests read
    // vm.summary.value synchronously; a lazy `map`+`stateIn` would leave it stale).
    val summary: StateFlow<DashboardSummary> = parties.map { list ->
        var receivable = 0L
        var payable = 0L
        for (p in list) {
            if (p.netBalance > 0) receivable += p.netBalance else payable -= p.netBalance
        }
        DashboardSummary(
            totalReceivable = receivable,
            totalPayable = payable,
            netBalance = receivable - payable
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, DashboardSummary(0, 0, 0))

    // Ledger entries for the selected party, newest first.
    private val _entries = MutableStateFlow<List<LedgerEntry>>(emptyList())
    val entries: StateFlow<List<LedgerEntry>> = _entries

    fun onSearchChange(query: String) {
        searchQuery = query
        searchFlow.value = query
    }

    fun openLedger(partyId: Long?) {
        selectedPartyId = partyId
        if (partyId != null) {
            viewModelScope.launch {
                repo.observeEntriesForParty(partyId).collect { list -> _entries.value = list }
            }
        } else {
            _entries.value = emptyList()
        }
    }

    fun closeLedger() {
        selectedPartyId = null
        _entries.value = emptyList()
    }

    // ---- Party CRUD ----
    suspend fun createParty(name: String, phoneOrNote: String): Long {
        val trimmedName = name.trim()
        val trimmedNote = phoneOrNote.trim()
        require(trimmedName.isNotBlank()) { "Party name cannot be empty" }
        return repo.addParty(trimmedName, trimmedNote)
    }

    suspend fun updateParty(party: Party) {
        val trimmed = party.copy(
            name = party.name.trim(),
            phoneOrNote = party.phoneOrNote.trim()
        )
        require(trimmed.name.isNotBlank()) { "Party name cannot be empty" }
        repo.updateParty(trimmed)
    }

    suspend fun deleteParty(id: Long) {
        repo.deleteParty(id)
    }

    // ---- Entry CRUD ----
    suspend fun addEntry(partyId: Long, amount: Long, entryType: EntryType, note: String): Long {
        require(amount > 0) { "Amount must be greater than zero" }
        return repo.addEntry(partyId, amount, entryType, note)
    }

    suspend fun updateEntry(entry: LedgerEntry) {
        require(entry.amount > 0) { "Amount must be greater than zero" }
        repo.updateEntry(entry)
    }

    suspend fun deleteEntry(id: Long) {
        repo.deleteEntry(id)
    }
}