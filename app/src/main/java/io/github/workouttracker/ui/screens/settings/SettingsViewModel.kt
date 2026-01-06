package io.github.workouttracker.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    fun resetAllData() {
        viewModelScope.launch {
            repository.clearAllData()
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                SettingsViewModel(application.container.workoutRepository)
            }
        }
    }
}
