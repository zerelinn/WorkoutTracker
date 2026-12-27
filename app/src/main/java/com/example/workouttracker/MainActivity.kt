package com.example.workouttracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.example.workouttracker.data.defaultExercises
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.StoredWorkoutData
import com.example.workouttracker.data.WorkoutStorage
import com.example.workouttracker.data.PlanExercise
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
import kotlinx.coroutines.flow.collect

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { WorkoutTrackerTheme { WorkoutApp() } }
    }
}

@Composable
fun WorkoutApp() {
    val appContext = LocalContext.current.applicationContext
    var screen by rememberSaveable { mutableStateOf("home") }
    var selectedPlanId by rememberSaveable { mutableStateOf<Long?>(null) }
    var selectedHealthMetric by rememberSaveable { mutableStateOf("") }
    var exerciseToEdit by remember { mutableStateOf<Exercise?>(null) }
    val initialData = remember { WorkoutStorage.load(appContext, defaultExercises) }
    val exercises = remember { initialData.exercises.toMutableStateList() }
    val workoutDays = remember { initialData.plans.toMutableStateList() }
    val scheduledWorkouts = remember { initialData.scheduledWorkouts.toMutableStateList() }
    val planExercises = remember {
        mutableStateMapOf<Long, MutableList<PlanExercise>>().apply {
            initialData.planExercises.forEach { (planId, items) -> put(planId, items.toMutableStateList()) }
        }
    }
    val activeWorkoutExercises = remember { mutableStateListOf<PlanExercise>() }
    LaunchedEffect(appContext) {
        snapshotFlow {
            StoredWorkoutData(
                exercises = exercises.toList(),
                plans = workoutDays.toList(),
                planExercises = planExercises.mapValues { (_, items) -> items.toList() },
                scheduledWorkouts = scheduledWorkouts.toList()
            )
        }.collect { data -> WorkoutStorage.save(appContext, data) }
    }
    val selectedPlan = workoutDays.firstOrNull { it.id == selectedPlanId }
    fun changePlanColor(plan: WorkoutDay, colorKey: String) {
        val index = workoutDays.indexOfFirst { it.id == plan.id }
        if (index >= 0) workoutDays[index] = workoutDays[index].copy(colorKey = colorKey)
    }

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
                onOpenSettings = { screen = "settings" },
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
            "settings" -> FoodTrackerScreen(
                title = "SETTINGS_",
                subtitle = "APP PREFERENCES",
                message = "Settings will be available here.",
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
                onOpenExerciseManager = {
                    exerciseToEdit = null
                    screen = "admin"
                },
                onExerciseClick = { exercise ->
                    exerciseToEdit = exercise
                    screen = "admin"
                },
                onPlanClick = { plan ->
                    selectedPlanId = plan.id
                    screen = "detail"
                },
                onPlanColorChange = ::changePlanColor,
                modifier = Modifier.padding(innerPadding)
            )
            "admin" -> ExerciseManagerScreen(
                exercises = exercises,
                onBack = { screen = "exercise" },
                modifier = Modifier.padding(innerPadding),
                exerciseToEdit = exerciseToEdit
            )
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
                onPlanColorChange = ::changePlanColor,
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
