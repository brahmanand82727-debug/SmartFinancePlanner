package com.smartfinance.planner.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import com.smartfinance.planner.domain.planner.model.PlanType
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

    @Query("SELECT * FROM plan_results ORDER BY id ASC")
    suspend fun getAllPlanResults(): List<PlanResultEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllPlanResults(plans: List<PlanResultEntity>): List<Long>

    @Query("DELETE FROM plan_results")
    suspend fun deleteAllPlanResults()
}