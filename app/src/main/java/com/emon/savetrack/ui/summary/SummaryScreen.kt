package com.emon.savetrack.ui.summary

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.emon.savetrack.R
import com.emon.savetrack.ui.history.WeekSummary
import com.emon.savetrack.ui.theme.EarnedBar
import com.emon.savetrack.ui.theme.GradientGold
import com.emon.savetrack.ui.theme.SaveTrackTheme
import com.emon.savetrack.ui.theme.SavingsGradient
import com.emon.savetrack.ui.theme.SpendHealth
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.roundToInt

private fun nzd(amount: Double): String =
    NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-NZ")).format(amount)

/** Short dollar label for the top of a bar, e.g. "$1.2k" or "$85". */
private fun shortNzd(amount: Double): String =
    if (amount >= 1000) "$" + "%.1f".format(amount / 1000) + "k" else "$" + amount.roundToInt()

/** "Mon 16 Nov – Sun 22 Nov" -> "16 Nov" */
private fun shortWeekLabel(week: WeekSummary): String =
    week.dateRangeText.substringBefore(" –").substringAfter(" ")

@Composable
fun SummaryScreen(
    onNavigateBack: () -> Unit,
    viewModel: SummaryViewModel
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SummaryContent(uiState = uiState, onNavigateBack = onNavigateBack)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryContent(
    uiState: SummaryUiState,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.summary_title)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back_button)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        if (uiState.weeks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.summary_empty),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.outline
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TotalsCard(uiState)
            ChartCard(uiState.weeks)
            HighlightsCard(uiState)
        }
    }
}

/** Gradient card with all-time totals. */
@Composable
private fun TotalsCard(state: SummaryUiState) {
    val health = SpendHealth.of(state.spentPercent)
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SavingsGradient)
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.summary_all_weeks, state.weeks.size),
                color = Color.White.copy(alpha = 0.85f),
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = nzd(state.totalSaved),
                color = Color.White,
                style = MaterialTheme.typography.displaySmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = stringResource(R.string.summary_saved_label),
                color = GradientGold,
                style = MaterialTheme.typography.labelLarge
            )
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                WhiteStat(stringResource(R.string.label_earned), nzd(state.totalEarned))
                WhiteStat(stringResource(R.string.label_spent), nzd(state.totalSpent))
                WhiteStat(stringResource(R.string.summary_spent_share), "%.0f%%".format(state.spentPercent))
            }
            HealthChip(health)
        }
    }
}

@Composable
private fun WhiteStat(label: String, value: String) {
    Column {
        Text(label, color = Color.White.copy(alpha = 0.8f), style = MaterialTheme.typography.bodySmall)
        Text(value, color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun HealthChip(health: SpendHealth, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(health.color)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Text(health.label, color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
    }
}

/** Earned vs spent bars for every week. Spent bars are coloured green / amber / red. */
@Composable
private fun ChartCard(weeks: List<WeekSummary>) {
    val maxValue = weeks.maxOf { maxOf(it.earned, it.spent) }.coerceAtLeast(1.0)
    val listState = rememberLazyListState()
    // Start scrolled to the newest week
    LaunchedEffect(weeks.size) { if (weeks.isNotEmpty()) listState.scrollToItem(weeks.lastIndex) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.summary_chart_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                LegendDot(EarnedBar, stringResource(R.string.label_earned))
                LegendDot(SpendHealth.GREAT.color, "< 50%")
                LegendDot(SpendHealth.CAREFUL.color, "50–75%")
                LegendDot(SpendHealth.OVER.color, "> 75%")
            }
            LazyRow(
                state = listState,
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                contentPadding = PaddingValues(horizontal = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
            ) {
                items(weeks, key = { it.weekStart }) { week ->
                    WeekBars(week, maxValue)
                }
            }
        }
    }
}

@Composable
private fun WeekBars(week: WeekSummary, maxValue: Double) {
    val chartHeight = 170.dp
    val spentColor = if (week.earned > 0) SpendHealth.of(week.spentPercent).color else SpendHealth.OVER.color
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight()) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.height(chartHeight + 18.dp)
        ) {
            Bar(week.earned, maxValue, chartHeight, EarnedBar)
            Bar(week.spent, maxValue, chartHeight, spentColor)
        }
        Spacer(Modifier.height(6.dp))
        Text(shortWeekLabel(week), style = MaterialTheme.typography.labelSmall)
        if (week.earned > 0) {
            Text(
                "%.0f%%".format(week.spentPercent),
                style = MaterialTheme.typography.labelSmall,
                color = spentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun Bar(value: Double, maxValue: Double, chartHeight: androidx.compose.ui.unit.Dp, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(shortNzd(value), fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Box(
            modifier = Modifier
                .width(22.dp)
                .height(chartHeight * (value / maxValue).toFloat().coerceAtLeast(0.02f))
                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                .background(color)
        )
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).clip(CircleShape).background(color))
        Spacer(Modifier.width(4.dp))
        Text(label, style = MaterialTheme.typography.labelSmall)
    }
}

/** Best week and biggest spending week. */
@Composable
private fun HighlightsCard(state: SummaryUiState) {
    if (state.bestWeek == null && state.biggestSpendWeek == null) return
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            state.bestWeek?.let {
                HighlightRow(
                    title = stringResource(R.string.summary_best_week),
                    value = "${it.dateRangeText} · spent %.0f%%".format(it.spentPercent)
                )
            }
            if (state.bestWeek != null && state.biggestSpendWeek != null) HorizontalDivider()
            state.biggestSpendWeek?.let {
                HighlightRow(
                    title = stringResource(R.string.summary_biggest_week),
                    value = "${it.dateRangeText} · ${nzd(it.spent)}"
                )
            }
        }
    }
}

@Composable
private fun HighlightRow(title: String, value: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        Text(value, style = MaterialTheme.typography.bodyMedium)
    }
}

@Preview(showBackground = true)
@Composable
fun SummaryPreview() {
    val weeks = listOf(
        WeekSummary(1, "Mon 2 Nov – Sun 8 Nov", 900.0, 720.0, 180.0, 80.0, 20.0, emptyList()),
        WeekSummary(2, "Mon 9 Nov – Sun 15 Nov", 1100.0, 640.0, 460.0, 58.2, 41.8, emptyList()),
        WeekSummary(3, "Mon 16 Nov – Sun 22 Nov", 1913.0, 332.5, 1580.5, 17.4, 82.6, emptyList())
    )
    SaveTrackTheme(darkTheme = false) {
        SummaryContent(
            uiState = SummaryUiState(
                weeks = weeks, totalEarned = 3913.0, totalSpent = 1692.5, totalSaved = 2220.5,
                spentPercent = 43.3, bestWeek = weeks[2], biggestSpendWeek = weeks[0]
            ),
            onNavigateBack = {}
        )
    }
}
