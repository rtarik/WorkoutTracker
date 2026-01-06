package io.github.workouttracker.ui.screens.goals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.local.GoalEntity
import io.github.workouttracker.data.local.WorkoutType
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GoalsViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    val goals: StateFlow<List<GoalEntity>> = repository.getAllGoals()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Form State
    var selectedType by mutableStateOf(WorkoutType.PUSHUPS)
    var targetReps by mutableStateOf("")
    var targetDistance by mutableStateOf("")
    var frequency by mutableStateOf("DAILY") // DAILY, WEEKLY, MONTHLY

    fun addGoal(onComplete: () -> Unit) {
        viewModelScope.launch {
            val reps = targetReps.toIntOrNull() ?: 0
            val dist = targetDistance.toDoubleOrNull() ?: 0.0
            
            if (reps > 0 || dist > 0.0) {
                val goal = GoalEntity(
                    type = selectedType,
                    targetReps = reps,
                    targetDistanceKm = dist,
                    frequency = frequency
                )
                repository.insertGoal(goal)
                resetForm()
                onComplete()
            }
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    private fun resetForm() {
        targetReps = ""
        targetDistance = ""
        frequency = "DAILY"
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                GoalsViewModel(application.container.workoutRepository)
            }
        }
    }
}
