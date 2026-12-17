package com.example.workouttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.PlanExercise
import com.example.workouttracker.data.ScheduledWorkout
import com.example.workouttracker.data.findPlan
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.ui.screens.ExerciseManagerScreen
import com.example.workouttracker.ui.screens.ExerciseHubScreen
import com.example.workouttracker.ui.screens.ActiveWorkoutScreen
import com.example.workouttracker.ui.screens.FoodTrackerScreen
import com.example.workouttracker.ui.screens.HealthDashboardScreen
import com.example.workouttracker.ui.screens.HealthMetricDetailScreen
import com.example.workouttracker.ui.screens.HomeScreen
import com.example.workouttracker.ui.screens.WorkoutDayManagerScreen
import com.example.workouttracker.ui.screens.WorkoutDetailScreen
import com.example.workouttracker.ui.screens.WeekScheduleScreen
import com.example.workouttracker.ui.theme.WorkoutTrackerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WorkoutTrackerTheme { WorkoutApp() } }
    }
}

@Composable
fun WorkoutApp() {
    var screen by rememberSaveable { mutableStateOf("home") }
    var selectedPlanId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedHealthMetric by rememberSaveable { mutableStateOf("") }
    val exercises = remember {
        mutableStateListOf(
            Exercise("DB", "Lateral Raise", "Shoulders"),
            Exercise("BB", "Incline Bench Press", "Chest"),
            Exercise("ZB", "Chin Up", "Back"),
            Exercise("Machine", "Cable Crunches", "Abs")
        )
    }
    val workoutDays = remember {
        mutableStateListOf(
            WorkoutDay(1, "Day 1"),
            WorkoutDay(2, "Day 2"),
            WorkoutDay(3, "Day 3")
        )
    }
    val scheduledWorkouts = remember { mutableStateListOf<ScheduledWorkout>() }
    val planExercises = remember { mutableStateMapOf<Long, MutableList<PlanExercise>>() }
    val activeWorkoutExercises = remember { mutableStateListOf<PlanExercise>() }
    val selectedPlan = workoutDays.firstOrNull { it.id == selectedPlanId }
    val title = when (screen) {
        "admin" -> "Exercise Management"
        "dayManager" -> "Manage Workout Days"
        "detail" -> selectedPlan?.name ?: "Workout"
        else -> "My Workout Days"
    }

    Scaffold { innerPadding ->
        when (screen) {
            "home" -> HomeScreen(
                onOpenProfile = { screen = "profile" },
                onOpenFoodTracker = { screen = "food" },
                onOpenActivity = { screen = "activity" },
                onOpenExercise = { screen = "exercise" },
                onOpenCalendar = { screen = "days" },
                onOpenArchive = { screen = "archive" },
                modifier = Modifier.padding(innerPadding)
            )
            "activity" -> HealthDashboardScreen(
                onBack = { screen = "home" },
                onOpenMetric = { metric ->
                    selectedHealthMetric = metric
                    screen = "healthDetail"
                },
                modifier = Modifier.padding(innerPadding)
            )
            "healthDetail" -> HealthMetricDetailScreen(
                metricTitle = selectedHealthMetric,
                onBack = { screen = "activity" },
                modifier = Modifier.padding(innerPadding)
            )
            "food" -> FoodTrackerScreen(
                onBack = { screen = "home" },
                modifier = Modifier.padding(innerPadding)
            )
            "profile" -> FoodTrackerScreen(
                title = "PROFILE_",
                subtitle = "PROFILE MANAGEMENT",
                message = "Profile customization will be available here.",
                onBack = { screen = "home" },
                modifier = Modifier.padding(innerPadding)
            )
            "archive" -> FoodTrackerScreen(
                title = "ARCHIVE_",
                subtitle = "WORKOUT HISTORY",
                message = "Your completed workout history will be available here.",
                onBack = { screen = "home" },
                modifier = Modifier.padding(innerPadding)
            )
            "exercise" -> ExerciseHubScreen(
                plans = workoutDays,
                exercises = exercises,
                planExercises = planExercises,
                scheduledWorkouts = scheduledWorkouts,
                onBack = { screen = "home" },
                onOpenPlanManager = { screen = "dayManager" },
                onOpenExerciseManager = { screen = "admin" },
                onPlanClick = { plan ->
                    selectedPlanId = plan.id
                    screen = "detail"
                },
                onPlanColorChange = { plan, colorKey ->
                    val index = workoutDays.indexOfFirst { it.id == plan.id }
                    if (index != -1) workoutDays[index] = plan.copy(colorKey = colorKey)
                },
                modifier = Modifier.padding(innerPadding)
            )
            "admin" -> ExerciseManagerScreen(exercises, { screen = "exercise" }, Modifier.padding(innerPadding))
            "dayManager" -> WorkoutDayManagerScreen(
                days = workoutDays,
                onBack = { screen = "exercise" },
                modifier = Modifier.padding(innerPadding)
            )
            "detail" -> WorkoutDetailScreen(
                planName = selectedPlan?.name ?: "Workout",
                planExercises = selectedPlanId?.let { id ->
                    planExercises.getOrPut(id) { mutableStateListOf() }
                } ?: mutableListOf(),
                exerciseLibrary = exercises,
                onStartWorkout = {
                    val sourceExercises = selectedPlanId?.let { planExercises[it] }.orEmpty()
                    activeWorkoutExercises.clear()
                    activeWorkoutExercises.addAll(
                        sourceExercises.map { exercise ->
                            exercise.copy(setData = exercise.setData.map { set -> set.copy() })
                        }
                    )
                    screen = "workout"
                },
                onBack = { screen = "exercise" },
                modifier = Modifier.padding(innerPadding)
            )
            "workout" -> ActiveWorkoutScreen(
                planName = selectedPlan?.name ?: "Workout",
                exercises = activeWorkoutExercises,
                onFinish = {
                    activeWorkoutExercises.clear()
                    screen = "exercise"
                },
                onCancel = {
                    activeWorkoutExercises.clear()
                    screen = "detail"
                },
                modifier = Modifier.padding(innerPadding)
            )
            else -> WeekScheduleScreen(
                plans = workoutDays,
                scheduledWorkouts = scheduledWorkouts,
                onOpenPlanManager = { screen = "dayManager" },
                onOpenExerciseManager = { screen = "admin" },
                onOpenFoodTracker = { screen = "food" },
                onOpenActivity = { screen = "activity" },
                onOpenProfile = { },
                onOpenArchive = { },
                onBack = { screen = "home" },
                onWorkoutClick = { workout ->
                    selectedPlanId = workout.findPlan(workoutDays)?.id
                    screen = "detail"
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
