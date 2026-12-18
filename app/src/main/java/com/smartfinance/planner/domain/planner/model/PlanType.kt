package com.smartfinance.planner.domain.planner.model

import kotlinx.serialization.Serializable

@Serializable
enum class PlanType { PRIORITY_FIRST, MAX_ITEMS, BALANCED }