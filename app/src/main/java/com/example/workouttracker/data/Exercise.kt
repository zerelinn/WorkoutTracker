package com.example.workouttracker.data

data class Exercise(
    val equipmentType: String,
    val name: String,
    val category: String,
    val targetMuscleIds: List<String> = emptyList()
)
