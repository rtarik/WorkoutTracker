package io.github.workouttracker.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(val route: String, val title: String, val icon: ImageVector? = null) {
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Home)
    object Record : Screen("record", "Record Workout")
    object Logging : Screen("logging/{type}", "Log Workout") {
        fun createRoute(type: String) = "logging/$type"
    }
    object History : Screen("history", "History", Icons.Default.Analytics)
    object Goals : Screen("goals", "Goals", Icons.Default.Flag)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}
