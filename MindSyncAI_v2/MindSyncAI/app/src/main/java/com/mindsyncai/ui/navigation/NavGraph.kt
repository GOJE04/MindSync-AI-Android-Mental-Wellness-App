package com.mindsyncai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mindsyncai.ui.screens.*
import com.mindsyncai.viewmodel.*

sealed class Screen(val route: String) {
    object Home     : Screen("home")
    object Mood     : Screen("mood")
    object Journal  : Screen("journal")
    object Breathe  : Screen("breathe")
    object Insights : Screen("insights")
    object SOS      : Screen("sos")
    object Wellness : Screen("wellness")
}

@Composable
fun MindSyncNavGraph(
    navController: NavHostController,
    moodViewModel: MoodViewModel,
    journalViewModel: JournalViewModel,
    breathingViewModel: BreathingViewModel,
    wellnessViewModel: WellnessViewModel,
) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                moodViewModel    = moodViewModel,
                journalViewModel = journalViewModel,
                wellnessViewModel= wellnessViewModel,
                onNavigate       = { navController.navigate(it) },
            )
        }
        composable(Screen.Mood.route) {
            MoodScreen(viewModel = moodViewModel)
        }
        composable(Screen.Journal.route) {
            JournalScreen(viewModel = journalViewModel)
        }
        composable(Screen.Breathe.route) {
            BreatheScreen(viewModel = breathingViewModel)
        }
        composable(Screen.Insights.route) {
            InsightsScreen(
                moodViewModel    = moodViewModel,
                journalViewModel = journalViewModel,
                breathingViewModel = breathingViewModel,
            )
        }
        composable(Screen.SOS.route) {
            SOSScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Wellness.route) {
            WellnessScreen(viewModel = wellnessViewModel)
        }
    }
}
