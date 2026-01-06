package io.github.workouttracker.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.local.WorkoutType
import io.github.workouttracker.data.repository.WorkoutRepository
import io.github.workouttracker.util.DateUtils
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

data class DashboardUiState(
    val pushupsToday: Int = 0,
    val pullupsToday: Int = 0,
    val squatsToday: Int = 0,
    val runDistanceToday: Double = 0.0,
    val bikeDistanceToday: Double = 0.0,
    
    // Simplified goal summaries for now
    val activeGoals: List<String> = emptyList()
)

class DashboardViewModel(private val repository: WorkoutRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadTodayStats()
    }

    private fun loadTodayStats() {
        viewModelScope.launch {
            val start = DateUtils.getStartOfDay()
            val end = DateUtils.getEndOfDay()
            
            combine(
                repository.getTotalReps(WorkoutType.PUSHUPS, start, end),
                repository.getTotalReps(WorkoutType.PULLUPS, start, end),
                repository.getTotalReps(WorkoutType.SQUATS, start, end),
                repository.getTotalDistance(WorkoutType.RUNNING, start, end),
                repository.getTotalDistance(WorkoutType.BIKING, start, end)
            ) { pushups, pullups, squats, runDist, bikeDist ->
                DashboardUiState(
                    pushupsToday = pushups ?: 0,
                    pullupsToday = pullups ?: 0,
                    squatsToday = squats ?: 0,
                    runDistanceToday = runDist ?: 0.0,
                    bikeDistanceToday = bikeDist ?: 0.0
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                val repository = application.container.workoutRepository
                DashboardViewModel(repository)
            }
        }
    }
}
