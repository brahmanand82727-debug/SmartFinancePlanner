package com.smartfinance.planner.backup

import com.smartfinance.planner.data.local.entity.BalanceEntity
import com.smartfinance.planner.data.local.entity.PlanResultEntity
import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity
import com.smartfinance.planner.data.local.entity.TransactionType
import com.smartfinance.planner.data.export.BackupRepositoryImpl
import com.smartfinance.planner.data.export.JsonBackupSerializer
import com.smartfinance.planner.data.local.dao.BalanceDao
import com.smartfinance.planner.data.local.dao.PlanResultDao
import com.smartfinance.planner.data.local.dao.RequirementDao
import com.smartfinance.planner.data.local.dao.TransactionDao
import com.smartfinance.planner.domain.backup.BackupPayload
import com.smartfinance.planner.domain.backup.ImportMode
import com.smartfinance.planner.domain.planner.model.PlanType
import com.smartfinance.planner.domain.planner.model.SelectedItemQty
import com.smartfinance.planner.domain.requirements.model.NeedWant
import com.smartfinance.planner.domain.requirements.model.Priority
import com.smartfinance.planner.domain.requirements.model.RequirementStatus
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupExportImportTest {

    private fun req(
        id: Long = 0,
        name: String,
        price: Long,
        qty: Int = 1,
        purchased: Int = 0,
        priority: Priority = Priority.MEDIUM,
        need: NeedWant = NeedWant.NEED,
        status: RequirementStatus = RequirementStatus.PLANNED,
        linked: String? = null
    ) = RequirementEntity(
        id = id, name = name, expectedPrice = price, quantity = qty, purchasedUnits = purchased,
        category = "cat", priority = priority, needWant = need, status = status
    )

    private fun tx(id: Long = 0, type: TransactionType, amount: Long, linkedReq: Long? = null) =
        TransactionEntity(id = id, type = type, amount = amount, category = "c", description = null, date = 1_700_000_000_000L, linkedRequirementId = linkedReq)

    private fun plan(id: Long = 0, selected: String, total: Long, remaining: Long) =
        PlanResultEntity(id = id, planType = PlanType.BALANCED, inputBalance = 100_000L, selectedItemIds = selected, totalCost = total, remainingBalance = remaining, explanation = "e")

    private fun harness(): Triple<FakeDataStore, FakeDaos, BackupRepositoryImpl> {
        val store = FakeDataStore()
        val daos = FakeDaos(store)
        val runner = FakeBackupTransactionRunner(store)
        val repo = BackupRepositoryImpl(daos.balanceDao, daos.transactionDao, daos.requirementDao, daos.planResultDao, runner)
        return Triple(store, daos, repo)
    }

    private suspend fun seedFull(store: FakeDataStore, daos: FakeDaos) {
        val r1 = store.requirements[daos.requirementDao.insertRequirement(req(0, "R1", 1005, qty = 2, purchased = 1, priority = Priority.HIGH, status = RequirementStatus.PURCHASED))]!!
        val r2 = store.requirements[daos.requirementDao.insertRequirement(req(0, "R2", 25000))]!!
        daos.transactionDao.insertTransaction(tx(0, TransactionType.INCOME, 50_000))
        // add a linked expense
        daos.transactionDao.insertTransaction(tx(0, TransactionType.EXPENSE, 1005, linkedReq = r1.id))
        daos.planResultDao.insertPlanResult(plan(0, """[{"requirementId":${r1.id},"plannedQuantity":1,"actualQuantity":1,"unitPrice":1005}]""", 1005, 98995))
        store.balance[1] = BalanceEntity(1, 98_995, System.currentTimeMillis(), true)
    }

    // ---------- 1. JSON Export -> Import (REPLACE) lossless round-trip, >20 plans ----------

    @Test
    fun `json export then REPLACE import is lossless across all 4 tables with 25 plan results`() = runTest {
        val (store, daos, repo) = harness()
        // 25 plan results to prove no LIMIT 20 truncation on export
        repeat(25) { i ->
            daos.planResultDao.insertPlanResult(plan(0, "[]", 1000L, 99000L))
        }
        seedFull(store, daos)
        val beforeReq = daos.requirementDao.getAllRequirements()
        val beforeTx = daos.transactionDao.getAllTransactions()
        val beforePlans = daos.planResultDao.getAllPlanResults()
        val beforeBal = daos.balanceDao.getBalance()

        val exported = repo.exportJson()
        assertTrue("export success", exported is com.smartfinance.planner.core.Result.Success)
        val json = (exported as com.smartfinance.planner.core.Result.Success).value

        // wipe local, then REPLACE import the export
        store.requirements.clear(); store.transactions.clear(); store.planResults.clear(); store.balance.clear()
        val imp = repo.importJson(json, ImportMode.REPLACE)
        assertTrue("REPLACE import success", imp is com.smartfinance.planner.core.Result.Success)

        val afterReq = daos.requirementDao.getAllRequirements()
        val afterTx = daos.transactionDao.getAllTransactions()
        val afterPlans = daos.planResultDao.getAllPlanResults()
        val afterBal = daos.balanceDao.getBalance()

        assertEquals("req count preserved", beforeReq.size, afterReq.size)
        assertEquals("tx count preserved", beforeTx.size, afterTx.size)
        // 25 plans (proves no LIMIT 20 truncation) + 1 from seedFull = 26
        assertEquals("plan count preserved (26, not 20)", beforePlans.size, afterPlans.size)
        assertEquals("plan count = 26", 26, afterPlans.size)
        assertEquals("balance preserved", beforeBal?.currentAmount, afterBal?.currentAmount)

        // exact paise + IDs + enums + linkedRequirementId preserved
        val r1after = afterReq.first { it.name == "R1" }
        assertEquals(1005L, r1after.expectedPrice)
        assertEquals(2, r1after.quantity)
        assertEquals(1, r1after.purchasedUnits)
        assertEquals(Priority.HIGH, r1after.priority)
        assertEquals(RequirementStatus.PURCHASED, r1after.status)
        val r2after = afterReq.first { it.name == "R2" }
        assertEquals(25_000L, r2after.expectedPrice)

        val linked = afterTx.firstOrNull { it.type == TransactionType.EXPENSE && it.linkedRequirementId == r1after.id }
        assertNotNull("linkedRequirementId preserved (= R1 id); txs=$afterTx", linked)
        assertEquals(r1after.id, linked!!.linkedRequirementId)

        // plan selectedItemIds still references R1 id and total/remaining exact
        val p = afterPlans.firstOrNull { it.totalCost == 1005L }
        assertNotNull("plan with totalCost 1005 exists; plans=$afterPlans", p)
        assertTrue("selectedItemIds retains requirementId", p!!.selectedItemIds.contains(r1after.id.toString()))
        assertEquals(1005L, p.totalCost)
        assertEquals(98_995L, p.remainingBalance)
    }

    // ---------- 2. MERGE preserves existing AND inserts fresh + remaps links ----------

    @Test
    fun `MERGE import preserves existing rows and inserts fresh ids with remapped links and selectedItemIds`() = runTest {
        val (store, daos, repo) = harness()
        seedFull(store, daos)
        val existingReqIds = daos.requirementDao.getAllRequirements().map { it.id }.toSet()

        // Build a payload with distinct OLD ids (5000/5001) so the oldId->newId map is unambiguous.
        val newR1 = req(5000, "NEW1", 777)
        val newR2 = req(5001, "NEW2", 2222)
        val payload = BackupPayload(
            backupVersion = 1,
            exportedAt = 0L,
            balance = com.smartfinance.planner.domain.backup.BalanceBackupDto(id = 1, currentAmount = 999_999L, lastUpdated = 0L, useTransactionLedger = true),
            requirements = listOf(newR1, newR2).map { JsonBackupSerializer.toRequirementDto(it) },
            transactions = listOf(tx(0, TransactionType.EXPENSE, 777, linkedReq = 5000L)).map { JsonBackupSerializer.toTransactionDto(it) },
            planResults = listOf(plan(0, """[{"requirementId":5000,"plannedQuantity":1,"actualQuantity":1,"unitPrice":777}]""", 777, 99223L)).map { JsonBackupSerializer.toPlanResultDto(it) }
        )
        val json = JsonBackupSerializer.export(payload)

        val imp = repo.importJson(json, ImportMode.MERGE)
        assertTrue("MERGE import success", imp is com.smartfinance.planner.core.Result.Success)

        val reqs = daos.requirementDao.getAllRequirements()
        // original rows intact
        assertEquals(2, reqs.count { it.id in existingReqIds })
        // new rows inserted with fresh non-colliding ids
        val newReqs = reqs.filter { it.id !in existingReqIds }
        assertEquals(2, newReqs.size)
        val new1 = newReqs.first { it.name == "NEW1" }
        val new2 = newReqs.first { it.name == "NEW2" }
        assertTrue("fresh id not colliding", new1.id !in existingReqIds && new2.id !in existingReqIds)
        assertTrue("fresh ids positive", new1.id > 0 && new2.id > 0)

        // linkedRequirementId remapped to NEW1's fresh id
        val linkedTx = daos.transactionDao.getAllTransactions().first { it.description == null && it.amount == 777L && it.linkedRequirementId != null }
        assertEquals("linkedRequirementId remapped", new1.id, linkedTx.linkedRequirementId)

        // plan selectedItemIds requirementId remapped to NEW1 fresh id
        val plan = daos.planResultDao.getAllPlanResults().first { it.totalCost == 777L }
        assertTrue("selectedItemIds remapped", plan.selectedItemIds.contains(new1.id.toString()))
        assertTrue("selectedItemIds not stale original", !plan.selectedItemIds.contains(newR1.id.toString()) || newR1.id == new1.id)

        // balance NOT overwritten on MERGE (existing balance 98995 preserved)
        assertEquals(98_995L, daos.balanceDao.getBalance()!!.currentAmount)
    }

    // ---------- 3. MERGE balance: insert if absent, preserve if present ----------

    @Test
    fun `MERGE inserts imported balance when absent and preserves when present`() = runTest {
        val (store, daos, repo) = harness()
        // absent balance
        val payloadAbsent = BackupPayload(
            backupVersion = 1, exportedAt = 0L,
            balance = com.smartfinance.planner.domain.backup.BalanceBackupDto(id = 1, currentAmount = 4242L, lastUpdated = 0L, useTransactionLedger = true),
            requirements = emptyList(), transactions = emptyList(), planResults = emptyList()
        )
        val r1 = repo.importJson(JsonBackupSerializer.export(payloadAbsent), ImportMode.MERGE)
        assertTrue("MERGE with absent balance success", r1 is com.smartfinance.planner.core.Result.Success)
        assertEquals(4242L, daos.balanceDao.getBalance()!!.currentAmount)

        // present balance: MERGE must not overwrite
        val payloadPresent = BackupPayload(
            backupVersion = 1, exportedAt = 0L,
            balance = com.smartfinance.planner.domain.backup.BalanceBackupDto(id = 1, currentAmount = 7777L, lastUpdated = 0L, useTransactionLedger = true),
            requirements = emptyList(), transactions = emptyList(), planResults = emptyList()
        )
        val r2 = repo.importJson(JsonBackupSerializer.export(payloadPresent), ImportMode.MERGE)
        assertTrue("MERGE with present balance success", r2 is com.smartfinance.planner.core.Result.Success)
        assertEquals(4242L, daos.balanceDao.getBalance()!!.currentAmount)
    }

    // ---------- 4. Malformed / invalid -> Failure, zero writes ----------

    @Test
    fun `malformed json, invalid enum, negative price, version 2 all fail with zero writes`() = runTest {
        val (store, daos, repo) = harness()
        seedFull(store, daos)
        val snapReq = store.requirements.toMap()
        val snapTx = store.transactions.toMap()
        val snapPlans = store.planResults.toMap()
        val snapBal = store.balance.toMap()

        // Build a valid baseline JSON then tamper with specific fields via JSON tree mutation.
        val validReq = req(1, "ok", 100)
        val validJson = JsonBackupSerializer.export(
            BackupPayload(
                backupVersion = 1, exportedAt = 0L, balance = null,
                requirements = listOf(JsonBackupSerializer.toRequirementDto(validReq)),
                transactions = emptyList(), planResults = emptyList()
            )
        )
        val base = Json.parseToJsonElement(validJson).jsonObject
        fun withReq(transform: (JsonObject) -> JsonObject): String {
            val newReqs = base["requirements"]!!.jsonArray.map { transform(it.jsonObject) }
            val newObj = JsonObject(buildMap {
                for ((k, v) in base) put(k, v)
                put("requirements", JsonArray(newReqs))
            })
            return Json.encodeToString(JsonObject.serializer(), newObj)
        }
        val invalidEnumJson = withReq { r -> JsonObject(r.mapValues { (k, v) -> if (k == "priority") JsonPrimitive("NOPE") else v }) }
        val negativePriceJson = withReq { r -> JsonObject(r.mapValues { (k, v) -> if (k == "expectedPrice") JsonPrimitive(-5L) else v }) }
        val badInputs = listOf(
            "{ not valid json " to "malformed",
            invalidEnumJson to "invalid enum",
            negativePriceJson to "negative price",
            """{"backupVersion":2,"exportedAt":0,"balance":null,"requirements":[],"transactions":[],"planResults":[]}""" to "version 2"
        )
        for ((input, label) in badInputs) {
            val res = repo.importJson(input, ImportMode.REPLACE)
            assertTrue("FAILURE expected for $label", res is com.smartfinance.planner.core.Result.Failure)
        }
        // data 100% untouched
        assertEquals(snapReq, store.requirements.toMap())
        assertEquals(snapTx, store.transactions.toMap())
        assertEquals(snapPlans, store.planResults.toMap())
        assertEquals(snapBal, store.balance.toMap())
    }

    // ---------- 5. Mid-import failure -> atomic rollback (no partial restore) ----------

    @Test
    fun `mid-import failure rolls back fully leaving original data intact`() = runTest {
        val (store, daos, repo) = harness()
        seedFull(store, daos)
        val snapReq = store.requirements.toMap()
        val snapTx = store.transactions.toMap()
        val snapPlans = store.planResults.toMap()
        val snapBal = store.balance.toMap()

        // build a valid payload with 2 requirements so failure hits the 2nd insert
        val payload = BackupPayload(
            backupVersion = 1, exportedAt = 0L, balance = null,
            requirements = listOf(req(0, "A", 100), req(0, "B", 200)).map { JsonBackupSerializer.toRequirementDto(it) },
            transactions = emptyList(), planResults = emptyList()
        )
        store.failNextRequirementInsert = true
        val res = repo.importJson(JsonBackupSerializer.export(payload), ImportMode.REPLACE)
        // REPLACE clears first then inserts; failure must roll back the clears too
        assertTrue("import should fail", res is com.smartfinance.planner.core.Result.Failure)
        assertEquals(snapReq, store.requirements.toMap())
        assertEquals(snapTx, store.transactions.toMap())
        assertEquals(snapPlans, store.planResults.toMap())
        assertEquals(snapBal, store.balance.toMap())
    }

    // ---------- 6. CSV export headers, RFC-4180 escaping, integer INR ----------

    @Test
    fun `CSV export has exact headers, RFC-4180 escaping, and integer INR formatting`() = runTest {
        val (store, daos, repo) = harness()
        val r = store.requirements[daos.requirementDao.insertRequirement(
            req(0, "Laptop, Pro", 1005, qty = 1, priority = Priority.LOW, status = RequirementStatus.PLANNED)
        )]!!
        // notes with a comma+quote+newline to exercise escaping
        val r2 = store.requirements[daos.requirementDao.insertRequirement(
            req(0, "Quote\"Thing", 0, qty = 3).copy(notes = "line1\nline2, with comma")
        )]!!
        daos.transactionDao.insertTransaction(tx(0, TransactionType.EXPENSE, 1005))

        val csv = (repo.exportRequirementsCsv() as com.smartfinance.planner.core.Result.Success).value
        assertTrue("header line 1", csv.lines()[0].contains("id,name,expectedPrice,quantity,purchasedUnits,category,priority,needWant,desiredDate,notes,status,createdAt,updatedAt"))
        assertTrue("Laptop row present", csv.contains("Laptop"))
        // 1005 paise -> 10.05 (no float artifacts)
        assertTrue("INR 10.05", csv.contains("10.05"))
        // RFC-4180: field with comma quoted
        assertTrue("comma field quoted", csv.contains("\"Laptop, Pro\""))

        val csv2 = (repo.exportRequirementsCsv() as com.smartfinance.planner.core.Result.Success).value
        assertTrue("double quote escaped", csv2.contains("\"Quote\"\"Thing\""))
        // newline inside notes -> quoted; RFC-4180 keeps the newline verbatim inside the quotes
        val normalizedCsv = csv2.replace("\r\n", "\n").replace("\r", "\n")
        assertTrue("newline in quoted notes", normalizedCsv.contains("\"line1\nline2, with comma\""))

        val txCsv = (repo.exportTransactionsCsv() as com.smartfinance.planner.core.Result.Success).value
        assertTrue("tx header", txCsv.lines()[0].contains("id,type,amount,category,description,date,linkedRequirementId,createdAt"))
        assertTrue("tx INR 10.05", txCsv.contains("10.05"))
        assertTrue("tx type", txCsv.contains("EXPENSE"))
    }

    // ---------- 7. Delete All Data empties all 4 tables atomically ----------

    @Test
    fun `delete all data empties all 4 tables atomically`() = runTest {
        val (store, daos, repo) = harness()
        seedFull(store, daos)
        val res = repo.deleteAllData()
        assertTrue("delete success", res is com.smartfinance.planner.core.Result.Success)
        assertEquals(0, daos.planResultDao.getAllPlanResults().size)
        assertEquals(0, daos.transactionDao.getAllTransactions().size)
        assertEquals(0, daos.requirementDao.getAllRequirements().size)
        assertEquals(0, daos.balanceDao.getBalance()?.let { 1 } ?: 0)
        assertTrue("balance row absent (safe as 0)", store.balance.isEmpty())
    }
}