package com.smartfinance.planner.data.repository

import com.smartfinance.planner.data.local.dao.RequirementDao
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.model.toDomain
import com.smartfinance.planner.data.model.toEntity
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

    override suspend fun getRemainingQuantity(id: Long): Int = dao.getRemainingQuantity(id) ?: 0
}