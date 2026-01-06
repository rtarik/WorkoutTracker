package io.github.workouttracker.ui.screens.goals

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import io.github.workouttracker.MyWorkoutApp
import io.github.workouttracker.data.local.GoalEntity
import io.github.workouttracker.data.local.WorkoutEntity
import io.github.workouttracker.data.local.WorkoutType
import io.github.workouttracker.data.repository.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GoalWithProgress(
    val goal: GoalEntity,
    val currentAmount: Double,
    val progressPercent: Float,
    val isCompleted: Boolean,
    val streak: Int
)

data class HistoryStatus(
    val date: java.time.LocalDate,
    val isMet: Boolean,
    val value: Double,
    val target: Double
)

class GoalsViewModel(
    private val repository: WorkoutRepository
) : ViewModel() {

    // Instead of raw goals, we expose goals with progress
    val goalsWithProgress: StateFlow<List<GoalWithProgress>> = combine(
        repository.getAllGoals(),
        repository.getAllWorkouts()
    ) { goals, workouts ->
        goals.map { goal ->
            val startTime = getStartTimeForFrequency(goal.frequency)
            val relevantWorkouts = workouts.filter { 
                it.type == goal.type && it.timestamp >= startTime
            }
            
            val currentAmount = if (goal.targetReps > 0) {
                relevantWorkouts.sumOf { it.reps }.toDouble()
            } else {
                relevantWorkouts.sumOf { it.distanceKm }
            }
            
            val targetAmount = if (goal.targetReps > 0) goal.targetReps.toDouble() else goal.targetDistanceKm
            
            val progressPercent = if (targetAmount > 0) {
                (currentAmount / targetAmount).toFloat().coerceIn(0f, 1f)
            } else 0f
            
            val streak = calculateStreak(goal, workouts)
            
            GoalWithProgress(
                goal = goal,
                currentAmount = currentAmount,
                progressPercent = progressPercent,
                isCompleted = currentAmount >= targetAmount,
                streak = streak
            )
        }.sortedWith(
            compareBy<GoalWithProgress> { 
                // fixed order: Pushups, Pullups, Squats, Running, Biking
                when(it.goal.type) {
                    WorkoutType.PUSHUPS -> 0
                    WorkoutType.PULLUPS -> 1
                    WorkoutType.SQUATS -> 2
                    WorkoutType.RUNNING -> 3
                    WorkoutType.BIKING -> 4
                }
            }.thenBy { 
                // daily then weekly then monthly
                when(it.goal.frequency.uppercase()) {
                    "DAILY" -> 0
                    "WEEKLY" -> 1
                    "MONTHLY" -> 2
                    else -> 3
                }
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // History Logic
    suspend fun getGoalHistory(goal: GoalEntity): List<HistoryStatus> {
        val workouts = repository.getAllWorkouts().first() // Use current snapshot
        val typeWorkouts = workouts.filter { it.type == goal.type }
        val zone = java.time.ZoneId.systemDefault()
        
        val history = mutableListOf<HistoryStatus>()
        val today = java.time.LocalDate.now()
        val startOfYear = today.with(java.time.temporal.TemporalAdjusters.firstDayOfYear())
        
        // Determine range based on frequency
        // Daily: Days from Jan 1st to Today
        // Weekly: Weeks from Jan 1st to Today
        // Monthly: Months from Jan 1st to Today
        
        val count = when(goal.frequency.uppercase()) {
            "WEEKLY" -> java.time.temporal.ChronoUnit.WEEKS.between(startOfYear, today) + 1
            "MONTHLY" -> java.time.temporal.ChronoUnit.MONTHS.between(startOfYear, today) + 1
            else -> java.time.temporal.ChronoUnit.DAYS.between(startOfYear, today) + 1
        }
        
        // Iterate BACKWARDS from today until we hit start of year (roughly)
        var currentDate = today
        
        repeat(count.toInt()) {
             val (start, end) = getPeriodRange(currentDate, goal.frequency)
             val startEpoch = start.atStartOfDay(zone).toInstant().toEpochMilli()
             val endEpoch = end.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
             
             val periodWorkouts = typeWorkouts.filter { it.timestamp in startEpoch until endEpoch }
             val total = if (goal.targetReps > 0) periodWorkouts.sumOf { it.reps }.toDouble() else periodWorkouts.sumOf { it.distanceKm }
             val target = if (goal.targetReps > 0) goal.targetReps.toDouble() else goal.targetDistanceKm
             
             history.add(HistoryStatus(
                 date = start, // Use start date as identifier
                 isMet = total >= target,
                 value = total,
                 target = target
             ))
             
             currentDate = getPreviousPeriodDate(currentDate, goal.frequency)
        }
        
        // Reverse so it's chronological: Jan 1st -> Today
        return history.reversed()
    }

    private fun calculateStreak(goal: GoalEntity, workouts: List<WorkoutEntity>): Int {
        val zone = java.time.ZoneId.systemDefault()
        val today = java.time.LocalDate.now()
        val typeWorkouts = workouts.filter { it.type == goal.type }
        
        var streak = 0
        var currentCheckDate = today
        
        fun isPeriodCompleted(date: java.time.LocalDate, frequency: String): Boolean {
             val (start, end) = getPeriodRange(date, frequency)
             val startEpoch = start.atStartOfDay(zone).toInstant().toEpochMilli()
             val endEpoch = end.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli()
             
             val periodWorkouts = typeWorkouts.filter { it.timestamp in startEpoch until endEpoch }
             val total = if (goal.targetReps > 0) periodWorkouts.sumOf { it.reps }.toDouble() else periodWorkouts.sumOf { it.distanceKm }
             val target = if (goal.targetReps > 0) goal.targetReps.toDouble() else goal.targetDistanceKm
             
             return total >= target
        }
        
        if (isPeriodCompleted(currentCheckDate, goal.frequency)) {
            streak++
        }
        
        while (true) {
            val previousDate = getPreviousPeriodDate(currentCheckDate, goal.frequency)
            if (isPeriodCompleted(previousDate, goal.frequency)) {
                streak++
                currentCheckDate = previousDate
            } else {
                break
            }
        }
        
        return streak
    }
    
    private fun getPeriodRange(date: java.time.LocalDate, frequency: String): Pair<java.time.LocalDate, java.time.LocalDate> {
         return when(frequency.uppercase()) {
            "WEEKLY" -> {
                val start = date.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
                val end = date.with(java.time.temporal.TemporalAdjusters.nextOrSame(java.time.DayOfWeek.SUNDAY))
                start to end
            }
            "MONTHLY" -> {
                val start = date.withDayOfMonth(1)
                val end = date.withDayOfMonth(date.lengthOfMonth())
                start to end
            }
            else -> date to date
        }
    }
    
    private fun getPreviousPeriodDate(date: java.time.LocalDate, frequency: String): java.time.LocalDate {
         return when(frequency.uppercase()) {
            "WEEKLY" -> date.minusWeeks(1)
            "MONTHLY" -> date.minusMonths(1)
            else -> date.minusDays(1)
        }
    }

    private fun getStartTimeForFrequency(frequency: String): Long {
        val now = java.time.LocalDate.now()
        val zone = java.time.ZoneId.systemDefault()
        
        val startDate = when(frequency.uppercase()) {
            "WEEKLY" -> now.with(java.time.temporal.TemporalAdjusters.previousOrSame(java.time.DayOfWeek.MONDAY))
            "MONTHLY" -> now.withDayOfMonth(1)
            else -> now // DAILY
        }
        
        return startDate.atStartOfDay(zone).toInstant().toEpochMilli()
    }

    // Form State
    var selectedType by mutableStateOf(WorkoutType.PUSHUPS)
    var targetReps by mutableStateOf("")
    var targetDistance by mutableStateOf("")
    var frequency by mutableStateOf("DAILY") // DAILY, WEEKLY, MONTHLY

    fun addGoal(onComplete: () -> Unit) {
        viewModelScope.launch {
            val reps = targetReps.toIntOrNull() ?: 0
            val dist = targetDistance.toDoubleOrNull() ?: 0.0
            
            if (reps > 0 || dist > 0.0) {
                val goal = GoalEntity(
                    type = selectedType,
                    targetReps = reps,
                    targetDistanceKm = dist,
                    frequency = frequency
                )
                repository.insertGoal(goal)
                resetForm()
                onComplete()
            }
        }
    }

    fun deleteGoal(goal: GoalEntity) {
        viewModelScope.launch {
            repository.deleteGoal(goal)
        }
    }

    private fun resetForm() {
        targetReps = ""
        targetDistance = ""
        frequency = "DAILY"
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as MyWorkoutApp)
                GoalsViewModel(application.container.workoutRepository)
            }
        }
    }
}
