package io.github.workouttracker.di

import android.content.Context
import androidx.room.Room
import io.github.workouttracker.data.local.AppDatabase
import io.github.workouttracker.data.repository.UserPreferencesRepository
import io.github.workouttracker.data.repository.WorkoutRepository

class AppContainer(private val context: Context) {
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "workout_tracker_db"
        )
        // .fallbackToDestructiveMigration() // Useful for dev, but careful in prod
        .build()
    }

    val workoutRepository: WorkoutRepository by lazy {
        WorkoutRepository(database.workoutDao(), database.goalDao())
    }

    val userPreferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(context)
    }
}
