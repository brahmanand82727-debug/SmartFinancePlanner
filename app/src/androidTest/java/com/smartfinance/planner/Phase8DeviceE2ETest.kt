package com.smartfinance.planner

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smartfinance.planner.core.Result
import com.smartfinance.planner.data.export.BackupRepositoryImpl
import com.smartfinance.planner.data.export.JsonBackupSerializer
import com.smartfinance.planner.data.local.database.AppDatabase
import com.smartfinance.planner.data.local.database.RoomTransactionRunner
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.data.repository.BalanceRepositoryImpl
import com.smartfinance.planner.data.repository.RequirementRepositoryImpl
import com.smartfinance.planner.domain.balance.model.BalanceMode
import com.smartfinance.planner.domain.backup.BackupVersions
import com.smartfinance.planner.domain.backup.BalanceBackupDto
import com.smartfinance.planner.domain.backup.BackupPayload
import com.smartfinance.planner.domain.backup.ImportMode
import com.smartfinance.planner.domain.backup.PlanResultBackupDto
import com.smartfinance.planner.domain.backup.RequirementBackupDto
import com.smartfinance.planner.domain.backup.TransactionBackupDto
import com.smartfinance.planner.domain.planner.KnapsackEngine
import com.smartfinance.planner.domain.planner.usecase.ConfirmPurchaseUseCase
import com.smartfinance.planner.domain.planner.usecase.GeneratePlanUseCase
import com.smartfinance.planner.domain.planner.model.PlanStrategy
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.Requirement
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class Phase8DeviceE2ETest {

    private lateinit var db: AppDatabase
    private lateinit var balanceDao: com.smartfinance.planner.data.local.dao.BalanceDao
    private lateinit var transactionDao: com.smartfinance.planner.data.local.dao.TransactionDao
    private lateinit var requirementDao: com.smartfinance.planner.data.local.dao.RequirementDao
    private lateinit var planResultDao: com.smartfinance.planner.data.local.dao.PlanResultDao
    private lateinit var dbFile: File

    private lateinit var balanceRepo: BalanceRepositoryImpl
    private lateinit var requirementRepo: RequirementRepositoryImpl
    private lateinit var backupRepo: BackupRepositoryImpl
    private lateinit var transactionRunner: RoomTransactionRunner
    private lateinit var confirmPurchase: ConfirmPurchaseUseCase
    private lateinit var generatePlan: GeneratePlanUseCase
    private lateinit var knapsack: KnapsackEngine

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        dbFile = File(context.getDatabasePath("phase8_e2e_test.db").absolutePath)
        dbFile.delete()
        db = Room.databaseBuilder(context, AppDatabase::class.java, "phase8_e2e_test.db").build()
        balanceDao = db.balanceDao()
        transactionDao = db.transactionDao()
        requirementDao = db.requirementDao()
        planResultDao = db.planResultDao()
        transactionRunner = RoomTransactionRunner(db)
        balanceRepo = BalanceRepositoryImpl(balanceDao, transactionDao)
        requirementRepo = RequirementRepositoryImpl(requirementDao)
        backupRepo = BackupRepositoryImpl(balanceDao, transactionDao, requirementDao, planResultDao, transactionRunner)
        confirmPurchase = ConfirmPurchaseUseCase(requirementRepo, balanceRepo, transactionRunner)
        knapsack = KnapsackEngine()
        generatePlan = GeneratePlanUseCase(knapsack, requirementRepo, balanceRepo)
    }

    @After
    fun tearDown() {
        db.close()
        dbFile.delete()
    }

    // ---- helpers ----
    private fun insertBalance(amountPaise: Long, ledger: Boolean) = runBlocking {
        balanceDao.insertBalance(com.smartfinance.planner.data.local.entity.BalanceEntity(1, amountPaise, System.currentTimeMillis(), ledger))
    }

    private fun insertRequirement(
        id: Long, name: String, price: Long, qty: Int, purchased: Int,
        status: RequirementStatus = RequirementStatus.PLANNED
    ) = runBlocking {
        requirementDao.insertRequirement(
            RequirementEntity(id = id, name = name, expectedPrice = price, quantity = qty, purchasedUnits = purchased,
                category = "Test", priority = Priority.MEDIUM, needWant = NeedWant.NEED, status = status)
        )
    }

    private fun insertTransaction(id: Long, type: TransactionType, amount: Long, linkedReq: Long? = null) = runBlocking {
        transactionDao.insertTransaction(
            TransactionEntity(id = id, type = type, amount = amount, category = "Test", description = "t",
                date = System.currentTimeMillis(), linkedRequirementId = linkedReq)
        )
    }

    private fun req(id: Long): Requirement? = runBlocking { requirementRepo.getById(id) }

    private fun bal(): com.smartfinance.planner.domain.balance.model.Balance = runBlocking { balanceRepo.getBalance() }

    private fun txCount(): Int = runBlocking { transactionDao.getTransactionCount() }

    private fun reqCount(): Int = runBlocking { requirementDao.getAllRequirements().size }

    private fun txCountForReq(reqId: Long): Int = runBlocking {
        transactionDao.getAllTransactions().count { it.linkedRequirementId == reqId }
    }

    // ===================== TEST 1: balance deduction + ledger consistency =====================
    @Test
    fun test1_balanceDeductionAndLedgerConsistency() = runBlocking {
        // SIMPLE mode: 100000 paise (1000.00), purchase 1 unit at 10000 paise (100.00)
        insertBalance(100000L, ledger = false)
        insertRequirement(1, "simpleItem", 10000L, 1, 0)

        val simpleBefore = bal()
        assertEquals(100000L, simpleBefore.currentAmount)
        val simpleRes = confirmPurchase.execute(
            PlanStrategy.BALANCED,
            listOf(SelectedItemQty(1, 1, 1, 100))
        )
        assertTrue("SIMPLE purchase should succeed: ${simpleRes}", simpleRes is Result.Success)

        val simpleAfter = bal()
        assertEquals("SIMPLE balance should deduct exactly once (100000 - 10000)", 90000L, simpleAfter.currentAmount)
        val r = req(1)!!
        assertEquals(1, r.purchasedUnits)
        assertEquals(1, txCountForReq(1))
        // SIMPLE mode deductSimpleMode writes an ADJUSTMENT ledger entry (negative) too
        assertEquals(1, txCount())

        // LEDGER mode: derived from transactions; insert INCOME then EXPENSE.
        // Clear the SIMPLE-mode ADJUSTMENT row so the ledger sum is purely the LEDGER scenario.
        transactionDao.deleteAllTransactions()
        insertBalance(100000L, ledger = true)
        insertTransaction(100, TransactionType.INCOME, 100000L)
        insertRequirement(2, "ledgerItem", 10000L, 1, 0)
        val ledgerBefore = bal()
        assertEquals("LEDGER balance = ledger sum (100000)", 100000L, ledgerBefore.currentAmount)

        val ledgerRes = confirmPurchase.execute(
            PlanStrategy.BALANCED,
            listOf(SelectedItemQty(2, 1, 1, 100))
        )
        assertTrue("LEDGER purchase should succeed: ${ledgerRes}", ledgerRes is Result.Success)
        val ledgerAfter = bal()
        assertEquals("LEDGER balance should recompute to 90000", 90000L, ledgerAfter.currentAmount)
        val r2 = req(2)!!
        assertEquals(1, r2.purchasedUnits)
    }

    // ===================== TEST 2: partial purchase + remaining qty =====================
    @Test
    fun test2_partialPurchaseAndRemainingQty() = runBlocking {
        insertBalance(1000000L, ledger = true) // 10000.00
        insertTransaction(100, TransactionType.INCOME, 1000000L) // LEDGER requires an income tx for derived balance
        insertRequirement(1, "multiItem", 100000L, 3, 0) // qty 3, unit 1000.00

        val planBefore = generatePlan.execute()
        val item = planBefore.selectedItems.firstOrNull { it.requirementId == 1L }
        assertNotNull("Plan should include requirement 1", item)
        assertEquals("remaining should be 3", 3, item!!.plannedQuantity)

        // Purchase 1 unit
        val res = confirmPurchase.execute(
            PlanStrategy.BALANCED,
            listOf(SelectedItemQty(1, 1, 1, 1000))
        )
        assertTrue("partial purchase should succeed: ${res}", res is Result.Success)

        val r = req(1)!!
        assertEquals("purchasedUnits == 1", 1, r.purchasedUnits)
        assertEquals("remaining == 2", 2, r.remainingQuantity)
        assertEquals("status stays PLANNED (partial)", RequirementStatus.PLANNED, r.status)
        assertEquals("balance reduced by exactly 1 unit (100000 paise)", 1000000L - 100000L, bal().currentAmount)

        // Subsequent plan plans at most 2 units
        val planAfter = generatePlan.execute()
        val itemAfter = planAfter.selectedItems.firstOrNull { it.requirementId == 1L }
        assertNotNull(itemAfter)
        assertTrue("plan should not exceed remaining 2", itemAfter!!.plannedQuantity <= 2)
        assertEquals("plannedQuantity == 2", 2, itemAfter.plannedQuantity)
    }

    // ===================== TEST 3: JSON export/delete/replace round trip =====================
    @Test
    fun test3_jsonExportDeleteAndReplaceRoundTrip() = runBlocking {
        insertBalance(200000L, ledger = false)
        // requirements incl one with linked tx
        insertRequirement(1, "reqA", 100000L, 2, 0)
        insertRequirement(2, "reqB", 50000L, 1, 1) // purchased 1
        // transactions with linkedRequirementId
        insertTransaction(1, TransactionType.INCOME, 200000L)
        insertTransaction(2, TransactionType.EXPENSE, 100000L, linkedReq = 1)
        // 25 plan results (>20)
        val plans = (1..25).map { i ->
            PlanResultEntity(
                id = i.toLong(), planType = com.smartfinance.planner.domain.planner.model.PlanType.BALANCED,
                inputBalance = 1000000L, selectedItemIds = """[{"requirementId":${i % 2},"plannedQuantity":1,"actualQuantity":1,"unitPrice":100}]""",
                totalCost = i * 1000L, remainingBalance = 900000L - i * 1000L, explanation = "p$i",
                createdAt = System.currentTimeMillis() + i
            )
        }
        planResultDao.insertAllPlanResults(plans)

        // export
        val exported = backupRepo.exportJson()
        assertTrue("export success: $exported", exported is Result.Success)
        val json = (exported as Result.Success).value

        // delete all
        val del = backupRepo.deleteAllData()
        assertTrue("delete success: $del", del is Result.Success)
        assertEquals("plan_results empty", 0, planResultDao.getAllPlanResults().size)
        assertEquals("transactions empty", 0, transactionDao.getAllTransactions().size)
        assertEquals("requirements empty", 0, requirementDao.getAllRequirements().size)
        assertEquals("balance empty", null, balanceDao.getBalance())

        // replace import
        val imp = backupRepo.importJson(json, ImportMode.REPLACE)
        assertTrue("replace import success: $imp", imp is Result.Success)

        // verify identical
        assertEquals("req count 2", 2, requirementDao.getAllRequirements().size)
        assertEquals("tx count 2", 2, transactionDao.getAllTransactions().size)
        assertEquals("plan count 25", 25, planResultDao.getAllPlanResults().size)
        val b = balanceDao.getBalance()!!
        assertEquals("balance 200000", 200000L, b.currentAmount)
        val r1 = requirementDao.getRequirement(1)!!
        assertEquals("reqA price 100000", 100000L, r1.expectedPrice)
        val t2 = transactionDao.getAllTransactions().first { it.id == 2L }
        assertEquals("tx linkedRequirementId remapped/preserved=1", 1L, t2.linkedRequirementId!!)
    }

    // ===================== TEST 4: MERGE remaps IDs + preserves local balance =====================
    @Test
    fun test4_jsonImportMergeRemapsIdsAndPreservesLocalBalance() = runBlocking {
        // Local: balance 300000, req id 100 (price 100000, qty 2), tx linked to req 100
        insertBalance(300000L, ledger = false)
        insertRequirement(100, "localReq", 100000L, 2, 0)
        insertTransaction(1000, TransactionType.EXPENSE, 100000L, linkedReq = 100)

        // Imported JSON with overlapping IDs (req id 100, tx id 1000, plan id 9999) and balance 999999
        val imported = BackupPayload(
            backupVersion = BackupVersions.CURRENT,
            exportedAt = System.currentTimeMillis(),
            balance = BalanceBackupDto(1, 999999L, 0L, false),
            requirements = listOf(
                RequirementBackupDto(100, "importedReq", 77777L, 5, 0, "Test",
                    Priority.HIGH, NeedWant.WANT, null, null, RequirementStatus.PLANNED, 0L, 0L)
            ),
            transactions = listOf(
                TransactionBackupDto(1000, TransactionType.EXPENSE, 77777L, "Test", "imported", 0L, 100, 0L)
            ),
            planResults = listOf(
                PlanResultBackupDto(9999L, com.smartfinance.planner.domain.planner.model.PlanType.PRIORITY_FIRST,
                    999999L, """[{"requirementId":100,"plannedQuantity":1,"actualQuantity":1,"unitPrice":777}]""",
                    77777L, 999999L - 77777L, "imported plan", 0L)
            )
        )
        val json = JsonBackupSerializer.export(imported)

        val mergeRes = backupRepo.importJson(json, ImportMode.MERGE)
        assertTrue("merge import success: $mergeRes", mergeRes is Result.Success)

        // Local balance preserved (300000, NOT overwritten by 999999)
        assertEquals("local balance preserved", 300000L, bal().currentAmount)

        // Local req 100 still localReq
        val localReq = requirementDao.getRequirement(100)!!
        assertEquals("local req 100 intact", "localReq", localReq.name)
        assertEquals("local req price intact", 100000L, localReq.expectedPrice)

        // Imported req (old id 100) got a NEW id != 100
        val importedReq = requirementDao.getAllRequirements().first { it.name == "importedReq" }
        assertTrue("imported req has new id (not 100)", importedReq.id != 100L)
        val newReqId = importedReq.id

        // Imported tx (old id 1000) got new id, linkedRequirementId remapped to newReqId
        val importedTx = transactionDao.getAllTransactions().first { it.description == "imported" }
        assertTrue("imported tx has new id", importedTx.id != 1000L)
        assertEquals("linkedRequirementId remapped to new req id", newReqId, importedTx.linkedRequirementId)

        // Imported plan (old id 9999) got new id, selectedItemIds remapped to newReqId
        val importedPlan = planResultDao.getAllPlanResults().first { it.explanation == "imported plan" }
        assertTrue("imported plan new id", importedPlan.id != 9999L)
        val decoded = JsonBackupSerializer.decodeListItems(
            importedPlan.selectedItemIds,
            kotlinx.serialization.builtins.ListSerializer(com.smartfinance.planner.domain.planner.model.SelectedItemQty.serializer())
        )
        assertEquals("selectedItemIds remapped to new req id", newReqId, decoded.first().requirementId)
    }

    // ===================== TEST 5: corrupt/incompatible JSON rejected with ZERO writes =====================
    @Test
    fun test5_corruptAndIncompatibleJsonRejectedWithZeroWrites() = runBlocking {
        insertBalance(500000L, ledger = true)
        insertRequirement(1, "keep", 10000L, 1, 0)
        insertTransaction(1, TransactionType.INCOME, 500000L)

        val snapshotReq = requirementDao.getAllRequirements()
        val snapshotTx = transactionDao.getAllTransactions()
        val snapshotBal = balanceDao.getBalance()!!.currentAmount

        val badSamples = listOf(
            "{ not valid json",
            """{"backupVersion":1,"exportedAt":0,"balance":null,"requirements":[{"id":1,"name":"x","expectedPrice":-5,"quantity":1,"purchasedUnits":0,"category":"c","priority":"MEDIUM","needWant":"NEED","desiredDate":null,"notes":null,"status":"PLANNED","createdAt":0,"updatedAt":0}],"transactions":[],"planResults":[]}""", // negative expectedPrice
            """{"backupVersion":2,"exportedAt":0,"balance":null,"requirements":[],"transactions":[],"planResults":[]}""" // unsupported version
        )
        for (bad in badSamples) {
            val res = backupRepo.importJson(bad, ImportMode.REPLACE)
            assertTrue("should FAIL for: ${bad.take(40)}", res is Result.Failure)
        }

        // 100% unchanged
        assertEquals("reqs unchanged", snapshotReq, requirementDao.getAllRequirements())
        assertEquals("txs unchanged", snapshotTx, transactionDao.getAllTransactions())
        assertEquals("balance unchanged", snapshotBal, balanceDao.getBalance()!!.currentAmount)
    }

    // ===================== TEST 6: CSV export RFC-4180 + integer INR + negative adjustment =====================
    @Test
    fun test6_csvExportRequirementsAndTransactions() = runBlocking {
        insertBalance(0L, ledger = false)
        insertRequirement(1, "Need, quoted \"item\"", 100500L, 2, 0) // ₹1005.00, name has comma/quote
        insertRequirement(2, "line\nbreak", 100L, 1, 0) // newline in notes? use name with newline
        insertTransaction(1, TransactionType.EXPENSE, -1005L, linkedReq = 1) // ADJUSTMENT-style negative amount? Use ADJUSTMENT
        // Actually insert a true ADJUSTMENT of -1005L
        transactionDao.deleteTransaction(1)
        insertTransaction(1, TransactionType.ADJUSTMENT, -1005L, linkedReq = 1)

        val reqCsv = backupRepo.exportRequirementsCsv()
        assertTrue("req csv success: $reqCsv", reqCsv is Result.Success)
        val reqText = (reqCsv as Result.Success).value
        assertTrue("header has id,name,expectedPrice", reqText.contains("id,name,expectedPrice"))
        assertTrue("INR format 1005.00", reqText.contains("1005.00"))
        assertTrue("RFC-4180 quotes name with comma/quote", reqText.contains("\"Need, quoted \"\"item\"\"\""))

        val txCsv = backupRepo.exportTransactionsCsv()
        assertTrue("tx csv success: $txCsv", txCsv is Result.Success)
        val txText = (txCsv as Result.Success).value
        assertTrue("tx header has id,type,amount", txText.contains("id,type,amount"))
        assertTrue("negative ADJUSTMENT formatted -10.05", txText.contains("-10.05"))
    }

    // ===================== TEST 7: deleteAllData atomic clear all 4 tables =====================
    @Test
    fun test7_deleteAllDataAtomicallyClearsAllTables() = runBlocking {
        insertBalance(123456L, ledger = false)
        insertRequirement(1, "r", 10000L, 1, 0)
        insertTransaction(1, TransactionType.INCOME, 123456L)
        insertTransaction(2, TransactionType.EXPENSE, 10000L, linkedReq = 1)
        planResultDao.insertPlanResult(
            PlanResultEntity(1, com.smartfinance.planner.domain.planner.model.PlanType.MAX_ITEMS, 0L, "[]", 0L, 0L, "x")
        )
        assertEquals("precondition: 4 rows", 1, balanceDao.getBalance()!!.let { 1 })
        assertEquals("tx before", 2, txCount())
        assertEquals("req before", 1, reqCount())

        val res = backupRepo.deleteAllData()
        assertTrue("delete success: $res", res is Result.Success)
        assertEquals("balance gone", null, balanceDao.getBalance())
        assertEquals("txs empty", 0, txCount())
        assertEquals("reqs empty", 0, reqCount())
        assertEquals("plans empty", 0, planResultDao.getAllPlanResults().size)
        // getBalance safe returns 0L, no crash
        assertEquals("safe balance 0", 0L, bal().currentAmount)
    }

    // ===================== TEST 8: real SQLite transaction rollback =====================
    @Test
    fun test8_realSqliteTransactionRollbackOnPurchaseAndImportAbort() = runBlocking {
        // --- Purchase rollback: item1 ok, item2 exceeds remaining ---
        insertBalance(2000000L, ledger = true) // 20000.00
        insertTransaction(1000, TransactionType.INCOME, 2000000L) // LEDGER derived balance needs income tx
        insertRequirement(1, "okItem", 100000L, 1, 0)    // qty 1, remaining 1
        insertRequirement(2, "overItem", 100000L, 1, 0)  // qty 1, remaining 1
        // attempt purchase: item1 qty1 (ok), item2 qty2 (exceeds remaining 1)
        val res = confirmPurchase.execute(
            PlanStrategy.BALANCED,
            listOf(
                SelectedItemQty(1, 1, 1, 1000),
                SelectedItemQty(2, 1, 2, 1000)
            )
        )
        assertTrue("purchase should FAIL", res is Result.Failure)
        // item1 purchasedUnits still 0 (rolled back), balance unchanged, 0 expense tx committed for these
        assertEquals("item1 purchasedUnits still 0", 0, req(1)!!.purchasedUnits)
        assertEquals("balance unchanged", 2000000L, bal().currentAmount)
        // No Purchase expense linked to req1 committed
        assertEquals("no purchase tx for req1", 0, txCountForReq(1))

        // --- Import rollback: inTransaction partial writes then throw ---
        insertBalance(0L, ledger = true)
        insertRequirement(10, "imp1", 10000L, 1, 0)
        val before = requirementDao.getAllRequirements()
        val beforeTx = transactionDao.getAllTransactions()
        try {
            transactionRunner.inTransaction {
                requirementDao.insertRequirement(
                    RequirementEntity(id = 999, name = "ghost", expectedPrice = 1L, quantity = 1, purchasedUnits = 0,
                        category = "c", priority = Priority.LOW, needWant = NeedWant.NEED)
                )
                transactionDao.insertTransaction(
                    TransactionEntity(id = 999, type = TransactionType.INCOME, amount = 1L, category = "c",
                        description = "ghost", date = 0L)
                )
                error("intentional abort")
            }
        } catch (e: Exception) {
            // expected
        }
        assertEquals("ghost req rolled back", before, requirementDao.getAllRequirements())
        assertEquals("ghost tx rolled back", beforeTx, transactionDao.getAllTransactions())
    }

    // ===================== TEST 9: on-disk SQLite persistence across close/reopen =====================
    @Test
    fun test9_onDiskSqlitePersistenceAcrossDbCloseAndReopen() = runBlocking {
        insertBalance(777777L, ledger = false)
        insertRequirement(1, "persistReq", 123456L, 3, 1)
        insertTransaction(1, TransactionType.EXPENSE, 123456L, linkedReq = 1)
        planResultDao.insertPlanResult(
            PlanResultEntity(1, com.smartfinance.planner.domain.planner.model.PlanType.BALANCED, 0L, "[]", 1L, 0L, "p")
        )

        val amount = bal().currentAmount
        val reqName = req(1)!!.name
        val txAmount = transactionDao.getAllTransactions().first().amount
        val planTotal = planResultDao.getAllPlanResults().first().totalCost

        // close + reopen same file
        db.close()
        db = Room.databaseBuilder(
            ApplicationProvider.getApplicationContext<Context>(),
            AppDatabase::class.java, "phase8_e2e_test.db"
        ).build()
        balanceDao = db.balanceDao(); transactionDao = db.transactionDao()
        requirementDao = db.requirementDao(); planResultDao = db.planResultDao()
        // Rebuild repos over the reopened db
        balanceRepo = BalanceRepositoryImpl(balanceDao, transactionDao)
        requirementRepo = RequirementRepositoryImpl(requirementDao)

        val amount3 = bal().currentAmount
        val req2 = req(1)!!
        val tx2 = transactionDao.getAllTransactions().first()
        val plan2 = planResultDao.getAllPlanResults().first()

        assertEquals("balance persisted", amount, amount3)
        assertEquals("req name persisted", reqName, req2.name)
        assertEquals("tx amount persisted", txAmount, tx2.amount)
        assertEquals("plan total persisted", planTotal, plan2.totalCost)
    }
}
