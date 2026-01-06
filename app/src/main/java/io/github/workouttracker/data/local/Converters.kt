package io.github.workouttracker.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromWorkoutType(value: WorkoutType): String {
        return value.name
    }

    @TypeConverter
    fun toWorkoutType(value: String): WorkoutType {
        return try {
            WorkoutType.valueOf(value)
        } catch (e: IllegalArgumentException) {
            WorkoutType.PUSHUPS // Fallback
        }
    }
}
