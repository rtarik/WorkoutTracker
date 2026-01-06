package io.github.workouttracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.local.AppTheme
import io.github.workouttracker.data.repository.UserPreferencesRepository
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val workoutRepository: WorkoutRepository,
    private val userPreferencesRepository: UserPreferencesRepository
) : ViewModel() {

    val currentTheme = userPreferencesRepository.theme.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = AppTheme.Orange
    )

    // Defaults
    val defaultPushups = userPreferencesRepository.defaultPushupsReps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "20")
    val defaultPullups = userPreferencesRepository.defaultPullupsReps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "5")
    val defaultSquats = userPreferencesRepository.defaultSquatsReps.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "15")
    
    val defaultRunningDistance = userPreferencesRepository.defaultRunningDistance.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "6.0")
    val defaultRunningDuration = userPreferencesRepository.defaultRunningDuration.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "30")
    
    val defaultBikingDistance = userPreferencesRepository.defaultBikingDistance.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "22.0")
    val defaultBikingDuration = userPreferencesRepository.defaultBikingDuration.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "80")

    fun updateTheme(theme: AppTheme) {
        viewModelScope.launch {
            userPreferencesRepository.saveTheme(theme)
        }
    }
    
    fun updateDefaultStrength(type: String, reps: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveDefaultStrength(type, reps)
        }
    }
    
    fun updateDefaultCardio(type: String, distance: String, duration: String) {
        viewModelScope.launch {
            userPreferencesRepository.saveDefaultCardio(type, distance, duration)
        }
    }

    fun resetAllData() {
        viewModelScope.launch {
            workoutRepository.clearAllData()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                SettingsViewModel(
                    application.container.workoutRepository,
                    application.container.userPreferencesRepository
                )
            }
        }
    }
}
