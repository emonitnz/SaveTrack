package com.emon.savetrack.ui.history

import com.emon.savetrack.data.local.Transaction
import com.emon.savetrack.data.local.TransactionType
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

/**
 * Groups transactions into weeks (Monday to Sunday), newest week first.
 * Used by the Weekly History screen and the Summary chart.
 */
object WeekGrouper {

    fun group(transactions: List<Transaction>): List<WeekSummary> {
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
