package com.smartfinance.planner.data.local.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smartfinance.planner.data.local.converters.Converters
import com.smartfinance.planner.data.local.dao.KhatabookDao
import com.smartfinance.planner.data.local.dao.*
import com.smartfinance.planner.data.local.entity.*

@Database(
    entities = [
        BalanceEntity::class,
        TransactionEntity::class,
        RequirementEntity::class,
        PlanResultEntity::class,
        PersonEntity::class,
        TalkingPointEntity::class,
        PartyEntity::class,
        LedgerEntryEntity::class,
        ExpenseEntryEntity::class
    ],
    version = 5,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun balanceDao(): BalanceDao
    abstract fun transactionDao(): TransactionDao
    abstract fun requirementDao(): RequirementDao
    abstract fun planResultDao(): PlanResultDao
    abstract fun personDao(): PersonDao
    abstract fun talkingPointDao(): TalkingPointDao
    abstract fun khatabookDao(): KhatabookDao
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "smartfinance.db"
                )
                    .addMigrations(*DatabaseMigrations.ALL)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}