package com.example.workouttracker

import com.example.workouttracker.data.ScheduledWorkout
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.data.appendWorkout
import com.example.workouttracker.data.findPlan
import com.example.workouttracker.data.startOfWeek
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class WorkoutCalendarTest {
    @Test
    fun weekStartsOnMondayAcrossTheYearBoundary() {
        val monday = LocalDate.of(2025, 12, 29)
        assertEquals(monday, monday.startOfWeek())
        assertEquals(monday, LocalDate.of(2026, 1, 4).startOfWeek())
        assertEquals(LocalDate.of(2026, 1, 5), LocalDate.of(2026, 1, 5).startOfWeek())
    }

    @Test
    fun scheduledWorkoutsResolveTheCurrentColorOfTheirPlan() {
        val plan = WorkoutDay(1L, "Strength", colorKey = "sun")
        val otherPlan = WorkoutDay(2L, "Cardio", colorKey = "mint")
        val schedule = mutableListOf<ScheduledWorkout>()
        val date = LocalDate.of(2026, 12, 25)
        schedule.appendWorkout(date, plan)
        schedule.appendWorkout(date.plusDays(1), plan)
        schedule.appendWorkout(date, otherPlan)

        val plans = listOf(plan, otherPlan)
        assertEquals(listOf("sun", "sun", "mint"), schedule.map { it.findPlan(plans)?.colorKey })
        val updatedPlans = listOf(plan.copy(colorKey = "dustyRed"), otherPlan)
        assertEquals(listOf("dustyRed", "dustyRed", "mint"), schedule.map { it.findPlan(updatedPlans)?.colorKey })
    }

    @Test
    fun assignmentsForTheSameWeekdayKeepSeparateDatesAndCompletion() {
        val plan = WorkoutDay(1L, "Strength")
        val monday = LocalDate.of(2025, 12, 29)
        val schedule = mutableListOf<ScheduledWorkout>()

        schedule.appendWorkout(monday, plan)
        schedule[0] = schedule[0].copy(isCompleted = true)
        schedule.appendWorkout(monday.plusWeeks(1), plan)
        schedule.appendWorkout(monday, plan)

        assertEquals(listOf(monday, monday.plusWeeks(1), monday), schedule.map { it.date })
        assertEquals(listOf(0, 0, 1), schedule.map { it.order })
        assertEquals(3, schedule.map { it.id }.toSet().size)
        assertEquals(listOf(true, false, false), schedule.map { it.isCompleted })
    }
}
