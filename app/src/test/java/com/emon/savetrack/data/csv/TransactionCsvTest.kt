package com.emon.savetrack.data.csv

import com.emon.savetrack.data.local.Transaction
import com.emon.savetrack.data.local.TransactionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TransactionCsvTest {

    private val sample = listOf(
        Transaction(type = TransactionType.INCOME, amount = 1000.0, itemName = "Earning", date = 1_795_300_000_000),
        Transaction(type = TransactionType.EXPENSE, amount = 12.5, itemName = "Pak'nSave, Hamilton",
            date = 1_795_300_100_000, reason = "groceries \"weekly\""),
        Transaction(type = TransactionType.EXPENSE, amount = 4.8, itemName = "Z Energy",
            date = 1_795_300_200_000, needsReason = true)
    )

    @Test
    fun writeThenReadGivesSameData() {
        val result = TransactionCsv.read(TransactionCsv.write(sample))
        assertEquals(0, result.skippedRows)
        assertEquals(sample, result.transactions)
    }

    @Test
    fun headerIsFirstLine() {
        val firstLine = TransactionCsv.write(sample).lineSequence().first()
        assertEquals("date,type,amount,item,reason,needs_reason,timestamp_ms", firstLine)
    }

    @Test
    fun badRowsAreSkipped() {
        val csv = "date,type,amount,item,reason,needs_reason,timestamp_ms\n" +
            "2026-11-22 10:00:00,EXPENSE,abc,Lunch,,false,\n" +
            "2026-11-22 11:00:00,EXPENSE,9.50,Coffee,,false,\n"
        val result = TransactionCsv.read(csv)
        assertEquals(1, result.transactions.size)
        assertEquals(1, result.skippedRows)
        assertEquals("Coffee", result.transactions[0].itemName)
    }

    @Test
    fun worksWithoutTimestampColumn() {
        val csv = "date,type,amount,item\n2026-11-22 09:30:00,INCOME,500,Salary\n"
        val result = TransactionCsv.read(csv)
        assertEquals(1, result.transactions.size)
        assertEquals(500.0, result.transactions[0].amount, 0.001)
    }

    @Test
    fun notASaveTrackFileImportsNothing() {
        val result = TransactionCsv.read("name,phone\nBob,021555\n")
        assertTrue(result.transactions.isEmpty())
    }
}
