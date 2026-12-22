package com.smartfinance.planner.data.local.database

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * v3 schema mirroring the real AppDatabase v3 (balance, transactions, requirements,
 * plan_results, people, talking_points) so the 3 -> 4 migration is exercised against
 * a genuine SQLite database with realistic pre-existing data.
 */
@Database(
    version = 3,
    entities = [
        com.smartfinance.planner.data.local.entity.BalanceEntity::class,
        com.smartfinance.planner.data.local.entity.TransactionEntity::class,
        com.smartfinance.planner.data.local.entity.RequirementEntity::class,
        com.smartfinance.planner.data.local.entity.PlanResultEntity::class,
        com.smartfinance.planner.data.local.entity.PersonEntity::class,
        com.smartfinance.planner.data.local.entity.TalkingPointEntity::class
    ]
)
abstract class V3TestDatabase : RoomDatabase()

/**
 * Migration safety for 3 -> 4 (Khatabook / Ledger addition).
 *
 * Builds a real in-memory v3 database from the exported schema, seeds a Meeting Prep
 * row, applies [DatabaseMigrations.MIGRATION_3_4] and verifies:
 *  - pre-existing data is preserved (no table drops / data loss),
 *  - `parties` and `ledger_entries` are created with expected columns and indexes,
 *  - the FK cascade ledger_entries.partyId -> parties.id works.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class KhatabookMigrationTest {

    @Test
    fun migration3To4_preservesExistingData_andAddsLedgerTables() {
        val db = Room.inMemoryDatabaseBuilder(
            androidx.test.core.app.ApplicationProvider.getApplicationContext(),
            V3TestDatabase::class.java
        ).allowMainThreadQueries().build()

        val sqlite: SupportSQLiteDatabase = db.openHelper.writableDatabase
        try {
            // Seed one row per pre-existing table so preservation is meaningful.
            sqlite.execSQL("INSERT INTO people (id, name, note, updatedAt) VALUES (1, 'Person One', 'note', 0)")
            sqlite.execSQL("INSERT INTO talking_points (id, personId, content, isDiscussed, category, createdAt) VALUES (1, 1, 'Existing Meeting Point', 0, 'General', 0)")
            sqlite.execSQL("INSERT INTO balance (id, currentAmount, lastUpdated, useTransactionLedger) VALUES (1, 0, 0, 0)")
            sqlite.execSQL("INSERT INTO transactions (id, type, amount, category, description, date, linkedRequirementId, createdAt) VALUES (1, 'EXPENSE', 10, 'food', 'x', 0, NULL, 0)")
            sqlite.execSQL("INSERT INTO requirements (id, name, expectedPrice, quantity, purchasedUnits, category, priority, needWant, status, createdAt, updatedAt) VALUES (1, 'Req', 100, 1, 0, 'cat', 'high', 'need', 'open', 0, 0)")
            sqlite.execSQL("INSERT INTO plan_results (id, planType, inputBalance, selectedItemIds, totalCost, remainingBalance, explanation, createdAt) VALUES (1, 'plan', 0, '[]', 0, 0, 'x', 0)")

            DatabaseMigrations.MIGRATION_3_4.migrate(sqlite)

            // 1) Existing Meeting Prep data preserved.
            assertEquals("Existing Meeting Point", sqlite.string1("SELECT content FROM talking_points WHERE id = 1"))
            // 2) All pre-existing tables still present and intact.
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM people"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM balance"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM transactions"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM requirements"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM plan_results"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM talking_points"))

            // 3) New tables with expected columns.
            listOf("id", "name", "phoneOrNote", "createdAt").forEach { col ->
                assertTrue("parties.$col missing", columns(sqlite, "parties").contains(col))
            }
            listOf("id", "partyId", "amount", "entryType", "note", "timestamp").forEach { col ->
                assertTrue("ledger_entries.$col missing", columns(sqlite, "ledger_entries").contains(col))
            }

            // 4) Lookup index created.
            assertTrue("index_ledger_entries_partyId missing", indexExists(sqlite, "index_ledger_entries_partyId"))

            // 5) FK cascade: deleting a party removes its entries.
            sqlite.execSQL("INSERT INTO parties (id, name, phoneOrNote, createdAt) VALUES (1, 'Alice', '555', 0)")
            sqlite.execSQL("INSERT INTO ledger_entries (id, partyId, amount, entryType, note, timestamp) VALUES (1, 1, 100, 'GAVE', '', 0)")
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM ledger_entries"))
            sqlite.execSQL("DELETE FROM parties WHERE id = 1")
            assertEquals("ledger_entries should cascade-delete with party", 0L, sqlite.long1("SELECT COUNT(*) FROM ledger_entries"))
        } finally {
            db.close()
        }
    }

    @Test
    fun migration3To4_emptyDb_createsEmptyTables() {
        val db = Room.inMemoryDatabaseBuilder(
            androidx.test.core.app.ApplicationProvider.getApplicationContext(),
            V3TestDatabase::class.java
        ).allowMainThreadQueries().build()
        val sqlite: SupportSQLiteDatabase = db.openHelper.writableDatabase
        try {
            DatabaseMigrations.MIGRATION_3_4.migrate(sqlite)
            assertEquals(0L, sqlite.long1("SELECT COUNT(*) FROM parties"))
            assertEquals(0L, sqlite.long1("SELECT COUNT(*) FROM ledger_entries"))
            assertEquals(0L, sqlite.long1("SELECT COUNT(*) FROM talking_points"))
        } finally {
            db.close()
        }
    }

    private fun columns(db: SupportSQLiteDatabase, table: String): List<String> =
        db.query("PRAGMA table_info($table)").use { c ->
            buildList { while (c.moveToNext()) add(c.getString(1)) }
        }

    private fun indexExists(db: SupportSQLiteDatabase, index: String): Boolean =
        db.query("SELECT COUNT(*) FROM sqlite_master WHERE type='index' AND name='$index'")
            .use { c -> if (c.moveToFirst()) c.getLong(0) > 0 else false }

    private fun SupportSQLiteDatabase.string1(sql: String): String =
        query(sql).use { c -> if (c.moveToFirst()) c.getString(0) else "" }

    private fun SupportSQLiteDatabase.long1(sql: String): Long =
        query(sql).use { c -> if (c.moveToFirst()) c.getLong(0) else 0L }
}
