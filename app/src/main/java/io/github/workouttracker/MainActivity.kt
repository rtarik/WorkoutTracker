package io.github.workouttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import io.github.workouttracker.ui.MainScreen
import io.github.workouttracker.ui.theme.WorkoutTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as MyWorkoutApp).container
        
        setContent {
            val theme by appContainer.userPreferencesRepository.theme.collectAsState(initial = io.github.workouttracker.data.local.AppTheme.Orange)
            
            WorkoutTrackerTheme(appTheme = theme) {
                MainScreen()
            }
        }
    }
}