package com.emon.savetrack.ui.history

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emon.savetrack.data.csv.TransactionCsv
import com.emon.savetrack.data.local.Transaction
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
        .map { transactions -> WeekGrouper.group(transactions) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
