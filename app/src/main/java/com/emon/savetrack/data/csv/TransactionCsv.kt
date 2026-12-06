package com.emon.savetrack.data.csv

import com.emon.savetrack.data.local.Transaction
import com.emon.savetrack.data.local.TransactionType
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Converts transactions to and from CSV, for backup and restore.
 *
 * Columns: date, type, amount, item, reason, needs_reason, timestamp_ms
 *  - "date" is easy to read in Excel or Google Sheets
 *  - "timestamp_ms" keeps the exact time, so a restore can spot entries it already has
 *
 * Fields with commas, quotes or new lines are wrapped in quotes (standard CSV),
 * so an item like  Pak'nSave, Hamilton  survives the round trip.
 * Kept free of Android classes so it can be unit-tested on the computer.
 */
object TransactionCsv {

    val HEADER = listOf("date", "type", "amount", "item", "reason", "needs_reason", "timestamp_ms")

    private fun dateFormat() = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.ENGLISH)

    /** Result of reading a CSV file. */
    data class ReadResult(val transactions: List<Transaction>, val skippedRows: Int)

    fun write(transactions: List<Transaction>): String {
        val sdf = dateFormat()
        val sb = StringBuilder()
        sb.append(HEADER.joinToString(",")).append("\r\n")
        for (tx in transactions.sortedBy { it.date }) {
            val row = listOf(
                sdf.format(tx.date),
                tx.type.name,
                "%.2f".format(Locale.ENGLISH, tx.amount),
                tx.itemName,
                tx.reason.orEmpty(),
                tx.needsReason.toString(),
                tx.date.toString()
            )
            sb.append(row.joinToString(",") { escape(it) }).append("\r\n")
        }
        return sb.toString()
    }

    fun read(csv: String): ReadResult {
        val rows = parseRows(csv.removePrefix("﻿"))
        if (rows.isEmpty()) return ReadResult(emptyList(), 0)

        // Find columns by name, so the order in the file doesn't matter
        val header = rows.first().map { it.trim().lowercase() }
        fun col(name: String) = header.indexOf(name)
        val iDate = col("date"); val iType = col("type"); val iAmount = col("amount")
        val iItem = col("item"); val iReason = col("reason")
        val iNeeds = col("needs_reason"); val iStamp = col("timestamp_ms")
        if (iType < 0 || iAmount < 0 || iItem < 0 || (iDate < 0 && iStamp < 0)) {
            return ReadResult(emptyList(), rows.size - 1)   // not a SaveTrack file
        }

        val sdf = dateFormat()
        val result = mutableListOf<Transaction>()
        var skipped = 0
        for (row in rows.drop(1)) {
            if (row.all { it.isBlank() }) continue          // ignore empty lines
            try {
                fun get(i: Int) = if (i in row.indices) row[i].trim() else ""
                val type = TransactionType.valueOf(get(iType).uppercase())
                val amount = get(iAmount).replace("$", "").replace(",", "").toDouble()
                val item = get(iItem)
                val date = get(iStamp).toLongOrNull()
                    ?: sdf.parse(get(iDate))!!.time
                require(amount > 0 && item.isNotEmpty())
                result += Transaction(
                    type = type,
                    amount = amount,
                    itemName = item,
                    date = date,
                    reason = get(iReason).ifEmpty { null },
                    needsReason = get(iNeeds).equals("true", ignoreCase = true)
                )
            } catch (e: Exception) {
                skipped++                                    // bad row: skip it, keep going
            }
        }
        return ReadResult(result, skipped)
    }

    private fun escape(value: String): String =
        if (value.any { it == ',' || it == '"' || it == '\n' || it == '\r' })
            "\"" + value.replace("\"", "\"\"") + "\""
        else value

    /** Splits CSV text into rows of fields, handling quoted fields. */
    private fun parseRows(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < text.length) {
            val c = text[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < text.length && text[i + 1] == '"') { field.append('"'); i++ }
                    else inQuotes = false
                } else field.append(c)
            } else when (c) {
                '"' -> inQuotes = true
                ',' -> { row.add(field.toString()); field.clear() }
                '\r' -> {}
                '\n' -> { row.add(field.toString()); field.clear(); rows.add(row); row = mutableListOf() }
                else -> field.append(c)
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) { row.add(field.toString()); rows.add(row) }
        return rows
    }
}
