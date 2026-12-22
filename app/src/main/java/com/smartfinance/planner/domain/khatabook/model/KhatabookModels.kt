package com.smartfinance.planner.domain.khatabook.model

enum class EntryType { GAVE, GOT }

data class Party(
    val id: Long = 0,
    val name: String,
    val phoneOrNote: String = "",
    val createdAt: Long = 0
)

data class LedgerEntry(
    val id: Long = 0,
    val partyId: Long,
    val amount: Long,
    val entryType: EntryType,
    val note: String = "",
    val timestamp: Long = 0
) {
    /**
     * Net contribution of this entry toward the party's balance we are owed.
     *  GAVE (we gave money to the party) increases what they owe us -> positive.
     *  GOT  (we received money from the party) decreases what they owe us -> negative.
     * A positive net means Receivable (party owes us); a negative net means Payable.
     */
    val signedAmount: Long
        get() = when (entryType) {
            EntryType.GAVE -> amount
            EntryType.GOT -> -amount
        }
}

/** A party joined with its running totals, for the list screen with net-balance badges. */
data class PartyWithBalance(
    val party: Party,
    val gaveTotal: Long,
    val gotTotal: Long
) {
    /** Net owed to us: GAVE sum - GOT sum. >0 Receivable, <0 Payable, 0 settled. */
    val netBalance: Long
        get() = gaveTotal - gotTotal

    val label: String
        get() = when {
            netBalance > 0 -> "Receivable"
            netBalance < 0 -> "Payable"
            else -> "Settled"
        }
}