package com.example.fittrack

import java.util.Calendar

object Stats {

    fun dayStart(millis: Long): Long = Calendar.getInstance().apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
    }.timeInMillis

    fun todayStart(): Long = dayStart(System.currentTimeMillis())

    /** Consecutive days with at least one workout, counting back from today (or yesterday). */
    fun currentStreak(workouts: List<Workout>): Int {
        if (workouts.isEmpty()) return 0
        val days = workouts.map { dayStart(it.dateMillis) }.toHashSet()
        val oneDay = 24L * 60 * 60 * 1000
        var cursor = todayStart()
        if (cursor !in days) {
            cursor -= oneDay
            if (cursor !in days) return 0
        }
        var streak = 0
        while (cursor in days) {
            streak++
            cursor -= oneDay
        }
        return streak
    }

    /** Total minutes in the rolling last 7 days (including today). */
    fun last7DaysMinutes(workouts: List<Workout>): Int {
        val from = todayStart() - 6L * 24 * 60 * 60 * 1000
        return workouts.filter { it.dateMillis >= from }.sumOf { it.durationMin }
    }

    fun longestWorkoutMin(workouts: List<Workout>): Int =
        workouts.maxOfOrNull { it.durationMin } ?: 0

    /** Highest calorie total achieved in a single day. */
    fun bestDayCalories(workouts: List<Workout>): Int =
        workouts.groupBy { dayStart(it.dateMillis) }
            .values.maxOfOrNull { day -> day.sumOf { it.calories } } ?: 0
}
