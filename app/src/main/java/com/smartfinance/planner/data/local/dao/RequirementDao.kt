package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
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

    @Query("SELECT * FROM requirements WHERE status IN ('PLANNED', 'RECOMMENDED') AND expectedPrice > 0 ORDER BY priority DESC, createdAt ASC")
    fun observePlannableRequirements(): Flow<List<RequirementEntity>>

    @Query("UPDATE requirements SET purchasedUnits = purchasedUnits + :qty, status = CASE WHEN purchasedUnits + :qty >= quantity THEN 'PURCHASED' ELSE 'PLANNED' END, updatedAt = :now WHERE id = :id")
    suspend fun incrementPurchasedUnits(id: Long, qty: Int, now: Long): Int

    @Query("SELECT quantity - purchasedUnits FROM requirements WHERE id = :id")
    suspend fun getRemainingQuantity(id: Long): Int?

    @Query("SELECT * FROM requirements ORDER BY id ASC")
    suspend fun getAllRequirements(): List<RequirementEntity>

    @Query("DELETE FROM requirements")
    suspend fun deleteAllRequirements()
}