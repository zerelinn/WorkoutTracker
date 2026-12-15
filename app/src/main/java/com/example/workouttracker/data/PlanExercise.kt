package com.example.workouttracker.data

data class SetData(
    val load: String = "",
    val reps: String = "",
    val rir: String = ""
)

data class PlanExercise(
    val id: Long,
    val equipmentType: String,
    val exerciseName: String,
    val category: String,
    val setCount: Int,
    val setData: List<SetData>,
    val notes: String = ""
)
