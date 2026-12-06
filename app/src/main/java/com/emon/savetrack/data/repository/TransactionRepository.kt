package com.emon.savetrack.data.repository

import com.emon.savetrack.data.local.Transaction
import com.emon.savetrack.data.local.TransactionDao
import com.emon.savetrack.data.local.TransactionType
import kotlinx.coroutines.flow.Flow

/**
 * Repository to manage transaction data operations.
 */
class TransactionRepository(private val transactionDao: TransactionDao) {

    val allTransactions: Flow<List<Transaction>> = transactionDao.getAllTransactions()

    val needsReason: Flow<List<Transaction>> = transactionDao.getNeedsReason()

    fun getTransactionsBetween(startDate: Long, endDate: Long): Flow<List<Transaction>> {
        return transactionDao.getTransactionsBetween(startDate, endDate)
    }

    suspend fun insertTransaction(transaction: Transaction) {
        transactionDao.insert(transaction)
    }

    suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction)
    }

    suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.delete(transaction)
    }

    /**
     * Saves an expense detected from a Google Wallet notification, marked "needs a reason".
     * Returns false if the same payment was already saved in the last 10 minutes.
     */
    suspend fun addAutoExpense(amount: Double, merchant: String, time: Long): Boolean {
        val tenMinutes = 10 * 60 * 1000L
        if (transactionDao.countSimilarSince(amount, merchant, time - tenMinutes) > 0) {
            return false
        }
        transactionDao.insert(
            Transaction(
                type = TransactionType.EXPENSE,
                amount = amount,
                itemName = merchant,
                date = time,
                needsReason = true
            )
        )
        return true
    }

    /** All transactions, for CSV export. */
    suspend fun getAllOnce(): List<Transaction> = transactionDao.getAllOnce()

    /**
     * Adds transactions from a CSV backup, skipping any that are already saved
     * (same type, amount, item and time). Returns how many were added.
     */
    suspend fun importTransactions(transactions: List<Transaction>): Int {
        fun key(t: Transaction) = "${t.type}|${"%.2f".format(t.amount)}|${t.itemName}|${t.date}"
        val existing = transactionDao.getAllOnce().map { key(it) }.toMutableSet()
        val toAdd = transactions.filter { existing.add(key(it)) }   // add() is false for duplicates
        if (toAdd.isNotEmpty()) transactionDao.insertAll(toAdd.map { it.copy(id = 0) })
        return toAdd.size
    }
}
