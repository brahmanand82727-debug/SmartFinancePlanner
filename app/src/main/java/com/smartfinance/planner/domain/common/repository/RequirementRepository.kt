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
    suspend fun getRemainingQuantity(id: Long): Int
}