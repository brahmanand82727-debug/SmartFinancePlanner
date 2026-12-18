# Database Schema & Implementation
# Smart Finance & Purchase Planner

**Project:** Smart Finance & Purchase Planner
**Version:** 1.0
**Date:** 2026-12-17
**Status:** Phase 2 - Database Design Complete

---

## Entity Definitions (Room)

### 1. Balance Entity
```kotlin
// data/local/entity/BalanceEntity.kt
package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "balance")
data class BalanceEntity(
    @PrimaryKey val id: Int = 1,           // Singleton: always 1
    val currentAmount: Long = 0,           // In paise (₹1 = 100)
    val lastUpdated: Long = 0,             // Unix timestamp (millis)
    val useTransactionLedger: Boolean = true  // true = ledger mode (default)
)
```

### 2. Transaction Entity
```kotlin
// data/local/entity/TransactionEntity.kt
package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["date"]),
        Index(value = ["category"]),
        Index(value = ["linkedRequirementId"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: TransactionType,             // INCOME, EXPENSE, ADJUSTMENT
    val amount: Long,                      // In paise, always positive
    val category: String,                  // Food, Transport, Shopping, Bills, Entertainment, Health, Education, Other, Opening Balance, Manual Correction
    val description: String? = null,
    val date: Long,                        // Unix timestamp (millis)
    val linkedRequirementId: Long? = null, // FK to RequirementEntity (nullable)
    val createdAt: Long = System.currentTimeMillis()
)

enum class TransactionType { INCOME, EXPENSE, ADJUSTMENT }
```

### 3. Requirement Entity
```kotlin
// data/local/entity/RequirementEntity.kt
package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "requirements",
    indices = [
        Index(value = ["category"]),
        Index(value = ["priority"]),
        Index(value = ["status"]),
        Index(value = ["needWant"])
    ]
)
data class RequirementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val expectedPrice: Long,               // In paise per unit
    val quantity: Int = 1,                 // Required Quantity (RQ) — total needed
    val purchasedUnits: Int = 0,           // Cumulative bought across confirmations
    val category: String,                  // Food, Transport, Shopping, Bills, Entertainment, Health, Education, Other
    val priority: Priority,                // CRITICAL, HIGH, MEDIUM, LOW
    val needWant: NeedWant,                // NEED, WANT
    val desiredDate: Long? = null,         // Unix timestamp, optional
    val notes: String? = null,
    val status: RequirementStatus = RequirementStatus.PLANNED,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

enum class Priority { CRITICAL, HIGH, MEDIUM, LOW }
enum class NeedWant { NEED, WANT }
enum class RequirementStatus { PLANNED, RECOMMENDED, PURCHASED, DEFERRED, CANCELLED }
```

### 4. PlanResult Entity
```kotlin
// data/local/entity/PlanResultEntity.kt
package com.smartfinance.planner.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "plan_results",
    indices = [Index(value = ["createdAt"])]
)
data class PlanResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val planType: PlanType,                // PRIORITY_FIRST, MAX_ITEMS, BALANCED
    val inputBalance: Long,                // In paise
    val selectedItemIds: String,           // JSON: [{"requirementId": 1, "plannedQuantity": 2}, ...]
    val totalCost: Long,                   // In paise
    val remainingBalance: Long,            // In paise
    val explanation: String,               // Human-readable rationale
    val createdAt: Long = System.currentTimeMillis()
)

enum class PlanType { PRIORITY_FIRST, MAX_ITEMS, BALANCED }
```

---

## TypeConverters

```kotlin
// data/local/converters/Converters.kt
package com.smartfinance.planner.data.local.converters

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.smartfinance.planner.data.local.entity.*
import java.lang.reflect.Type

class Converters {
    private val gson = Gson()
    private val itemQtyListType: Type = object : TypeToken<List<SelectedItemQty>>() {}.type

    // Enums -> String
    @TypeConverter
    fun fromTransactionType(type: TransactionType): String = type.name
    @TypeConverter
    fun toTransactionType(name: String): TransactionType = TransactionType.valueOf(name)

    @TypeConverter
    fun fromPriority(p: Priority): String = p.name
    @TypeConverter
    fun toPriority(name: String): Priority = Priority.valueOf(name)

    @TypeConverter
    fun fromNeedWant(n: NeedWant): String = n.name
    @TypeConverter
    fun toNeedWant(name: String): NeedWant = NeedWant.valueOf(name)

    @TypeConverter
    fun fromRequirementStatus(s: RequirementStatus): String = s.name
    @TypeConverter
    fun toRequirementStatus(name: String): RequirementStatus = RequirementStatus.valueOf(name)

    @TypeConverter
    fun fromPlanType(p: PlanType): String = p.name
    @TypeConverter
    fun toPlanType(name: String): PlanType = PlanType.valueOf(name)

    // Long (timestamp) <-> Instant (if using ThreeTenABP)
    @TypeConverter
    fun fromTimestamp(ts: Long): Long = ts
    @TypeConverter
    fun toTimestamp(ts: Long): Long = ts

    // JSON for selectedItemIds in PlanResultEntity
    @TypeConverter
    fun fromSelectedItemQtyList(list: List<SelectedItemQty>): String = gson.toJson(list)
    @TypeConverter
    fun toSelectedItemQtyList(json: String): List<SelectedItemQty> = 
        gson.fromJson(json, itemQtyListType)

    // Data class for JSON serialization
    data class SelectedItemQty(
        val requirementId: Long,
        val plannedQuantity: Int
    )
}
```

---

## DAO Interfaces

### BalanceDao
```kotlin
// data/local/dao/BalanceDao.kt
package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.BalanceEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BalanceDao {
    @Query("SELECT * FROM balance WHERE id = 1")
    fun observeBalance(): Flow<BalanceEntity?>

    @Query("SELECT * FROM balance WHERE id = 1")
    suspend fun getBalance(): BalanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBalance(balance: BalanceEntity)

    @Update
    suspend fun updateBalance(balance: BalanceEntity)

    @Transaction
    suspend fun upsertBalance(balance: BalanceEntity) {
        if (getBalance() == null) insertBalance(balance) else updateBalance(balance)
    }

    // Ledger mode: compute balance from transactions
    @Query("SELECT COALESCE(SUM(CASE WHEN type = 'INCOME' THEN amount ELSE 0 END), 0) - " +
           "COALESCE(SUM(CASE WHEN type = 'EXPENSE' THEN amount ELSE 0 END), 0) + " +
           "COALESCE(SUM(CASE WHEN type = 'ADJUSTMENT' THEN amount ELSE 0 END), 0) " +
           "FROM transactions")
    suspend fun computeLedgerBalance(): Long
}
```

### TransactionDao
```kotlin
// data/local/dao/TransactionDao.kt
package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.TransactionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Insert
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Insert
    suspend fun insertTransactions(transactions: List<TransactionEntity>): List<Long>

    @Update
    suspend fun updateTransaction(transaction: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransaction(id: Long)

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE date BETWEEN :start AND :end ORDER BY date DESC")
    fun observeTransactionsInRange(start: Long, end: Long): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE category = :category ORDER BY date DESC")
    fun observeTransactionsByCategory(category: String): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions WHERE linkedRequirementId = :reqId ORDER BY date DESC")
    fun observeTransactionsByRequirement(reqId: Long): Flow<List<TransactionEntity>>

    // Summary queries for reports
    @Query("SELECT type, SUM(amount) as total FROM transactions GROUP BY type")
    suspend fun getTypeTotals(): List<TypeTotal>

    @Query("SELECT category, SUM(amount) as total FROM transactions WHERE type = 'EXPENSE' GROUP BY category ORDER BY total DESC")
    suspend fun getExpenseByCategory(): List<CategoryTotal>

    @Query("SELECT COUNT(*) FROM transactions")
    suspend fun getTransactionCount(): Int
}

data class TypeTotal(val type: String, val total: Long)
data class CategoryTotal(val category: String, val total: Long)
```

### RequirementDao
```kotlin
// data/local/dao/RequirementDao.kt
package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.RequirementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RequirementDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirement(requirement: RequirementEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequirements(requirements: List<RequirementEntity>): List<Long>

    @Update
    suspend fun updateRequirement(requirement: RequirementEntity)

    @Query("DELETE FROM requirements WHERE id = :id")
    suspend fun deleteRequirement(id: Long)

    @Query("SELECT * FROM requirements ORDER BY priority DESC, createdAt ASC")
    fun observeAllRequirements(): Flow<List<RequirementEntity>>

    @Query("SELECT * FROM requirements WHERE status = :status ORDER BY priority DESC, createdAt ASC")
    fun observeRequirementsByStatus(status: RequirementStatus): Flow<List<RequirementEntity>>

    @Query("SELECT * FROM requirements WHERE category = :category ORDER BY priority DESC")
    fun observeRequirementsByCategory(category: String): Flow<List<RequirementEntity>>

    @Query("SELECT * FROM requirements WHERE id = :id")
    suspend fun getRequirement(id: Long): RequirementEntity?

    @Query("SELECT * FROM requirements WHERE status IN ('PLANNED', 'RECOMMENDED') ORDER BY priority DESC, createdAt ASC")
    fun observeActiveRequirements(): Flow<List<RequirementEntity>>

    // For planner: only active items with valid prices
    @Query("SELECT * FROM requirements WHERE status IN ('PLANNED', 'RECOMMENDED') AND expectedPrice > 0 ORDER BY priority DESC, createdAt ASC")
    fun observePlannableRequirements(): Flow<List<RequirementEntity>>

    @Query("UPDATE requirements SET purchasedUnits = purchasedUnits + :qty, status = CASE WHEN purchasedUnits + :qty >= quantity THEN 'PURCHASED' ELSE 'PLANNED' END, updatedAt = :now WHERE id = :id")
    suspend fun incrementPurchasedUnits(id: Long, qty: Int, now: Long): Int
}
```

### PlanResultDao
```kotlin
// data/local/dao/PlanResultDao.kt
package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PlanResultDao {
    @Insert
    suspend fun insertPlanResult(result: PlanResultEntity): Long

    @Query("SELECT * FROM plan_results ORDER BY createdAt DESC LIMIT 20")
    fun observeRecentPlans(): Flow<List<PlanResultEntity>>

    @Query("SELECT * FROM plan_results WHERE planType = :type ORDER BY createdAt DESC LIMIT 10")
    fun observePlansByType(type: PlanType): Flow<List<PlanResultEntity>>

    @Query("DELETE FROM plan_results WHERE createdAt < :cutoff")
    suspend fun deleteOldPlans(cutoff: Long): Int
}
```

---

## Database Class

```kotlin
// data/local/AppDatabase.kt
package com.smartfinance.planner.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.smartfinance.planner.data.local.converters.Converters
import com.smartfinance.planner.data.local.dao.*
import com.smartfinance.planner.data.local.entity.*

@Database(
    entities = [
        BalanceEntity::class,
        TransactionEntity::class,
        RequirementEntity::class,
        PlanResultEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun balanceDao(): BalanceDao
    abstract fun transactionDao(): TransactionDao
    abstract fun requirementDao(): RequirementDao
    abstract fun planResultDao(): PlanResultDao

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
                    .fallbackToDestructiveMigration() // Only for dev; remove for production
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
```

---

## Migrations

```kotlin
// data/local/migrations/DatabaseMigrations.kt
package com.smartfinance.planner.data.local.migrations

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object DatabaseMigrations {
    val ALL = arrayOf(
        MIGRATION_1_2 // Add when schema changes
    )

    // Example future migration
    val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(database: SupportSQLiteDatabase) {
            // database.execSQL("ALTER TABLE requirements ADD COLUMN new_field TEXT")
        }
    }
}
```

---

## Repository Interfaces (Domain Layer)

```kotlin
// domain/common/repository/BalanceRepository.kt
package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.domain.balance.model.Balance
import kotlinx.coroutines.flow.Flow

interface BalanceRepository {
    fun observeBalance(): Flow<Balance>
    suspend fun getBalance(): Balance
    suspend fun setBalance(amount: Long, mode: BalanceMode)
    suspend fun addTransaction(transaction: Transaction)
    suspend fun computeLedgerBalance(): Long
}

enum class BalanceMode { LEDGER, SIMPLE }

// domain/common/repository/RequirementRepository.kt
package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.domain.requirements.model.Requirement
import kotlinx.coroutines.flow.Flow

interface RequirementRepository {
    fun observeAll(): Flow<List<Requirement>>
    fun observeActive(): Flow<List<Requirement>>
    fun observePlannable(): Flow<List<Requirement>>
    suspend fun getById(id: Long): Requirement?
    suspend fun insert(requirement: Requirement): Long
    suspend fun update(requirement: Requirement)
    suspend fun delete(id: Long)
    suspend fun incrementPurchasedUnits(id: Long, qty: Int)
}

// domain/common/repository/PlanResultRepository.kt
package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.domain.planner.model.PlanType
import kotlinx.coroutines.flow.Flow

interface PlanResultRepository {
    fun observeRecent(): Flow<List<PlanResult>>
    fun observeByType(type: PlanType): Flow<List<PlanResult>>
    suspend fun insert(result: PlanResult): Long
    suspend fun deleteOld(cutoff: Long): Int
}
```

---

## Repository Implementations (Data Layer)

```kotlin
// data/repository/BalanceRepositoryImpl.kt
package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.common.repository.BalanceRepository
import com.smartfinance.planner.domain.common.repository.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BalanceRepositoryImpl @Inject constructor(
    private val balanceDao: BalanceDao,
    private val transactionDao: TransactionDao
) : BalanceRepository {

    override fun observeBalance(): Flow<Balance> = balanceDao.observeBalance()
        .map { it?.toDomain() ?: Balance(0, 0, true) }

    override suspend fun getBalance(): Balance = balanceDao.getBalance()?.toDomain() ?: Balance(0, 0, true)

    override suspend fun setBalance(amount: Long, mode: BalanceMode) {
        val now = System.currentTimeMillis()
        val entity = BalanceEntity(1, amount, now, mode == BalanceMode.LEDGER)
        balanceDao.upsertBalance(entity)
    }

    override suspend fun addTransaction(transaction: Transaction) {
        val entity = transaction.toEntity()
        transactionDao.insertTransaction(entity)
        // If ledger mode, balance will be recomputed on next observeBalance()
    }

    override suspend fun computeLedgerBalance(): Long = balanceDao.computeLedgerBalance()
}
```

```kotlin
// data/repository/RequirementRepositoryImpl.kt
package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.RequirementDao
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.domain.common.repository.RequirementRepository
import com.smartfinance.planner.domain.requirements.model.Requirement
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RequirementRepositoryImpl @Inject constructor(
    private val dao: RequirementDao
) : RequirementRepository {

    override fun observeAll(): Flow<List<Requirement>> = dao.observeAllRequirements()
        .map { it.map { it.toDomain() } }

    override fun observeActive(): Flow<List<Requirement>> = dao.observeActiveRequirements()
        .map { it.map { it.toDomain() } }

    override fun observePlannable(): Flow<List<Requirement>> = dao.observePlannableRequirements()
        .map { it.map { it.toDomain() } }

    override suspend fun getById(id: Long): Requirement? = dao.getRequirement(id)?.toDomain()

    override suspend fun insert(requirement: Requirement): Long = dao.insertRequirement(requirement.toEntity())

    override suspend fun update(requirement: Requirement) = dao.updateRequirement(requirement.toEntity())

    override suspend fun delete(id: Long) = dao.deleteRequirement(id)

    override suspend fun incrementPurchasedUnits(id: Long, qty: Int) {
        dao.incrementPurchasedUnits(id, qty, System.currentTimeMillis())
    }
}
```

---

## Entity ↔ Domain Mappers

```kotlin
// data/model/Mappers.kt
package com.smartfinance.planner.data.model

import com.smartfinance.planner.data.local.entity.*
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.planner.model.PlanResult
import com.smartfinance.planner.domain.planner.model.PlanType
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus

// Balance
fun BalanceEntity.toDomain(): Balance = Balance(currentAmount, lastUpdated, useTransactionLedger)
fun Balance.toEntity(): BalanceEntity = BalanceEntity(1, currentAmount, lastUpdated, useTransactionLedger)

// Transaction
fun TransactionEntity.toDomain(): Transaction = Transaction(
    id, type, amount, category, description, date, linkedRequirementId, createdAt
)
fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id, type, amount, category, description, date, linkedRequirementId, createdAt
)

// Requirement
fun RequirementEntity.toDomain(): Requirement = Requirement(
    id, name, expectedPrice, quantity, purchasedUnits, category,
    priority, needWant, desiredDate, notes, status, createdAt, updatedAt
)
fun Requirement.toEntity(): RequirementEntity = RequirementEntity(
    id, name, expectedPrice, quantity, purchasedUnits, category,
    priority, needWant, desiredDate, notes, status, createdAt, updatedAt
)

// PlanResult
fun PlanResultEntity.toDomain(): PlanResult = PlanResult(
    id, planType, inputBalance, selectedItemIds, totalCost, remainingBalance, explanation, createdAt
)
fun PlanResult.toEntity(): PlanResultEntity = PlanResultEntity(
    id, planType, inputBalance, selectedItemIds, totalCost, remainingBalance, explanation, createdAt
)
```

---

## Domain Models

```kotlin
// domain/balance/model/Balance.kt
package com.smartfinance.planner.domain.balance.model

data class Balance(
    val currentAmount: Long,      // paise
    val lastUpdated: Long,        // timestamp
    val useTransactionLedger: Boolean
)

// domain/common/repository/Transaction.kt
package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.data.local.entity.TransactionType

data class Transaction(
    val id: Long = 0,
    val type: TransactionType,
    val amount: Long,
    val category: String,
    val description: String?,
    val date: Long,
    val linkedRequirementId: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

// domain/requirements/model/Requirement.kt
package com.smartfinance.planner.domain.requirements.model

import com.smartfinance.planner.data.local.entity.NeedWant
import com.smartfinance.planner.data.local.entity.Priority
import com.smartfinance.planner.data.local.entity.RequirementStatus

data class Requirement(
    val id: Long = 0,
    val name: String,
    val expectedPrice: Long,           // paise per unit
    val quantity: Int = 1,             // RQ
    val purchasedUnits: Int = 0,       // cumulative bought
    val category: String,
    val priority: Priority,
    val needWant: NeedWant,
    val desiredDate: Long? = null,
    val notes: String? = null,
    val status: RequirementStatus = RequirementStatus.PLANNED,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val remainingQuantity: Int get() = quantity - purchasedUnits
    val totalExpectedPrice: Long get() = expectedPrice * quantity
    val totalPurchasedPrice: Long get() = expectedPrice * purchasedUnits // approximate
    val isFullyPurchased: Boolean get() = purchasedUnits >= quantity
}

// domain/planner/model/PlanResult.kt
package com.smartfinance.planner.domain.planner.model

import com.smartfinance.planner.domain.planner.model.PlanType

data class PlanResult(
    val id: Long = 0,
    val planType: PlanType,
    val inputBalance: Long,
    val selectedItemIds: String,       // JSON: [{"requirementId": 1, "plannedQuantity": 2}, ...]
    val totalCost: Long,
    val remainingBalance: Long,
    val explanation: String,
    val createdAt: Long = System.currentTimeMillis()
)
```

---

## Schema Summary

| Table | Columns | Constraints | Indices |
|-------|---------|-------------|---------|
| `balance` | id (PK), currentAmount, lastUpdated, useTransactionLedger | Singleton (id=1) | — |
| `transactions` | id (PK), type, amount, category, description, date, linkedRequirementId, createdAt | FK linkedRequirementId → requirements(id) | date, category, linkedRequirementId |
| `requirements` | id (PK), name, expectedPrice, quantity, purchasedUnits, category, priority, needWant, desiredDate, notes, status, createdAt, updatedAt | — | category, priority, status, needWant |
| `plan_results` | id (PK), planType, inputBalance, selectedItemIds (JSON), totalCost, remainingBalance, explanation, createdAt | — | createdAt |

---

## Migration Checklist (v1 → v2+)

When adding future modules:
1. Add new entities to `AppDatabase.entities`
2. Create DAO interfaces
3. Add TypeConverters if needed
4. Write migration in `DatabaseMigrations.kt`
5. Test migration with `room-testing`
6. Update repository interfaces/implementations
7. Add DI bindings in `DatabaseModule` and `RepositoryModule`

---

## Test Plan for Database Layer

| Test | Description |
|------|-------------|
| DB-001 | Insert & observe BalanceEntity (singleton) |
| DB-002 | Transaction CRUD + Flow queries (by date, category, requirement) |
| DB-003 | Requirement CRUD + status transitions |
| DB-004 | PlanResult insert + recent query |
| DB-005 | Ledger balance computation: income - expense + adjustment |
| DB-006 | TypeConverters: enums, JSON list, timestamps |
| DB-007 | Migration v1→v2 (when applicable) |
| DB-008 | RepositoryImpl delegates correctly to DAOs |
| DB-009 | Mapper round-trip: Entity → Domain → Entity |
| DB-010 | Concurrent writes: Room transactions for multi-table ops |