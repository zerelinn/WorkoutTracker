package com.example.workouttracker.data

data class WorkoutDay(
    val id: Long,
    val name: String,
    val description: String = "",
    val region: String = "",
    val colorKey: String = "sun"
)
