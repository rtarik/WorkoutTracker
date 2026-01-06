package io.github.workouttracker.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId

object DateUtils {
    fun getStartOfDay(date: LocalDate = LocalDate.now()): Long {
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    fun getEndOfDay(date: LocalDate = LocalDate.now()): Long {
        return date.atTime(LocalTime.MAX).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    
    fun getStartOfWeek(date: LocalDate = LocalDate.now()): Long {
        // Simple start of week (Monday)
        val dayOfWeek = date.dayOfWeek.value
        return date.minusDays(dayOfWeek - 1L).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
