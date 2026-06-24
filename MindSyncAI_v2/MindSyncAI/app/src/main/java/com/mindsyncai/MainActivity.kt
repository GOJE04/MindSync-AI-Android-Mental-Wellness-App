package com.mindsyncai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.mindsyncai.ui.components.MindSyncBottomBar
import com.mindsyncai.ui.navigation.MindSyncNavGraph
import com.mindsyncai.ui.navigation.Screen
import com.mindsyncai.ui.theme.MindSyncAITheme
import com.mindsyncai.viewmodel.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MindSyncAITheme { MindSyncApp() }
        }
    }
}

@Composable
fun MindSyncApp() {
    val navController       = rememberNavController()
    val moodViewModel: MoodViewModel           = viewModel()
    val journalViewModel: JournalViewModel     = viewModel()
    val breathingViewModel: BreathingViewModel = viewModel()
    val wellnessViewModel: WellnessViewModel   = viewModel()

    val currentRoute by navController.currentBackStackEntryAsState().let {
        remember { it }.value?.destination?.route.let { derivedStateOf { it } }
    }

    // Hide bottom bar on SOS screen (full focus)
    val showBottomBar = currentRoute != Screen.SOS.route

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (showBottomBar) {
                MindSyncBottomBar(
                    currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route,
                    onNavigate = { route ->
                        navController.navigate(route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState    = true
                        }
                    }
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(bottom = if (showBottomBar) padding.calculateBottomPadding() else 0.dp)) {
            MindSyncNavGraph(
                navController      = navController,
                moodViewModel      = moodViewModel,
                journalViewModel   = journalViewModel,
                breathingViewModel = breathingViewModel,
                wellnessViewModel  = wellnessViewModel,
            )
        }
    }
}
