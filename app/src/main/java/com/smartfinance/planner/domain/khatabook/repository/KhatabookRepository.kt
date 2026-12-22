package com.smartfinance.planner.domain.khatabook.repository

import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.khatabook.model.PartyWithBalance
import kotlinx.coroutines.flow.Flow

interface KhatabookRepository {
    fun observePartiesWithBalance(): Flow<List<PartyWithBalance>>
    fun observePartiesSearch(query: String): Flow<List<PartyWithBalance>>
    fun observeEntriesForParty(partyId: Long): Flow<List<LedgerEntry>>
    fun observePartyNetBalance(partyId: Long): Flow<Long>

    suspend fun addParty(name: String, phoneOrNote: String): Long
    suspend fun updateParty(party: Party)
    suspend fun deleteParty(id: Long)

    suspend fun addEntry(partyId: Long, amount: Long, entryType: com.smartfinance.planner.domain.khatabook.model.EntryType, note: String): Long
    suspend fun updateEntry(entry: LedgerEntry)
    suspend fun deleteEntry(id: Long)
}