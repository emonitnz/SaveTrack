package com.emon.savetrack.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// SaveTrack brand: teal + amber (matches the app icon)

// Light theme
val Teal40 = Color(0xFF00897B)
val TealDark = Color(0xFF004D40)
val TealContainer = Color(0xFFB2F5EA)
val OnTealContainer = Color(0xFF00201C)
val Amber40 = Color(0xFFFF8F00)
val AmberContainer = Color(0xFFFFE0B2)
val OnAmberContainer = Color(0xFF2B1700)
val Mint = Color(0xFF26A69A)
val BackgroundLight = Color(0xFFF2FBF9)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFDDF3EF)

// Dark theme
val Teal80 = Color(0xFF4FD8C4)
val TealContainerDark = Color(0xFF00504A)
val Amber80 = Color(0xFFFFC46B)
val AmberContainerDark = Color(0xFF5C3B00)
val BackgroundDark = Color(0xFF0B1A19)
val SurfaceDark = Color(0xFF132523)
val SurfaceVariantDark = Color(0xFF1E3532)

// Gradient used on the big "Total Savings" cards
val SavingsGradient = Brush.linearGradient(listOf(Color(0xFF00BFA5), Color(0xFF00897B), Color(0xFF004D40)))
val GradientGold = Color(0xFFFFD54F)

// Spending health colours (used by the spending bars and the summary chart)
val SpendGood = Color(0xFF2E7D32)     // under 50% of earnings spent
val SpendCareful = Color(0xFFF9A825)  // 50% to 75%
val SpendBad = Color(0xFFD32F2F)      // over 75%
val EarnedBar = Color(0xFF00897B)
val SpentBar = Color(0xFFFF7043)
