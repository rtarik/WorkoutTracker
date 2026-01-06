package io.github.workouttracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "goals")
data class GoalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val type: WorkoutType,
    
    // Goal targets
    val targetReps: Int = 0,
    val targetDistanceKm: Double = 0.0,
    val targetSessions: Int = 0,
    
    // Frequency: "DAILY", "WEEKLY", "MONTHLY"
    val frequency: String,
    
    val variation: String? = null // Optional specific variation
)
