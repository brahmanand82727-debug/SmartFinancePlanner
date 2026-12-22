package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.LedgerEntryEntity
import com.smartfinance.planner.data.local.entity.LedgerEntryType
import com.smartfinance.planner.data.local.entity.PartyEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface KhatabookDao {

    // ---- Parties ----
    @Query("SELECT * FROM parties ORDER BY name COLLATE NOCASE ASC")
    fun observeAllParties(): Flow<List<PartyEntity>>

    @Query("SELECT * FROM parties WHERE name LIKE '%' || :query || '%' OR phoneOrNote LIKE '%' || :query || '%' ORDER BY name COLLATE NOCASE ASC")
    fun observePartiesSearch(query: String): Flow<List<PartyEntity>>

    @Query("SELECT * FROM parties WHERE id = :id")
    suspend fun getParty(id: Long): PartyEntity?

    @Insert
    suspend fun insertParty(party: PartyEntity): Long

    @Update
    suspend fun updateParty(party: PartyEntity)

    @Query("DELETE FROM parties WHERE id = :id")
    suspend fun deleteParty(id: Long)

    // ---- Ledger entries ----
    @Query("SELECT * FROM ledger_entries WHERE partyId = :partyId ORDER BY timestamp DESC")
    fun observeEntriesForParty(partyId: Long): Flow<List<LedgerEntryEntity>>

    @Query("SELECT * FROM ledger_entries WHERE partyId = :partyId ORDER BY timestamp ASC")
    suspend fun getEntriesForPartyAsc(partyId: Long): List<LedgerEntryEntity>

    @Query("SELECT * FROM ledger_entries WHERE id = :id")
    suspend fun getEntry(id: Long): LedgerEntryEntity?

    @Insert
    suspend fun insertEntry(entry: LedgerEntryEntity): Long

    @Update
    suspend fun updateEntry(entry: LedgerEntryEntity)

    @Query("DELETE FROM ledger_entries WHERE id = :id")
    suspend fun deleteEntry(id: Long)

    @Query("DELETE FROM ledger_entries WHERE partyId = :partyId")
    suspend fun deleteEntriesForParty(partyId: Long)

    // ---- Aggregates (balance) ----
    // GAVE = money we gave the party (they owe us) -> receivable; GOT = money we got from party -> payable.
    @Query(
        "SELECT " +
            "COALESCE(SUM(CASE WHEN entryType = 'GAVE' THEN amount ELSE 0 END), 0) AS gaveTotal, " +
            "COALESCE(SUM(CASE WHEN entryType = 'GOT' THEN amount ELSE 0 END), 0) AS gotTotal " +
            "FROM ledger_entries WHERE partyId = :partyId"
    )
    suspend fun getPartySums(partyId: Long): PartySums

    data class PartySums(val gaveTotal: Long, val gotTotal: Long)

    @Query(
        "SELECT " +
            "p.id AS id, p.name AS name, p.phoneOrNote AS phoneOrNote, p.createdAt AS createdAt, " +
            "COALESCE(SUM(CASE WHEN e.entryType = 'GAVE' THEN e.amount ELSE 0 END), 0) AS gaveTotal, " +
            "COALESCE(SUM(CASE WHEN e.entryType = 'GOT' THEN e.amount ELSE 0 END), 0) AS gotTotal " +
            "FROM parties p LEFT JOIN ledger_entries e ON e.partyId = p.id " +
            "GROUP BY p.id, p.name, p.phoneOrNote, p.createdAt"
    )
    fun observePartyTotals(): Flow<List<PartyTotals>>
}

data class PartyTotals(
    val id: Long,
    val name: String,
    val phoneOrNote: String,
    val createdAt: Long,
    val gaveTotal: Long,
    val gotTotal: Long
)