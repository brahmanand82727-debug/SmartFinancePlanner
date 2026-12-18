package com.smartfinance.planner.domain.common.repository

import com.smartfinance.planner.domain.planner.model.PlanResult
import com.smartfinance.planner.domain.planner.model.PlanType
import kotlinx.coroutines.flow.Flow

interface PlanResultRepository {
    fun observeRecent(): Flow<List<PlanResult>>
    fun observeByType(type: PlanType): Flow<List<PlanResult>>
    suspend fun insert(result: PlanResult): Long
    suspend fun deleteOld(cutoff: Long): Int
}