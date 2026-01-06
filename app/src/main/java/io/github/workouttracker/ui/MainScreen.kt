package io.github.workouttracker.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import io.github.workouttracker.ui.navigation.Screen
import io.github.workouttracker.ui.navigation.WorkoutNavGraph

@Composable
fun MainScreen() {
    val navController = rememberNavController()
    
    val screens = listOf(
        Screen.Dashboard,
        Screen.Record,
        Screen.History,
        Screen.Goals,
        Screen.Settings
    )

    Scaffold(
        bottomBar = {
            NavigationBar {
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = navBackStackEntry?.destination
                
                screens.forEach { screen ->
                    NavigationBarItem(
                        icon = { 
                            // Use specific icon if available, else a fallback (like Add for Record)
                            if (screen == Screen.Record) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = screen.title)
                            } else {
                                screen.icon?.let { Icon(it, contentDescription = screen.title) } 
                                    ?: Icon(Icons.Default.Add, contentDescription = screen.title)
                            }
                        },
                        label = {
    Text(
        if (screen == Screen.Record) "Record" else screen.title
    )
},
                        selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true,
                        onClick = {
                            navController.navigate(screen.route) {
                                // Pop up to the start destination of the graph to
                                // avoid building up a large stack of destinations
                                // on the back stack as users select items
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                // Avoid multiple copies of the same destination when
                                // reselecting the same item
                                launchSingleTop = true
                                // Restore state when reselecting a previously selected item
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        WorkoutNavGraph(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}
