package com.emon.savetrack.ui.needsreason

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emon.savetrack.data.local.Transaction
import com.emon.savetrack.data.repository.TransactionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel for the "Needs a reason" screen: lists Google Wallet expenses
 * that don't have a reason yet, and saves the reason the user types.
 */
class NeedsReasonViewModel(
    private val repository: TransactionRepository
) : ViewModel() {

    val items: StateFlow<List<Transaction>> = repository.needsReason
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun saveReason(transaction: Transaction, reason: String) {
        val trimmed = reason.trim()
        if (trimmed.isEmpty()) return
        viewModelScope.launch {
            // Once saved, the expense disappears from this list automatically (Flow)
            repository.updateTransaction(transaction.copy(reason = trimmed, needsReason = false))
        }
    }

    fun delete(transaction: Transaction) {
        viewModelScope.launch { repository.deleteTransaction(transaction) }
    }
}
