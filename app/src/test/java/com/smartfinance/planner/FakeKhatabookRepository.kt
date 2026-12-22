package com.smartfinance.planner

import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.khatabook.model.PartyWithBalance
import com.smartfinance.planner.domain.khatabook.repository.KhatabookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/**
 * In-memory [KhatabookRepository] with full semantics so the ViewModel's balance,
 * add/edit/delete and search behaviour can be asserted deterministically.
 */
class FakeKhatabookRepository : KhatabookRepository {
    private val parties = mutableMapOf<Long, Party>()
    private val entries = mutableMapOf<Long, LedgerEntry>()
    private val partyFlow = MutableStateFlow<List<PartyWithBalance>>(emptyList())
    private val entryFlows = mutableMapOf<Long, MutableStateFlow<List<LedgerEntry>>>()
    private var nextPartyId = 1L
    private var nextEntryId = 1L

    private fun recompute() {
        val list = parties.values.map { p ->
            val es = entries.values.filter { it.partyId == p.id }
            val gave = es.filter { it.entryType == EntryType.GAVE }.sumOf { it.amount }
            val got = es.filter { it.entryType == EntryType.GOT }.sumOf { it.amount }
            PartyWithBalance(p, gave, got)
        }.sortedBy { it.party.name }
        partyFlow.value = list
    }

    override fun observePartiesWithBalance(): Flow<List<PartyWithBalance>> = partyFlow

    override fun observePartiesSearch(query: String): Flow<List<PartyWithBalance>> =
        partyFlow.map { list ->
            if (query.isBlank()) list
            else list.filter {
                it.party.name.contains(query, ignoreCase = true) ||
                    it.party.phoneOrNote.contains(query, ignoreCase = true)
            }
        }

    override fun observeEntriesForParty(partyId: Long): Flow<List<LedgerEntry>> =
        entryFlows.getOrPut(partyId) { MutableStateFlow(emptyList()) }
            .map { it.sortedByDescending { e -> e.timestamp } }

    override fun observePartyNetBalance(partyId: Long): Flow<Long> =
        observeEntriesForParty(partyId).map { list -> list.fold(0L) { a, e -> a + e.signedAmount } }

    override suspend fun addParty(name: String, phoneOrNote: String): Long {
        val id = nextPartyId++
        parties[id] = Party(id = id, name = name, phoneOrNote = phoneOrNote, createdAt = System.currentTimeMillis())
        entryFlows[id] = MutableStateFlow(emptyList())
        recompute()
        return id
    }

    override suspend fun updateParty(party: Party) {
        parties[party.id] = party
        recompute()
    }

    override suspend fun deleteParty(id: Long) {
        parties.remove(id)
        entries.entries.removeAll { it.value.partyId == id }
        entryFlows.remove(id)
        recompute()
    }

    override suspend fun addEntry(partyId: Long, amount: Long, entryType: EntryType, note: String): Long {
        val id = nextEntryId++
        entries[id] = LedgerEntry(id = id, partyId = partyId, amount = amount, entryType = entryType, note = note, timestamp = System.currentTimeMillis())
        entryFlows[partyId]?.value = entryFlows.getValue(partyId).value + entries[id]!!
        recompute()
        return id
    }

    override suspend fun updateEntry(entry: LedgerEntry) {
        entries[entry.id] = entry
        entryFlows[entry.partyId]?.value = entries.values.filter { it.partyId == entry.partyId }.toList()
        recompute()
    }

    override suspend fun deleteEntry(id: Long) {
        val e = entries.remove(id) ?: return
        entryFlows[e.partyId]?.value = entries.values.filter { it.partyId == e.partyId }.toList()
        recompute()
    }
}