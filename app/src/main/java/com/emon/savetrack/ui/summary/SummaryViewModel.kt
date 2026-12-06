package com.emon.savetrack.ui.summary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emon.savetrack.data.repository.TransactionRepository
import com.emon.savetrack.ui.history.WeekGrouper
import com.emon.savetrack.ui.history.WeekSummary
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/** Everything the Summary screen shows. */
data class SummaryUiState(
    val weeks: List<WeekSummary> = emptyList(),   // oldest first, for the chart
    val totalEarned: Double = 0.0,
    val totalSpent: Double = 0.0,
    val totalSaved: Double = 0.0,
    val spentPercent: Double = 0.0,                // all weeks together
    val bestWeek: WeekSummary? = null,             // lowest share spent
    val biggestSpendWeek: WeekSummary? = null
)

/**
 * ViewModel for the Summary screen: every week's earnings and spending,
 * plus all-time totals.
 */
class SummaryViewModel(
    repository: TransactionRepository
) : ViewModel() {

    val uiState: StateFlow<SummaryUiState> = repository.allTransactions
        .map { transactions ->
            val weeks = WeekGrouper.group(transactions).sortedBy { it.weekStart }
            val earned = weeks.sumOf { it.earned }
            val spent = weeks.sumOf { it.spent }
            SummaryUiState(
                weeks = weeks,
                totalEarned = earned,
                totalSpent = spent,
                totalSaved = earned - spent,
                spentPercent = if (earned > 0) spent / earned * 100 else 0.0,
                bestWeek = weeks.filter { it.earned > 0 }.minByOrNull { it.spentPercent },
                biggestSpendWeek = weeks.filter { it.spent > 0 }.maxByOrNull { it.spent }
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SummaryUiState()
        )
}
