package com.smartfinance.planner.data.model

import com.smartfinance.planner.data.local.entity.*
import com.smartfinance.planner.domain.expense.model.ExpenseEntry
import com.smartfinance.planner.domain.balance.model.Balance
import com.smartfinance.planner.domain.common.repository.Transaction
import com.smartfinance.planner.domain.khatabook.model.EntryType
import com.smartfinance.planner.domain.khatabook.model.LedgerEntry
import com.smartfinance.planner.domain.khatabook.model.Party
import com.smartfinance.planner.domain.planner.model.PlanResult
import com.smartfinance.planner.domain.planner.model.PlanType
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus

fun BalanceEntity.toDomain(): Balance = Balance(currentAmount, lastUpdated, useTransactionLedger)
fun Balance.toEntity(): BalanceEntity = BalanceEntity(1, currentAmount, lastUpdated, useTransactionLedger)

fun TransactionEntity.toDomain(): Transaction = Transaction(
    id, type, amount, category, description, date, linkedRequirementId, createdAt
)
fun Transaction.toEntity(): TransactionEntity = TransactionEntity(
    id, type, amount, category, description, date, linkedRequirementId, createdAt
)

fun RequirementEntity.toDomain(): Requirement = Requirement(
    id, name, expectedPrice, quantity, purchasedUnits, category,
    priority, needWant, desiredDate, notes, status, createdAt, updatedAt
)
fun Requirement.toEntity(): RequirementEntity = RequirementEntity(
    id, name, expectedPrice, quantity, purchasedUnits, category,
    priority, needWant, desiredDate, notes, status, createdAt, updatedAt
)

fun PlanResultEntity.toDomain(): PlanResult = PlanResult(
    id, planType, inputBalance, selectedItemIds, totalCost, remainingBalance, explanation, createdAt
)
fun PlanResult.toEntity(): PlanResultEntity = PlanResultEntity(
    id, planType, inputBalance, selectedItemIds, totalCost, remainingBalance, explanation, createdAt
)

fun PartyEntity.toDomain(): Party = Party(id, name, phoneOrNote, createdAt)
fun Party.toEntity(): PartyEntity = PartyEntity(id, name, phoneOrNote, createdAt)

fun LedgerEntryEntity.toDomain(): LedgerEntry = LedgerEntry(
    id, partyId, amount,
    entryType = if (entryType == LedgerEntryType.GAVE) EntryType.GAVE else EntryType.GOT,
    note, timestamp
)
fun LedgerEntry.toEntity(): LedgerEntryEntity = LedgerEntryEntity(
    id, partyId, amount,
    entryType = if (entryType == EntryType.GAVE) LedgerEntryType.GAVE else LedgerEntryType.GOT,
    note, timestamp
)
fun ExpenseEntryEntity.toDomain(): ExpenseEntry = ExpenseEntry(
    id, amount, category, note, timestamp
)
fun ExpenseEntry.toEntity(): ExpenseEntryEntity = ExpenseEntryEntity(
    id, amount, category, note, timestamp
)
