package com.example.workouttracker.data

import java.time.LocalDate

data class ScheduledWorkout(
    val id: Long,
    val date: LocalDate,
    val planName: String,
    val order: Int,
    val planId: Long? = null,
    val isCompleted: Boolean = false
)

fun ScheduledWorkout.findPlan(plans: List<WorkoutDay>): WorkoutDay? =
    plans.firstOrNull { plan -> if (planId == null) plan.name == planName else plan.id == planId }

fun LocalDate.startOfWeek(): LocalDate = minusDays(dayOfWeek.value - 1L)

fun MutableList<ScheduledWorkout>.appendWorkout(date: LocalDate, plan: WorkoutDay) {
    val nextOrder = (filter { it.date == date }.maxOfOrNull { it.order } ?: -1) + 1
    add(
        ScheduledWorkout(
            id = (maxOfOrNull { it.id } ?: 0L) + 1,
            date = date,
            planName = plan.name,
            order = nextOrder,
            planId = plan.id
        )
    )
}
