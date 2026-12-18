package com.smartfinance.planner.presentation.common.navigation

import kotlinx.serialization.Serializable

@Serializable sealed interface AppRoute {
    @Serializable object Dashboard : AppRoute
    @Serializable object Requirements : AppRoute
    @Serializable data class RequirementDetail(
        val requirementId: Long,
        val isEdit: Boolean = false
    ) : AppRoute
    @Serializable object PlannerInputs : AppRoute
    @Serializable data class PlanResults(
        val planType: String? = null
    ) : AppRoute
    @Serializable data class PurchaseConfirmation(
        val planType: String
    ) : AppRoute
    @Serializable object History : AppRoute
    @Serializable object Settings : AppRoute
    @Serializable object Onboarding : AppRoute
}