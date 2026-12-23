package com.smartfinance.planner.data.local.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Add the People / Meeting Prep tables. Existing finance tables are untouched.
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `people` (
                    `id` INTEGER NOT NULL,
                    `name` TEXT NOT NULL,
                    `note` TEXT NOT NULL,
                    `updatedAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `talking_points` (
                    `id` INTEGER NOT NULL,
                    `personId` INTEGER NOT NULL,
                    `content` TEXT NOT NULL,
                    `isDiscussed` INTEGER NOT NULL,
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`personId`) REFERENCES `people`(`id`) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_talking_points_personId` ON `talking_points` (`personId`)")
        }
    }

    val MIGRATION_2_3 = object : Migration(2, 3) {
        override fun migrate(db: SupportSQLiteDatabase) {
            // Add category to talking_points. Existing rows default to 'General' (zero data loss).
            db.execSQL("ALTER TABLE `talking_points` ADD COLUMN `category` TEXT NOT NULL DEFAULT 'General'")
        }
    }

    /**
     * 3 -> 4: additive Khatabook/Ledger tables only. No ALTER/DROP on existing
     * finance, expense or Meeting Prep tables, so all existing data is preserved.
     */
    val MIGRATION_3_4 = object : Migration(3, 4) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `parties` (
                    `id` INTEGER NOT NULL,
                    `name` TEXT NOT NULL,
                    `phoneOrNote` TEXT NOT NULL DEFAULT '',
                    `createdAt` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `ledger_entries` (
                    `id` INTEGER NOT NULL,
                    `partyId` INTEGER NOT NULL,
                    `amount` INTEGER NOT NULL,
                    `entryType` TEXT NOT NULL,
                    `note` TEXT NOT NULL DEFAULT '',
                    `timestamp` INTEGER NOT NULL,
                    PRIMARY KEY(`id`),
                    FOREIGN KEY(`partyId`) REFERENCES `parties`(`id`) ON DELETE CASCADE
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_entries_partyId` ON `ledger_entries` (`partyId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_ledger_entries_timestamp` ON `ledger_entries` (`timestamp`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_parties_name` ON `parties` (`name`)")
        }
    }

    /**
     * 4 -> 5: additive Expense table only. No ALTER/DROP on existing tables, so
     * finance, Meeting Prep, Khatabook and any prior data are preserved.
     */
    val MIGRATION_4_5 = object : Migration(4, 5) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `expense_entries` (
                    `id` INTEGER NOT NULL,
                    `amount` INTEGER NOT NULL,
                    `category` TEXT NOT NULL,
                    `note` TEXT NOT NULL DEFAULT '',
                    `timestamp` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_entries_category` ON `expense_entries` (`category`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_entries_timestamp` ON `expense_entries` (`timestamp`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_expense_entries_category_timestamp` ON `expense_entries` (`category`, `timestamp`)")
        }
    }

    val ALL = arrayOf(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
}