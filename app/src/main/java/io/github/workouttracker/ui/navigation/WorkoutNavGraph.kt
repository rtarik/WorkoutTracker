package io.github.workouttracker.ui.navigation

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.NavGraph.Companion.findStartDestination // Added import
import androidx.navigation.NavType
import androidx.navigation.navArgument
import io.github.workouttracker.data.local.Converters
import io.github.workouttracker.data.local.WorkoutType
import io.github.workouttracker.ui.screens.dashboard.DashboardScreen
import io.github.workouttracker.ui.screens.goals.GoalsScreen
import io.github.workouttracker.ui.screens.history.HistoryScreen
import io.github.workouttracker.ui.screens.record.LoggingScreen
import io.github.workouttracker.ui.screens.record.RecordWorkoutScreen
import io.github.workouttracker.ui.screens.settings.SettingsScreen

@Composable
fun WorkoutNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route,
        modifier = modifier
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onRecordClick = { 
                    navController.navigate(Screen.Record.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                onStatsClick = { 
                    navController.navigate(Screen.History.route) {
                        popUpTo(navController.graph.findStartDestination().id) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
        composable(Screen.Record.route) {
            RecordWorkoutScreen(
                onWorkoutTypeSelected = { type ->
                    navController.navigate(Screen.Logging.createRoute(type.name))
                }
            )
        }
        composable(
            route = Screen.Logging.route,
            arguments = listOf(navArgument("type") { type = NavType.StringType })
        ) { backStackEntry ->
            val typeStr = backStackEntry.arguments?.getString("type")
            val type = typeStr?.let { Converters().toWorkoutType(it) } ?: WorkoutType.PUSHUPS
            LoggingScreen(
                type = type,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.History.route) {
            HistoryScreen()
        }
        composable(Screen.Goals.route) {
            GoalsScreen()
        }
        composable(Screen.Settings.route) {
            SettingsScreen()
        }
    }
}
