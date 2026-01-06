package io.github.workouttracker.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkoutDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkout(workout: WorkoutEntity)

    @Delete
    suspend fun deleteWorkout(workout: WorkoutEntity)

    // Get all workouts ordered by date (newest first)
    @Query("SELECT * FROM workouts ORDER BY timestamp DESC")
    fun getAllWorkouts(): Flow<List<WorkoutEntity>>

    // Get workouts for a specific date range (e.g., today)
    @Query("SELECT * FROM workouts WHERE timestamp BETWEEN :startTime AND :endTime ORDER BY timestamp DESC")
    fun getWorkoutsBetween(startTime: Long, endTime: Long): Flow<List<WorkoutEntity>>

    // Get total reps for a specific workout type in a time range
    @Query("SELECT SUM(reps) FROM workouts WHERE type = :type AND timestamp BETWEEN :startTime AND :endTime")
    fun getTotalReps(type: WorkoutType, startTime: Long, endTime: Long): Flow<Int?>

    // Get total distance for a specific workout type in a time range
    @Query("SELECT SUM(distanceKm) FROM workouts WHERE type = :type AND timestamp BETWEEN :startTime AND :endTime")
    fun getTotalDistance(type: WorkoutType, startTime: Long, endTime: Long): Flow<Double?>
    
    @Query("SELECT COUNT(*) FROM workouts WHERE type = :type AND timestamp BETWEEN :startTime AND :endTime")
    fun getSessionCount(type: WorkoutType, startTime: Long, endTime: Long): Flow<Int>
    
    @Query("DELETE FROM workouts")
    suspend fun deleteAllWorkouts()
}
