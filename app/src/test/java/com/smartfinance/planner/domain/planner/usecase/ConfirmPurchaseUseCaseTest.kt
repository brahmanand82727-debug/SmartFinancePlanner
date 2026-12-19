package com.smartfinance.planner.domain.planner.usecase

import com.smartfinance.planner.FakeBalanceRepository
import com.smartfinance.planner.FakeRequirementRepository
import com.smartfinance.planner.FakeTransactionRunner
import com.smartfinance.planner.RollbackFakeTransactionRunner
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.domain.common.TransactionRunner
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConfirmPurchaseUseCaseTest {

    // NOTE: SelectedItemQty.unitPrice is in RUPEES (the use case multiplies by 100 to
    // get exact paise). Requirements store expectedPrice in PAISE, so a ₹19.00 item
    // has expectedPrice=1900 but unitPrice=19.

    private fun req(id: Long, pricePaise: Long, qty: Int, purchased: Int = 0,
                   status: RequirementStatus = RequirementStatus.PLANNED) = Requirement(
        id = id, name = "req$id", expectedPrice = pricePaise, quantity = qty,
        purchasedUnits = purchased, category = "test", priority = Priority.MEDIUM,
        needWant = NeedWant.NEED, status = status
    )

    // ---------- Exact paise arithmetic, SIMPLE mode ----------

    @Test
    fun `simple mode deducts balance once by exact paise and marks purchased`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1900, qty = 2))) // ₹19.00 each
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = false) // ₹100.00
        val runner = FakeTransactionRunner()
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 1, 19))) // ₹19
        assertTrue("expected success, got $result", result is Result.Success)

        // Exact paise: 10000 - 1900 = 8100 (₹81.00). Single deduction, no double.
        assertEquals(8100L, balRepo.getBalance().currentAmount)
        // Exactly one ADJUSTMENT ledger entry of -1900 paise.
        val adjustments = balRepo.ledger.filter { it.amount < 0 }
        assertEquals(1, adjustments.size)
        assertEquals(-1900L, adjustments.single().amount)
        // Partial (1 of 2) stays PLANNED per PRD; full would be PURCHASED.
        val updated = reqRepo.getById(1L)!!
        assertEquals(1, updated.purchasedUnits)
        assertEquals(RequirementStatus.PLANNED, updated.status)
        assertTrue(runner.blockEntered)
    }

    @Test
    fun `simple mode full purchase transitions to purchased and deducts exact paise`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 1))) // ₹10.00
        val balRepo = FakeBalanceRepository(balancePaise = 5000, useLedger = false) // ₹50.00
        val runner = FakeTransactionRunner()
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 1, 10))) // ₹10
        assertTrue(result is Result.Success)

        assertEquals(4000L, balRepo.getBalance().currentAmount) // 5000-1000
        val updated = reqRepo.getById(1L)!!
        assertEquals(1, updated.purchasedUnits)
        assertEquals(RequirementStatus.PURCHASED, updated.status)
    }

    // ---------- LEDGER mode: insert EXPENSE once, never double-deduct ----------

    @Test
    fun `ledger mode inserts single expense and never decrements the derived row twice`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 2500, qty = 1))) // ₹25.00
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = true) // ledger-derived
        val runner = FakeTransactionRunner()
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 1, 25))) // ₹25
        assertTrue(result is Result.Success)

        // One EXPENSE of exactly 2500 paise.
        val expenses = balRepo.ledger.filter { it.amount == 2500L }
        assertEquals(1, expenses.size)
        // Ledger-derived balance: 10000 - 2500 = 7500.
        assertEquals(7500L, balRepo.getBalance().currentAmount)
        // Must NOT also insert an ADJUSTMENT (no double deduction).
        assertEquals(0, balRepo.ledger.count { it.amount == -2500L })
        assertEquals(RequirementStatus.PURCHASED, reqRepo.getById(1L)!!.status)
    }

    @Test
    fun `ledger mode partial purchase stays planned and deducts once`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 3))) // ₹10.00 each, qty 3
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = true)
        val runner = FakeTransactionRunner()
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 1, 10))) // ₹10
        assertTrue(result is Result.Success)

        assertEquals(9000L, balRepo.getBalance().currentAmount) // one -1000 expense
        assertEquals(1, reqRepo.getById(1L)!!.purchasedUnits)
        assertEquals(RequirementStatus.PLANNED, reqRepo.getById(1L)!!.status) // partial -> PLANNED
    }

    // ---------- Atomic rollback on mid-transaction failure ----------

    @Test
    fun `mid-transaction failure rolls back balance and requirement changes`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 1), req(2, pricePaise = 2000, qty = 1)))
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = false)
        // Runner throws mid-transaction to simulate a real rollback of everything done so far.
        val runner = FakeTransactionRunner(fail = true)
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(
            PlanStrategy.PRIORITY_FIRST,
            listOf(SelectedItemQty(1L, 1, 1, 10), SelectedItemQty(2L, 1, 1, 20))
        )

        assertTrue(result is Result.Failure)
        // Balance unchanged (rolled back to 10000) and no requirement increments.
        assertEquals(10000L, balRepo.getBalance().currentAmount)
        assertEquals(0, reqRepo.getById(1L)!!.purchasedUnits)
        assertEquals(0, reqRepo.getById(2L)!!.purchasedUnits)
    }

    // ---------- Validation rejections ----------

    @Test
    fun `rejects zero actual quantity`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 1)))
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = false)
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, FakeTransactionRunner())

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 0, 10)))
        assertTrue(result is Result.Failure)
        assertEquals(10000L, balRepo.getBalance().currentAmount) // untouched
        assertEquals(0, reqRepo.getById(1L)!!.purchasedUnits)
    }

    @Test
    fun `rejects quantity exceeding remaining quantity`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 2, purchased = 1))) // remaining 1
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = false)
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, FakeTransactionRunner())

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 2, 10))) // asks 2, remaining 1
        assertTrue("expected failure for over-remaining qty, got $result", result is Result.Failure)
        assertEquals(10000L, balRepo.getBalance().currentAmount)
        assertEquals(1, reqRepo.getById(1L)!!.purchasedUnits) // unchanged
    }

    @Test
    fun `rejects total exceeding available balance`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 5000, qty = 1))) // ₹50.00
        val balRepo = FakeBalanceRepository(balancePaise = 3000, useLedger = false) // ₹30.00
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, FakeTransactionRunner())

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 1, 50))) // ₹50
        assertTrue(result is Result.Failure)
        assertEquals(3000L, balRepo.getBalance().currentAmount)
    }

    @Test
    fun `rejects empty selection`() = runTest {
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 1)))
        val balRepo = FakeBalanceRepository(balancePaise = 10000, useLedger = false)
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, FakeTransactionRunner())

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, emptyList())
        assertTrue(result is Result.Failure)
    }

    // ---------- Multi-item: single deduction per item, exact totals ----------

    @Test
    fun `multi-item simple mode deducts exact total once per item`() = runTest {
        val reqRepo = FakeRequirementRepository(
            listOf(req(1, pricePaise = 1500, qty = 1), req(2, pricePaise = 2500, qty = 1)) // ₹15 and ₹25
        )
        val balRepo = FakeBalanceRepository(balancePaise = 100000, useLedger = false) // ₹1000.00
        val runner = FakeTransactionRunner()
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(
            PlanStrategy.PRIORITY_FIRST,
            listOf(
                SelectedItemQty(1L, 1, 1, 15), // ₹15
                SelectedItemQty(2L, 1, 1, 25)  // ₹25
            )
        )
        assertTrue(result is Result.Success)

        // 100000 - 1500 - 2500 = 96000. Two ADJUSTMENTs, no more.
        assertEquals(96000L, balRepo.getBalance().currentAmount)
        assertEquals(2, balRepo.ledger.count { it.amount < 0 })
        val neg = balRepo.ledger.filter { it.amount < 0 }
        assertEquals(1500L, neg.first { it.amount == -1500L }.amount.let { -it })
        assertEquals(2500L, neg.first { it.amount == -2500L }.amount.let { -it })
        assertEquals(RequirementStatus.PURCHASED, reqRepo.getById(1L)!!.status)
        assertEquals(RequirementStatus.PURCHASED, reqRepo.getById(2L)!!.status)
    }

    // ---------- Atomic rollback: item #1 valid, item #2 fails (real throw) ----------

    @Test
    fun `multi-item rollback keeps item1 unpurchased when item2 exceeds remaining`() = runTest {
        // req1: qty 1 (full). req2: qty 2 but purchased 1 -> remaining 1, asking 2 fails.
        val reqRepo = FakeRequirementRepository(
            listOf(
                req(1, pricePaise = 1000, qty = 1),
                req(2, pricePaise = 2000, qty = 2, purchased = 1)
            )
        )
        val balRepo = FakeBalanceRepository(balancePaise = 100000, useLedger = false) // ₹1000
        // Real abort path: use case THROWS ConfirmationAbortException on item #2; this
        // runner rolls back both repos, mimicking Room's transaction rollback.
        val runner = RollbackFakeTransactionRunner(balRepo, reqRepo)
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        val result = uc.execute(
            PlanStrategy.PRIORITY_FIRST,
            listOf(
                SelectedItemQty(1L, 1, 1, 10), // ₹10: valid, would increment
                SelectedItemQty(2L, 1, 2, 20)  // ₹20: asks 2, remaining 1 -> aborts
            )
        )

        assertTrue("expected Failure, got $result", result is Result.Failure)
        // Item #1 must NOT persist (rolled back): still 0 purchased, PLANNED.
        assertEquals(0, reqRepo.getById(1L)!!.purchasedUnits)
        assertEquals(RequirementStatus.PLANNED, reqRepo.getById(1L)!!.status)
        // Item #2 unchanged.
        assertEquals(1, reqRepo.getById(2L)!!.purchasedUnits)
        // Balance unchanged (rolled back to 100000); no ADJUSTMENT from item #1.
        assertEquals(100000L, balRepo.getBalance().currentAmount)
        assertEquals(0, balRepo.ledger.count { it.amount == -1000L })
    }

    @Test
    fun `insufficient balance error formats paise with two digits`() = runTest {
        // ₹30.00 balance (3000 paise) buying a ₹30.05 item? Make cost just over:
        // balance 1005 paise (₹10.05), item 1 x ₹11.00 (1100 paise) -> fails, message shows ₹10.05.
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1100, qty = 1))) // ₹11.00
        val balRepo = FakeBalanceRepository(balancePaise = 1005, useLedger = false) // ₹10.05
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, FakeTransactionRunner())

        val result = uc.execute(PlanStrategy.PRIORITY_FIRST, listOf(SelectedItemQty(1L, 1, 1, 11)))
        assertTrue("expected Failure, got $result", result is Result.Failure)
        val msg = (result as Result.Failure).error
        assertTrue("message should show ₹10.05, got: $msg", msg.contains("₹10.05"))
        assertTrue("message must NOT show ₹10.5, got: $msg", !msg.contains("₹10.5"))
    }

    @Test
    fun `mid-transaction exception rollback does not leak item1 when runner throws after writes`() = runTest {
        // Simulate a genuine mid-block exception AFTER item #1's writes, via a runner
        // that runs the block and then throws (no catch), with rollback on exception.
        val reqRepo = FakeRequirementRepository(listOf(req(1, pricePaise = 1000, qty = 1)))
        val balRepo = FakeBalanceRepository(balancePaise = 100000, useLedger = false)
        val runner = object : TransactionRunner {
            override suspend fun <T> inTransaction(block: suspend () -> T): T {
                val balSnap = balRepo.snapshot(); val reqSnap = reqRepo.snapshot()
                try { return block() } catch (t: Throwable) { balRepo.restore(balSnap); reqRepo.restore(reqSnap); throw t }
            }
        }
        val uc = ConfirmPurchaseUseCase(reqRepo, balRepo, runner)

        // Force a throw inside the block by passing a nonexistent-but-in-balance item
        // after a valid one: item2 missing -> "not found after increment" abort.
        val result = uc.execute(
            PlanStrategy.PRIORITY_FIRST,
            listOf(SelectedItemQty(1L, 1, 1, 10), SelectedItemQty(999L, 1, 1, 10))
        )
        assertTrue("expected Failure, got $result", result is Result.Failure)
        assertEquals(0, reqRepo.getById(1L)!!.purchasedUnits) // rolled back
        assertEquals(100000L, balRepo.getBalance().currentAmount)
        assertEquals(0, balRepo.ledger.count { it.amount == -1000L })
    }
}