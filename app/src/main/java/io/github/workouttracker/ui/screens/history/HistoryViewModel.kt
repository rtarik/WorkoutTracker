package io.github.workouttracker.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.local.WorkoutEntity
import io.github.workouttracker.data.local.WorkoutType
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class HistoryViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    fun deleteWorkout(workout: WorkoutEntity) {
        viewModelScope.launch {
            repository.deleteWorkout(workout)
        }
    }

    val history: StateFlow<List<WorkoutEntity>> = repository.getAllWorkouts()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Simplified Analytics: Group by Type and calculates totals
    // In a real app, this would be more granular (day/week/month)
    val analytics: StateFlow<List<AnalyticsItem>> = history.map { workouts ->
        val grouped = workouts.groupBy { it.type }
        grouped.map { (type, list) ->
            AnalyticsItem(
                type = type,
                totalSessions = list.size,
                totalReps = list.sumOf { it.reps },
                totalDistance = list.sumOf { it.distanceKm },
                totalDuration = list.sumOf { it.durationMillis }
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                HistoryViewModel(application.container.workoutRepository)
            }
        }
    }
}

data class AnalyticsItem(
    val type: WorkoutType,
    val totalSessions: Int,
    val totalReps: Int,
    val totalDistance: Double,
    val totalDuration: Long
)

fun formatTimestamp(timestamp: Long): String {
    return Instant.ofEpochMilli(timestamp)
        .atZone(ZoneId.systemDefault())
        .format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm"))
}
