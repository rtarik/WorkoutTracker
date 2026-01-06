package io.github.workouttracker.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import io.github.workouttracker.data.local.AppTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private val THEME_KEY = stringPreferencesKey("app_theme")
    
    // Default Values Keys
    private val DEFAULT_PUSHUPS_REPS_KEY = stringPreferencesKey("default_pushups_reps")
    private val DEFAULT_PULLUPS_REPS_KEY = stringPreferencesKey("default_pullups_reps")
    private val DEFAULT_SQUATS_REPS_KEY = stringPreferencesKey("default_squats_reps")
    private val DEFAULT_RUNNING_DISTANCE_KEY = stringPreferencesKey("default_running_distance")
    private val DEFAULT_RUNNING_DURATION_KEY = stringPreferencesKey("default_running_duration")
    private val DEFAULT_BIKING_DISTANCE_KEY = stringPreferencesKey("default_biking_distance")
    private val DEFAULT_BIKING_DURATION_KEY = stringPreferencesKey("default_biking_duration")

    val theme: Flow<AppTheme> = context.dataStore.data
        .map { preferences ->
            try {
                val themeName = preferences[THEME_KEY] ?: AppTheme.Orange.name
                AppTheme.valueOf(themeName)
            } catch (e: Exception) {
                AppTheme.Orange
            }
        }

    // Default Values Flows
    val defaultPushupsReps: Flow<String> = context.dataStore.data.map { it[DEFAULT_PUSHUPS_REPS_KEY] ?: "20" }
    val defaultPullupsReps: Flow<String> = context.dataStore.data.map { it[DEFAULT_PULLUPS_REPS_KEY] ?: "5" }
    val defaultSquatsReps: Flow<String> = context.dataStore.data.map { it[DEFAULT_SQUATS_REPS_KEY] ?: "15" }
    
    val defaultRunningDistance: Flow<String> = context.dataStore.data.map { it[DEFAULT_RUNNING_DISTANCE_KEY] ?: "6.0" }
    val defaultRunningDuration: Flow<String> = context.dataStore.data.map { it[DEFAULT_RUNNING_DURATION_KEY] ?: "30" }
    
    val defaultBikingDistance: Flow<String> = context.dataStore.data.map { it[DEFAULT_BIKING_DISTANCE_KEY] ?: "22.0" }
    val defaultBikingDuration: Flow<String> = context.dataStore.data.map { it[DEFAULT_BIKING_DURATION_KEY] ?: "80" }

    suspend fun saveTheme(theme: AppTheme) {
        context.dataStore.edit { preferences ->
            preferences[THEME_KEY] = theme.name
        }
    }
    
    suspend fun saveDefaultStrength(type: String, reps: String) {
        context.dataStore.edit { preferences ->
            when(type.lowercase()) {
                "pushups" -> preferences[DEFAULT_PUSHUPS_REPS_KEY] = reps
                "pullups" -> preferences[DEFAULT_PULLUPS_REPS_KEY] = reps
                "squats" -> preferences[DEFAULT_SQUATS_REPS_KEY] = reps
            }
        }
    }
    
    suspend fun saveDefaultCardio(type: String, distance: String, duration: String) {
        context.dataStore.edit { preferences ->
             when(type.lowercase()) {
                "running" -> {
                    preferences[DEFAULT_RUNNING_DISTANCE_KEY] = distance
                    preferences[DEFAULT_RUNNING_DURATION_KEY] = duration
                }
                "biking" -> {
                    preferences[DEFAULT_BIKING_DISTANCE_KEY] = distance
                    preferences[DEFAULT_BIKING_DURATION_KEY] = duration
                }
            }
        }
    }
}
