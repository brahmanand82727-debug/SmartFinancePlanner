package com.smartfinance.planner.data.export

import com.smartfinance.planner.data.local.entity.RequirementEntity
import com.smartfinance.planner.data.local.entity.TransactionEntity

/**
 * RFC-4180 CSV exporter. Money is integer INR from Long paise (never Float/Double).
 * Dates are deterministic ISO-8601 UTC: yyyy-MM-dd'T'HH:mm:ss'Z'.
 * Fields containing comma/quote/CR/LF are quoted and inner quotes doubled.
 */
object CsvExporter {

    private const val INR_SCALE = 100L

    fun formatInr(paise: Long): String {
        val sign = if (paise < 0) "-" else ""
        val abs = kotlin.math.abs(paise)
        val rupees = abs / INR_SCALE
        val fraction = abs % INR_SCALE
        return "$sign$rupees.${fraction.toString().padStart(2, '0')}"
    }

    private fun isoUtc(epochMillis: Long): String {
        val s = java.text.SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", java.util.Locale.US)
        s.timeZone = java.util.TimeZone.getTimeZone("UTC")
        return s.format(java.util.Date(epochMillis))
    }

    private fun esc(value: String): String {
        val needsQuote = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        return if (needsQuote) "\"${value.replace("\"", "\"\"")}\"" else value
    }

    private fun csvRow(fields: List<String>): String = fields.joinToString(",")

    fun requirementsCsv(rows: List<RequirementEntity>): String {
        val header = listOf("id", "name", "expectedPrice", "quantity", "purchasedUnits", "category", "priority", "needWant", "desiredDate", "notes", "status", "createdAt", "updatedAt")
        val sb = StringBuilder()
        sb.append(csvRow(header)).append('\n')
        rows.sortedBy { it.id }.forEach { r ->
            val fields = listOf(
                r.id.toString(),
                esc(r.name),
                formatInr(r.expectedPrice),
                r.quantity.toString(),
                r.purchasedUnits.toString(),
                esc(r.category),
                r.priority.name,
                r.needWant.name,
                r.desiredDate?.let { isoUtc(it) } ?: "",
                esc(r.notes ?: ""),
                r.status.name,
                r.createdAt.toString(),
                r.updatedAt.toString()
            )
            sb.append(csvRow(fields)).append('\n')
        }
        return sb.toString()
    }

    fun transactionsCsv(rows: List<TransactionEntity>): String {
        val header = listOf("id", "type", "amount", "category", "description", "date", "linkedRequirementId", "createdAt")
        val sb = StringBuilder()
        sb.append(csvRow(header)).append('\n')
        rows.sortedBy { it.id }.forEach { t ->
            val fields = listOf(
                t.id.toString(),
                t.type.name,
                formatInr(t.amount),
                esc(t.category),
                esc(t.description ?: ""),
                isoUtc(t.date),
                t.linkedRequirementId?.toString() ?: "",
                t.createdAt.toString()
            )
            sb.append(csvRow(fields)).append('\n')
        }
        return sb.toString()
    }
}