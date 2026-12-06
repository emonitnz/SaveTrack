package com.emon.savetrack.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * How healthy a week's spending is, based on the share of earnings spent.
 *   under 50%  -> Great (green)
 *   50% to 75% -> Careful (amber)
 *   over 75%   -> Over budget (red)
 */
enum class SpendHealth(val label: String, val color: Color) {
    GREAT("Great", SpendGood),
    CAREFUL("Careful", SpendCareful),
    OVER("Over budget", SpendBad);

    companion object {
        fun of(spentPercent: Double): SpendHealth = when {
            spentPercent < 50.0 -> GREAT
            spentPercent <= 75.0 -> CAREFUL
            else -> OVER
        }
    }
}
