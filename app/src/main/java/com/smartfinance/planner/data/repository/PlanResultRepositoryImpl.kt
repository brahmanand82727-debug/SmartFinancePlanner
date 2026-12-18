package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.PlanResultDao
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.data.model.toEntity
import com.smartfinance.planner.domain.common.repository.PlanResultRepository
import com.smartfinance.planner.domain.planner.model.PlanResult
import com.smartfinance.planner.domain.planner.model.PlanType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlanResultRepositoryImpl @Inject constructor(
    private val dao: PlanResultDao
) : PlanResultRepository {

    override fun observeRecent(): Flow<List<PlanResult>> = dao.observeRecentPlans()
        .map { it.map { it.toDomain() } }

    override fun observeByType(type: PlanType): Flow<List<PlanResult>> = dao.observePlansByType(type)
        .map { it.map { it.toDomain() } }

    override suspend fun insert(result: PlanResult): Long = dao.insertPlanResult(result.toEntity())

    override suspend fun deleteOld(cutoff: Long): Int = dao.deleteOldPlans(cutoff)
}