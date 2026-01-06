package io.github.workouttracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workouts")
data class WorkoutEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: WorkoutType,
    val timestamp: Long, // Epoch millis
    
    // For Strength (Pushups, Pullups, Squats)
    val reps: Int = 0,
    val variation: String? = null, // e.g., "Diamond", "Overhand"
    
    // For Cardio (Running, Biking)
    val distanceKm: Double = 0.0,
    val durationMillis: Long = 0L,
    
    val notes: String? = null
)
