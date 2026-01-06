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
    val activeGoals: List<String> = emptyList(),
    
    val weeklyActivity: Map<java.time.DayOfWeek, Double> = emptyMap(),
    val recentWorkouts: List<io.github.workouttracker.data.local.WorkoutEntity> = emptyList(),
    
    // Selection State
    val selectedType: io.github.workouttracker.data.local.WorkoutType = io.github.workouttracker.data.local.WorkoutType.PUSHUPS,
    val selectedGoal: io.github.workouttracker.data.local.GoalEntity? = null,
    val selectedGoalHistory: List<io.github.workouttracker.ui.screens.goals.HistoryStatus> = emptyList()
)

class DashboardViewModel(private val repository: WorkoutRepository) : ViewModel() {

    // State
    private val _selectedType = MutableStateFlow(io.github.workouttracker.data.local.WorkoutType.PUSHUPS)
    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        loadDashboardData()
    }

    fun selectType(type: io.github.workouttracker.data.local.WorkoutType) {
        _selectedType.value = type
    }
    
    private fun loadDashboardData() {
        viewModelScope.launch {
            val start = DateUtils.getStartOfDay()
            val end = DateUtils.getEndOfDay()
            
            // 1. Today's Stats (Global/Aggregate for the top cards)
            val todayStatsFlow = combine(
                repository.getTotalReps(WorkoutType.PUSHUPS, start, end),
                repository.getTotalReps(WorkoutType.PULLUPS, start, end),
                repository.getTotalReps(WorkoutType.SQUATS, start, end),
                repository.getTotalDistance(WorkoutType.RUNNING, start, end),
                repository.getTotalDistance(WorkoutType.BIKING, start, end)
            ) { pushups, pullups, squats, runDist, bikeDist ->
                 listOf(pushups ?: 0, pullups ?: 0, squats ?: 0, runDist ?: 0.0, bikeDist ?: 0.0)
            }

            // 2. Combine Everything
            combine(
                _selectedType,
                repository.getAllWorkouts(),
                repository.getAllGoals(),
                todayStatsFlow
            ) { selectedType, allWorkouts, allGoals, stats ->
                
                // Parse Today's Stats
                val pushupsToday = stats[0] as Int
                val pullupsToday = stats[1] as Int
                val squatsToday = stats[2] as Int
                val runDistanceToday = stats[3] as Double
                val bikeDistanceToday = stats[4] as Double
                
                // Filter Workouts by Selected Type for Context-Awareness
                val typeWorkouts = allWorkouts.filter { it.type == selectedType }
                
                // Weekly Activity (Filtered & Aggregated by Volume)
                val today = java.time.LocalDate.now()
                val weekAgo = today.minusDays(6)
                val zone = java.time.ZoneId.systemDefault()
                
                // Determine if we are summing Reps or Distance
                val isDistance = selectedType == WorkoutType.RUNNING || selectedType == WorkoutType.BIKING
                
                val weeklyStats = typeWorkouts
                    .filter { 
                        val date = java.time.Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate()
                        !date.isBefore(weekAgo) && !date.isAfter(today)
                    }
                    .groupBy { 
                         java.time.Instant.ofEpochMilli(it.timestamp).atZone(zone).dayOfWeek 
                    }
                    .mapValues { entry ->
                        if (isDistance) {
                            entry.value.sumOf { it.distanceKm }
                        } else {
                            entry.value.sumOf { it.reps }.toDouble()
                        }
                    }
                
                // Recent Workouts (Filtered)
                val recent = typeWorkouts.sortedByDescending { it.timestamp }.take(3)
                
                // Selected Goal
                val relevantGoals = allGoals.filter { it.type == selectedType }
                val goal = relevantGoals.sortedBy { 
                    when(it.frequency) {
                        "DAILY" -> 0
                        "WEEKLY" -> 1
                        "MONTHLY" -> 2
                        else -> 3
                    }
                }.firstOrNull()

                DashboardUiState(
                    pushupsToday = pushupsToday,
                    pullupsToday = pullupsToday,
                    squatsToday = squatsToday,
                    runDistanceToday = runDistanceToday,
                    bikeDistanceToday = bikeDistanceToday,
                    
                    weeklyActivity = weeklyStats,
                    recentWorkouts = recent,
                    
                    selectedType = selectedType,
                    selectedGoal = goal,
                    selectedGoalHistory = emptyList() 
                )
            }.collect { newState ->
                _uiState.value = newState
            }
        }
    }
    
    // We can keep this public if needed, or just let UI use uiState.selectedGoal
    // We can keep this public if needed, or just let UI use uiState.selectedGoal
    fun getGoalForType(type: io.github.workouttracker.data.local.WorkoutType): io.github.workouttracker.data.local.GoalEntity? {
        // This is now redundant as state drives the UI, but kept for compatibility if needed.
        // It relies on the current state's selectedGoal if types match, otherwise null.
        return if (_uiState.value.selectedType == type) _uiState.value.selectedGoal else null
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
