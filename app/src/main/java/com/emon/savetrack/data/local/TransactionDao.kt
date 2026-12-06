package com.emon.savetrack.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for Room database transactions operations.
 */
@Dao
interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(transaction: Transaction)

    @Insert
    suspend fun insertAll(transactions: List<Transaction>)

    @Update
    suspend fun update(transaction: Transaction)

    @Delete
    suspend fun delete(transaction: Transaction)

    @Query("SELECT * FROM transactions ORDER BY date DESC")
    fun getAllTransactions(): Flow<List<Transaction>>

    @Query("SELECT * FROM transactions WHERE date >= :startDate AND date <= :endDate ORDER BY date DESC")
    fun getTransactionsBetween(startDate: Long, endDate: Long): Flow<List<Transaction>>

    /** Every transaction, read once (for CSV export and import). */
    @Query("SELECT * FROM transactions ORDER BY date ASC")
    suspend fun getAllOnce(): List<Transaction>

    /** Auto-tracked expenses still waiting for the user to add a reason. */
    @Query("SELECT * FROM transactions WHERE needsReason = 1 ORDER BY date DESC")
    fun getNeedsReason(): Flow<List<Transaction>>

    /**
     * Counts expenses with the same amount and name since [since].
     * Used to skip duplicates when Google Wallet updates or re-posts a notification.
     */
    @Query("SELECT COUNT(*) FROM transactions WHERE type = 'EXPENSE' AND amount = :amount AND itemName = :itemName AND date >= :since")
    suspend fun countSimilarSince(amount: Double, itemName: String, since: Long): Int
}
