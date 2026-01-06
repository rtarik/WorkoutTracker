package io.github.workouttracker.ui.screens.record

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.local.WorkoutEntity
import io.github.workouttracker.data.local.WorkoutType
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.launch

class LoggingViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    var repsInput by mutableStateOf("")
    var distanceInput by mutableStateOf("")
    var durationOnput by mutableStateOf("") // In minutes
    var notesInput by mutableStateOf("")
    var selectedVariation by mutableStateOf("")
    
    // UI Event: Save
    fun saveWorkout(type: WorkoutType, onSaved: () -> Unit) {
        viewModelScope.launch {
            val timestamp = System.currentTimeMillis()
            val reps = repsInput.toIntOrNull() ?: 0
            val distance = distanceInput.toDoubleOrNull() ?: 0.0
            val durationMinutes = durationOnput.toLongOrNull() ?: 0L
            val durationMillis = durationMinutes * 60 * 1000
            
            val workout = WorkoutEntity(
                type = type,
                timestamp = timestamp,
                reps = reps,
                distanceKm = distance,
                durationMillis = durationMillis,
                variation = if (selectedVariation.isBlank()) null else selectedVariation,
                notes = if (notesInput.isBlank()) null else notesInput
            )
            
            repository.insertWorkout(workout)
            onSaved()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                LoggingViewModel(application.container.workoutRepository)
            }
        }
    }
}
