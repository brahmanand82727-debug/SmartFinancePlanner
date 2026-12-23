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
    @Serializable object Khatabook : AppRoute
    @Serializable object Expenses : AppRoute
    @Serializable data class KhatabookPartyDetail(
        val partyId: Long,
        val isEdit: Boolean = false
    ) : AppRoute
    @Serializable data class KhatabookEntry(
        val partyId: Long,
        val entryId: Long? = null,
        val isEdit: Boolean = false
    ) : AppRoute
    @Serializable object Onboarding : AppRoute
}

/**
 * Builds the exact route string registered in MainActivity.kt for RequirementDetail:
 *   "requirement_detail/{requirementId}/{isEdit}"  (LongType, BoolType)
 * Used by every navigation so it cannot drift from the registered pattern.
 */
fun requirementDetailRoute(requirementId: Long, isEdit: Boolean): String =
    "requirement_detail/$requirementId/$isEdit"

/** Exact strings registered in MainActivity.kt for the khatabook routes. */
fun khatabookPartyDetailRoute(partyId: Long, isEdit: Boolean): String =
    "khatabook_party/$partyId/$isEdit"

fun khatabookEntryRoute(partyId: Long, entryId: Long?, isEdit: Boolean): String =
    if (entryId == null) "khatabook_entry/$partyId/-1/$isEdit"
    else "khatabook_entry/$partyId/$entryId/$isEdit"

fun khatabookLedgerRoute(partyId: Long): String = "khatabook_ledger/$partyId"