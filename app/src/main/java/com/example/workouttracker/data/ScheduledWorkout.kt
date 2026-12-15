package com.example.workouttracker.data

data class ScheduledWorkout(
    val id: Long,
    val dayIndex: Int,
    val planName: String,
    val order: Int
)
