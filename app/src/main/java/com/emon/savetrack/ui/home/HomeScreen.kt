package com.emon.savetrack.ui.home

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.ui.graphics.Color
import com.emon.savetrack.ui.theme.GradientGold
import com.emon.savetrack.ui.theme.SavingsGradient
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.emon.savetrack.R
import com.emon.savetrack.ui.theme.SaveTrackTheme

/**
 * Stateful Home screen composable.
 * Collects state from HomeViewModel and manages user navigation actions.
 */
@Composable
fun HomeScreen(
    onNavigateToAddWeek: () -> Unit,
    onNavigateToHistory: () -> Unit,
    onNavigateToNeedsReason: () -> Unit,
    onNavigateToSummary: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    // Collect the UI state with lifecycle awareness
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Re-checked every time the user comes back from Settings
    var walletTrackingOn by remember { mutableStateOf(isNotificationAccessOn(context)) }
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        walletTrackingOn = isNotificationAccessOn(context)
    }

    HomeScreenContent(
        uiState = uiState,
        walletTrackingOn = walletTrackingOn,
        onNavigateToAddWeek = onNavigateToAddWeek,
        onNavigateToHistory = onNavigateToHistory,
        onNavigateToNeedsReason = onNavigateToNeedsReason,
        onNavigateToSummary = onNavigateToSummary,
        onTurnOnWalletTracking = {
            context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
        }
    )
}

/** True when the user has given SaveTrack notification access in Settings. */
private fun isNotificationAccessOn(context: Context): Boolean =
    NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)

/**
 * Stateless Home screen UI layout.
 * Separated from state collection for easy UI previewing and modularity.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenContent(
    uiState: HomeUiState,
    onNavigateToAddWeek: () -> Unit,
    onNavigateToHistory: () -> Unit,
    modifier: Modifier = Modifier,
    walletTrackingOn: Boolean = true,
    onNavigateToNeedsReason: () -> Unit = {},
    onNavigateToSummary: () -> Unit = {},
    onTurnOnWalletTracking: () -> Unit = {}
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.home_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Big gradient card showing Total Savings in NZD
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SavingsGradient)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.Start
                ) {
                    Text(
                        text = stringResource(R.string.total_savings_title),
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = uiState.formattedTotalSavings(),
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.home_tagline),
                        style = MaterialTheme.typography.labelLarge,
                        color = GradientGold
                    )
                }
            }

            // Full-width Primary Button for "Add This Week" with an add icon
            Button(
                onClick = onNavigateToAddWeek,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.cd_add_icon)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = stringResource(R.string.btn_add_this_week))
                }
            }

            // Full-width Outlined Button for "Weekly History" with a history icon
            OutlinedButton(
                onClick = onNavigateToHistory,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = stringResource(R.string.cd_history_icon)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = stringResource(R.string.btn_weekly_history))
                }
            }

            // Summary: all weeks in one chart
            OutlinedButton(
                onClick = onNavigateToSummary,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.BarChart,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(text = stringResource(R.string.btn_summary))
                }
            }

            // Reminder: Google Wallet expenses waiting for a reason
            if (uiState.needsReasonCount > 0) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigateToNeedsReason() },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                        contentColor = MaterialTheme.colorScheme.onTertiaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.EditNote, contentDescription = null)
                        Spacer(modifier = Modifier.size(12.dp))
                        Text(
                            text = if (uiState.needsReasonCount == 1)
                                stringResource(R.string.needs_reason_one)
                            else
                                stringResource(R.string.needs_reason_many, uiState.needsReasonCount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // One-time setup: ask the user to allow notification access
            if (!walletTrackingOn) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null)
                            Spacer(modifier = Modifier.size(12.dp))
                            Text(
                                text = stringResource(R.string.wallet_setup_title),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = stringResource(R.string.wallet_setup_body),
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = onTurnOnWalletTracking) {
                            Text(stringResource(R.string.wallet_setup_button))
                        }
                    }
                }
            }
        }
    }
}

// Preview in Light Mode
@Preview(showBackground = true, name = "Light Mode")
@Composable
fun HomeScreenPreviewLight() {
    SaveTrackTheme(darkTheme = false) {
        HomeScreenContent(
            uiState = HomeUiState(totalSavings = 1250.00, needsReasonCount = 2),
            walletTrackingOn = false,
            onNavigateToAddWeek = {},
            onNavigateToHistory = {}
        )
    }
}

// Preview in Dark Mode
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, name = "Dark Mode")
@Composable
fun HomeScreenPreviewDark() {
    SaveTrackTheme(darkTheme = true) {
        HomeScreenContent(
            uiState = HomeUiState(totalSavings = 1250.00, needsReasonCount = 2),
            walletTrackingOn = false,
            onNavigateToAddWeek = {},
            onNavigateToHistory = {}
        )
    }
}