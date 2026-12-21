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
    @Serializable object MeetingPrep : AppRoute
    @Serializable object Onboarding : AppRoute
}

/**
 * Builds the exact route string registered in MainActivity.kt for RequirementDetail:
 *   "requirement_detail/{requirementId}/{isEdit}"  (LongType, BoolType)
 * Used by every navigation so it cannot drift from the registered pattern.
 */
fun requirementDetailRoute(requirementId: Long, isEdit: Boolean): String =
    "requirement_detail/$requirementId/$isEdit"