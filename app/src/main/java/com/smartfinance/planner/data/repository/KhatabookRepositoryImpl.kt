package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.KhatabookDao
import com.smartfinance.planner.data.local.entity.LedgerEntryEntity
import com.smartfinance.planner.data.local.entity.LedgerEntryType
import com.smartfinance.planner.data.local.entity.PartyEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.data.model.toEntity
import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.khatabook.model.PartyWithBalance
import com.smartfinance.planner.domain.khatabook.repository.KhatabookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class KhatabookRepositoryImpl @Inject constructor(
    private val dao: KhatabookDao
) : KhatabookRepository {

    override fun observePartiesWithBalance(): Flow<List<PartyWithBalance>> =
        combine(dao.observeAllParties(), dao.observePartyTotals()) { parties, totals ->
            val byId = totals.associateBy { it.id }
            parties.map { p ->
                val t = byId[p.id]
                PartyWithBalance(
                    party = p.toDomain(),
                    gaveTotal = t?.gaveTotal ?: 0L,
                    gotTotal = t?.gotTotal ?: 0L
                )
            }
        }

    override fun observePartiesSearch(query: String): Flow<List<PartyWithBalance>> =
        if (query.isBlank()) observePartiesWithBalance()
        else combine(dao.observePartiesSearch(query), dao.observePartyTotals()) { parties, totals ->
            val byId = totals.associateBy { it.id }
            parties.map { p ->
                val t = byId[p.id]
                PartyWithBalance(
                    party = p.toDomain(),
                    gaveTotal = t?.gaveTotal ?: 0L,
                    gotTotal = t?.gotTotal ?: 0L
                )
            }
        }

    override fun observeEntriesForParty(partyId: Long): Flow<List<LedgerEntry>> =
        dao.observeEntriesForParty(partyId).map { list -> list.map { it.toDomain() } }

    override fun observePartyNetBalance(partyId: Long): Flow<Long> =
        dao.observeEntriesForParty(partyId).map { list ->
            list.fold(0L) { acc, e -> acc + (if (e.entryType == LedgerEntryType.GAVE) e.amount else -e.amount) }
        }

    override suspend fun addParty(name: String, phoneOrNote: String): Long =
        dao.insertParty(PartyEntity(name = name.trim(), phoneOrNote = phoneOrNote.trim()))

    override suspend fun updateParty(party: Party) =
        dao.updateParty(party.toEntity())

    override suspend fun deleteParty(id: Long) =
        dao.deleteParty(id) // ledger entries cascade via FK

    override suspend fun addEntry(
        partyId: Long,
        amount: Long,
        entryType: EntryType,
        note: String
    ): Long = dao.insertEntry(
        LedgerEntryEntity(
            partyId = partyId,
            amount = amount,
            entryType = if (entryType == EntryType.GAVE) LedgerEntryType.GAVE else LedgerEntryType.GOT,
            note = note.trim()
        )
    )

    override suspend fun updateEntry(entry: LedgerEntry) =
        dao.updateEntry(entry.toEntity())

    override suspend fun deleteEntry(id: Long) =
        dao.deleteEntry(id)
}