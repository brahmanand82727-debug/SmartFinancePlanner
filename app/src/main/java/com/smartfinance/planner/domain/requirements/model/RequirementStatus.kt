package com.smartfinance.planner.domain.requirements.model

import kotlinx.serialization.Serializable

@Serializable
enum class RequirementStatus { PLANNED, RECOMMENDED, PURCHASED, DEFERRED, CANCELLED }