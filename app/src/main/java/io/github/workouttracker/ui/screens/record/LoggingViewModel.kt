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
import io.github.workouttracker.data.repository.UserPreferencesRepository
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.launch

class LoggingViewModel(
    private val repository: WorkoutRepository,
    private val userPreferencesRepository: UserPreferencesRepository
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
    
    fun loadDefaults(type: WorkoutType) {
        viewModelScope.launch {
            when(type) {
                WorkoutType.PUSHUPS -> {
                     userPreferencesRepository.defaultPushupsReps.collect { repsInput = it } 
                }
                WorkoutType.PULLUPS -> {
                     userPreferencesRepository.defaultPullupsReps.collect { repsInput = it }
                }
                WorkoutType.SQUATS -> {
                     userPreferencesRepository.defaultSquatsReps.collect { repsInput = it }
                }
                WorkoutType.RUNNING -> {
                     launch { userPreferencesRepository.defaultRunningDistance.collect { distanceInput = it } }
                     launch { userPreferencesRepository.defaultRunningDuration.collect { durationOnput = it } }
                }
                WorkoutType.BIKING -> {
                     launch { userPreferencesRepository.defaultBikingDistance.collect { distanceInput = it } }
                     launch { userPreferencesRepository.defaultBikingDuration.collect { durationOnput = it } }
                }
            }
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                LoggingViewModel(
                    application.container.workoutRepository,
                    application.container.userPreferencesRepository
                )
            }
        }
    }
}
