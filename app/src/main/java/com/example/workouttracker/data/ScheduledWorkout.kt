package com.example.workouttracker.data

data class ScheduledWorkout(
    val id: Long,
    val dayIndex: Int,
    val planName: String,
    val order: Int,
    val planId: Long? = null
)

fun ScheduledWorkout.findPlan(plans: List<WorkoutDay>): WorkoutDay? =
    plans.firstOrNull { plan -> if (planId == null) plan.name == planName else plan.id == planId }

fun MutableList<ScheduledWorkout>.appendWorkout(dayIndex: Int, plan: WorkoutDay) {
    val nextOrder = (filter { it.dayIndex == dayIndex }.maxOfOrNull { it.order } ?: -1) + 1
    add(
        ScheduledWorkout(
            id = (maxOfOrNull { it.id } ?: 0L) + 1,
            dayIndex = dayIndex,
            planName = plan.name,
            order = nextOrder,
            planId = plan.id
        )
    )
}
