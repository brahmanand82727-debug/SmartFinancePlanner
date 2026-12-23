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
 * v4 baseline mirroring the real AppDatabase v4 (finance, Meeting Prep, Khatabook
 * tables) so the 4 -> 5 expense migration is exercised against a genuine SQLite
 * database with realistic pre-existing data.
 */
@Database(
    version = 4,
    entities = [
        com.smartfinance.planner.data.local.entity.BalanceEntity::class,
        com.smartfinance.planner.data.local.entity.TransactionEntity::class,
        com.smartfinance.planner.data.local.entity.RequirementEntity::class,
        com.smartfinance.planner.data.local.entity.PlanResultEntity::class,
        com.smartfinance.planner.data.local.entity.PersonEntity::class,
        com.smartfinance.planner.data.local.entity.TalkingPointEntity::class,
        com.smartfinance.planner.data.local.entity.PartyEntity::class,
        com.smartfinance.planner.data.local.entity.LedgerEntryEntity::class
    ]
)
abstract class V4TestDatabase : RoomDatabase()

/**
 * Migration safety for 4 -> 5 (Expense management addition).
 *
 * Builds a real in-memory v4 database, seeds one row per pre-existing table,
 * applies [DatabaseMigrations.MIGRATION_4_5] and verifies:
 *  - finance / Meeting Prep / Khatabook data is preserved (no drops/alter on them),
 *  - `expense_entries` is created with expected columns and indexes,
 *  - CRUD round-trips work on the new table.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class ExpenseMigrationTest {

    @Test
    fun migration4To5_preservesExistingData_andAddsExpenseTable() {
        val db = Room.inMemoryDatabaseBuilder(
            androidx.test.core.app.ApplicationProvider.getApplicationContext(),
            V4TestDatabase::class.java
        ).allowMainThreadQueries().build()

        val sqlite: SupportSQLiteDatabase = db.openHelper.writableDatabase
        try {
            // Seed one row per pre-existing table so preservation is meaningful.
            sqlite.execSQL("INSERT INTO balance (id, currentAmount, lastUpdated, useTransactionLedger) VALUES (1, 0, 0, 0)")
            sqlite.execSQL("INSERT INTO transactions (id, type, amount, category, description, date, linkedRequirementId, createdAt) VALUES (1, 'EXPENSE', 10, 'food', 'x', 0, NULL, 0)")
            sqlite.execSQL("INSERT INTO requirements (id, name, expectedPrice, quantity, purchasedUnits, category, priority, needWant, status, createdAt, updatedAt) VALUES (1, 'Req', 100, 1, 0, 'cat', 'high', 'need', 'open', 0, 0)")
            sqlite.execSQL("INSERT INTO plan_results (id, planType, inputBalance, selectedItemIds, totalCost, remainingBalance, explanation, createdAt) VALUES (1, 'plan', 0, '[]', 0, 0, 'x', 0)")
            sqlite.execSQL("INSERT INTO people (id, name, note, updatedAt) VALUES (1, 'Person One', 'note', 0)")
            sqlite.execSQL("INSERT INTO talking_points (id, personId, content, isDiscussed, category, createdAt) VALUES (1, 1, 'Existing Meeting Point', 0, 'General', 0)")
            sqlite.execSQL("INSERT INTO parties (id, name, phoneOrNote, createdAt) VALUES (1, 'Alice', '555', 0)")
            sqlite.execSQL("INSERT INTO ledger_entries (id, partyId, amount, entryType, note, timestamp) VALUES (1, 1, 100, 'GAVE', '', 0)")

            DatabaseMigrations.MIGRATION_4_5.migrate(sqlite)

            // Pre-existing data preserved.
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM balance"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM transactions"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM requirements"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM plan_results"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM people"))
            assertEquals("Existing Meeting Point", sqlite.string1("SELECT content FROM talking_points WHERE id = 1"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM parties"))
            assertEquals(1L, sqlite.long1("SELECT COUNT(*) FROM ledger_entries"))
            assertEquals(100L, sqlite.long1("SELECT amount FROM ledger_entries WHERE id = 1"))

            // New table with expected columns and indexes.
            listOf("id", "amount", "category", "note", "timestamp").forEach { col ->
                assertTrue("expense_entries.$col missing", columns(sqlite, "expense_entries").contains(col))
            }
            assertTrue("index_expense_entries_timestamp missing", indexExists(sqlite, "index_expense_entries_timestamp"))
            assertTrue("index_expense_entries_category_timestamp missing", indexExists(sqlite, "index_expense_entries_category_timestamp"))

            // CRUD round-trip on the new table.
            sqlite.execSQL("INSERT INTO expense_entries (amount, category, note, timestamp) VALUES (1234, 'food', 'lunch', 1)")
            assertEquals(1234L, sqlite.long1("SELECT amount FROM expense_entries WHERE category = 'food'"))
            sqlite.execSQL("UPDATE expense_entries SET amount = 4321 WHERE id = 1")
            assertEquals(4321L, sqlite.long1("SELECT amount FROM expense_entries WHERE id = 1"))
            sqlite.execSQL("DELETE FROM expense_entries WHERE id = 1")
            assertEquals(0L, sqlite.long1("SELECT COUNT(*) FROM expense_entries"))
        } finally {
            db.close()
        }
    }

    @Test
    fun migration4To5_emptyDb_createsEmptyTable() {
        val db = Room.inMemoryDatabaseBuilder(
            androidx.test.core.app.ApplicationProvider.getApplicationContext(),
            V4TestDatabase::class.java
        ).allowMainThreadQueries().build()
        val sqlite: SupportSQLiteDatabase = db.openHelper.writableDatabase
        try {
            DatabaseMigrations.MIGRATION_4_5.migrate(sqlite)
            assertEquals(0L, sqlite.long1("SELECT COUNT(*) FROM expense_entries"))
            assertEquals(0L, sqlite.long1("SELECT COUNT(*) FROM parties"))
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
