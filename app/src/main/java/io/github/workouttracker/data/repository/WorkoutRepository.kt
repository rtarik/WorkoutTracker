package io.github.workouttracker.data.repository

import io.github.workouttracker.data.local.GoalDao
import io.github.workouttracker.data.local.GoalEntity
import io.github.workouttracker.data.local.WorkoutDao
import io.github.workouttracker.data.local.WorkoutEntity
import io.github.workouttracker.data.local.WorkoutType
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
    private val workoutDao: WorkoutDao,
    private val goalDao: GoalDao
) {
    // Workouts
    suspend fun insertWorkout(workout: WorkoutEntity) = workoutDao.insertWorkout(workout)
    
    suspend fun deleteWorkout(workout: WorkoutEntity) = workoutDao.deleteWorkout(workout)

    fun getAllWorkouts(): Flow<List<WorkoutEntity>> = workoutDao.getAllWorkouts()

    fun getWorkoutsBetween(startTime: Long, endTime: Long): Flow<List<WorkoutEntity>> = 
        workoutDao.getWorkoutsBetween(startTime, endTime)
        
    fun getTotalReps(type: WorkoutType, startTime: Long, endTime: Long): Flow<Int?> =
        workoutDao.getTotalReps(type, startTime, endTime)

    fun getTotalDistance(type: WorkoutType, startTime: Long, endTime: Long): Flow<Double?> =
        workoutDao.getTotalDistance(type, startTime, endTime)

    fun getSessionCount(type: WorkoutType, startTime: Long, endTime: Long): Flow<Int> =
        workoutDao.getSessionCount(type, startTime, endTime)

    // Goals
    suspend fun insertGoal(goal: GoalEntity) = goalDao.insertGoal(goal)

    suspend fun deleteGoal(goal: GoalEntity) = goalDao.deleteGoal(goal)
    
    fun getAllGoals(): Flow<List<GoalEntity>> = goalDao.getAllGoals()
    
    fun getGoalsForType(type: WorkoutType): Flow<List<GoalEntity>> = goalDao.getGoalsForType(type)
    
    suspend fun clearAllData() {
        workoutDao.deleteAllWorkouts()
        goalDao.deleteAllGoals()
    }
}
