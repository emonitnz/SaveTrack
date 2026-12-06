package com.emon.savetrack.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter

enum class TransactionType {
    INCOME,
    EXPENSE
}

class TransactionTypeConverter {
    @TypeConverter
    fun fromType(type: TransactionType): String = type.name

    @TypeConverter
    fun toType(value: String): TransactionType = TransactionType.valueOf(value)
}

/**
 * Room entity representing an income or expense transaction.
 *
 * reason      - why the money was spent (added later for auto-tracked expenses)
 * needsReason - true for expenses added automatically from Google Wallet,
 *               until the user writes a reason
 */
@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val type: TransactionType,
    val amount: Double,
    val itemName: String,
    val date: Long = System.currentTimeMillis(),
    val reason: String? = null,
    @ColumnInfo(defaultValue = "0")
    val needsReason: Boolean = false
)
