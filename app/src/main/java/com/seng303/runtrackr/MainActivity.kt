package com.seng303.runtrackr

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.seng303.runtrackr.composables.AddRunScreen
import com.seng303.runtrackr.composables.HomeScreen
import com.seng303.runtrackr.composables.PreferencesScreen
import com.seng303.runtrackr.composables.RunDetailScreen
import com.seng303.runtrackr.ui.theme.RunTrackrTheme
import com.seng303.runtrackr.viewmodels.HomeViewModel
import com.seng303.runtrackr.viewmodels.RunViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var isDarkMode by rememberSaveable { mutableStateOf(false) }
            RunTrackrTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()
                val homeViewModel: HomeViewModel = viewModel()
                val runViewModel: RunViewModel = viewModel()

                NavHost(navController = navController, startDestination = "Home") {
                    composable("Home") {
                        HomeScreen(
                            viewModel = homeViewModel,
                            onAddRunClick = {
                                runViewModel.newRun()
                                navController.navigate("AddRun")},
                            onSettingsClick = {navController.navigate("Preference")},
                            onModeClick = {isDarkMode = !isDarkMode},
                            onEditRunClick = { run ->
                                runViewModel.setRun(run)
                                navController.navigate("RunDetails")})
                    }
                    composable("AddRun") {
                        AddRunScreen(
                            viewModel = runViewModel,
                            onSaveClick = { navController.popBackStack() },
                            onBackClick = { navController.popBackStack() })
                    }
                    composable("RunDetails") {
                        RunDetailScreen(
                            viewModel = runViewModel,
                            onSaveClick = {navController.popBackStack()},
                            onDeleteClick = {navController.popBackStack()},
                            onBackClick = {navController.popBackStack()})
                    }
                    composable("Preference") {
                        PreferencesScreen(
                            viewModel = homeViewModel,
                            onWeeklyGoalChange = {newGoal -> homeViewModel.updateGoal(newGoal)},
                            onResetAllRuns = {homeViewModel.resetAllRuns()},
                            onBackClick = {navController.popBackStack()})
                    }
                }
            }
        }
    }
}