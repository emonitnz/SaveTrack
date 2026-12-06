package com.emon.savetrack.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.emon.savetrack.SaveTrackApplication
import com.emon.savetrack.ui.SaveTrackViewModelFactory
import com.emon.savetrack.ui.addweek.AddWeekScreen
import com.emon.savetrack.ui.addweek.AddWeekViewModel
import com.emon.savetrack.ui.history.HistoryScreen
import com.emon.savetrack.ui.history.HistoryViewModel
import com.emon.savetrack.ui.home.HomeScreen
import com.emon.savetrack.ui.home.HomeViewModel
import com.emon.savetrack.ui.needsreason.NeedsReasonScreen
import com.emon.savetrack.ui.needsreason.NeedsReasonViewModel
import com.emon.savetrack.ui.summary.SummaryScreen
import com.emon.savetrack.ui.summary.SummaryViewModel

/**
 * Defines navigation routes for the SaveTrack app.
 */
sealed class Screen(val route: String) {
    object Home : Screen("home")
    object AddWeek : Screen("add_week")
    object History : Screen("history")
    object NeedsReason : Screen("needs_reason")
    object Summary : Screen("summary")
}

/**
 * AppNavHost manages screen navigation using Jetpack Navigation Compose and manual DI.
 */
@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    startDestination: String = Screen.Home.route
) {
    val context = LocalContext.current
    val app = context.applicationContext as SaveTrackApplication
    val factory = remember { SaveTrackViewModelFactory(app.repository) }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        // Route 1: Home screen
        composable(Screen.Home.route) {
            val homeViewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                onNavigateToAddWeek = { navController.navigate(Screen.AddWeek.route) },
                onNavigateToHistory = { navController.navigate(Screen.History.route) },
                onNavigateToNeedsReason = { navController.navigate(Screen.NeedsReason.route) },
                onNavigateToSummary = { navController.navigate(Screen.Summary.route) },
                viewModel = homeViewModel
            )
        }

        // Route 2: Add Week screen
        composable(Screen.AddWeek.route) {
            val addWeekViewModel: AddWeekViewModel = viewModel(factory = factory)
            AddWeekScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = addWeekViewModel
            )
        }

        // Route 3: History screen
        composable(Screen.History.route) {
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)
            HistoryScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = historyViewModel
            )
        }

        // Route 4: Expenses from Google Wallet that need a reason
        composable(Screen.NeedsReason.route) {
            val needsReasonViewModel: NeedsReasonViewModel = viewModel(factory = factory)
            NeedsReasonScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = needsReasonViewModel
            )
        }

        // Route 5: Summary chart of all weeks
        composable(Screen.Summary.route) {
            val summaryViewModel: SummaryViewModel = viewModel(factory = factory)
            SummaryScreen(
                onNavigateBack = { navController.popBackStack() },
                viewModel = summaryViewModel
            )
        }
    }
}