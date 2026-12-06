package com.emon.savetrack.ui.history

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emon.savetrack.data.csv.TransactionCsv
import com.emon.savetrack.data.local.Transaction
import com.emon.savetrack.data.local.TransactionType
import com.emon.savetrack.data.repository.TransactionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Summary of one week (Monday to Sunday) shown as a card on the History screen.
 */
data class WeekSummary(
    val weekStart: Long,          // Monday 00:00 in millis, used as a unique key
    val dateRangeText: String,    // e.g. "Mon 16 Nov – Sun 22 Nov"
    val earned: Double,
    val spent: Double,
    val saved: Double,
    val spentPercent: Double,     // spent / earned × 100 (0 if no earnings)
    val savedPercent: Double,     // saved / earned × 100 (0 if no earnings)
    val expenses: List<Transaction>
)

/**
 * ViewModel for HistoryScreen: groups all transactions into weeks, newest first.
 */
class HistoryViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    // One-off message for the Snackbar after an export or import
    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    fun messageShown() { _message.value = null }

    /** Writes every transaction to the CSV file the user picked. */
    fun exportCsv(uri: Uri, resolver: ContentResolver) {
        viewModelScope.launch {
            _message.value = try {
                val all = repository.getAllOnce()
                withContext(Dispatchers.IO) {
                    resolver.openOutputStream(uri, "wt")!!.bufferedWriter().use {
                        it.write(TransactionCsv.write(all))
                    }
                }
                "Exported ${all.size} entries"
            } catch (e: Exception) {
                "Export failed: ${e.message}"
            }
        }
    }

    /** Reads a SaveTrack CSV backup and adds the entries that aren't already saved. */
    fun importCsv(uri: Uri, resolver: ContentResolver) {
        viewModelScope.launch {
            _message.value = try {
                val text = withContext(Dispatchers.IO) {
                    resolver.openInputStream(uri)!!.bufferedReader().use { it.readText() }
                }
                val result = TransactionCsv.read(text)
                if (result.transactions.isEmpty()) {
                    "No entries found. Is this a SaveTrack CSV file?"
                } else {
                    val added = repository.importTransactions(result.transactions)
                    val alreadyThere = result.transactions.size - added
                    buildString {
                        append("Imported $added entries")
                        if (alreadyThere > 0) append(", $alreadyThere already saved")
                        if (result.skippedRows > 0) append(", ${result.skippedRows} unreadable rows skipped")
                    }
                }
            } catch (e: Exception) {
                "Import failed: ${e.message}"
            }
        }
    }

    // Every time the database changes, the weeks are recalculated automatically.
    val weeks: StateFlow<List<WeekSummary>> = repository.allTransactions
        .map { transactions -> groupByWeek(transactions) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    private fun groupByWeek(transactions: List<Transaction>): List<WeekSummary> {
        return transactions
            .groupBy { weekStartOf(it.date) }          // key = Monday of that week
            .map { (weekStart, weekTxs) -> buildSummary(weekStart, weekTxs) }
            .sortedByDescending { it.weekStart }        // newest week first
    }

    private fun buildSummary(weekStart: Long, weekTxs: List<Transaction>): WeekSummary {
        val earned = weekTxs.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val expenses = weekTxs.filter { it.type == TransactionType.EXPENSE }
            .sortedByDescending { it.date }
        val spent = expenses.sumOf { it.amount }
        val saved = earned - spent

        val spentPercent = if (earned > 0) spent / earned * 100 else 0.0
        val savedPercent = if (earned > 0) saved / earned * 100 else 0.0

        return WeekSummary(
            weekStart = weekStart,
            dateRangeText = formatRange(weekStart),
            earned = earned,
            spent = spent,
            saved = saved,
            spentPercent = spentPercent,
            savedPercent = savedPercent,
            expenses = expenses
        )
    }

    /** Returns Monday 00:00 of the week that [millis] falls in. */
    private fun weekStartOf(millis: Long): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // DAY_OF_WEEK: Sunday = 1, Monday = 2 ... Saturday = 7
        // daysSinceMonday: Monday = 0 ... Sunday = 6
        val daysSinceMonday = (cal.get(Calendar.DAY_OF_WEEK) + 5) % 7
        cal.add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
        return cal.timeInMillis
    }

    private fun formatRange(weekStart: Long): String {
        val sdf = SimpleDateFormat("EEE d MMM", Locale.ENGLISH)
        val cal = Calendar.getInstance().apply { timeInMillis = weekStart }
        val start = sdf.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 6)
        val end = sdf.format(cal.time)
        return "$start – $end"
    }
}
