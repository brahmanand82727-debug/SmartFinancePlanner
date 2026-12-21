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

    val ALL = arrayOf(MIGRATION_1_2)
}