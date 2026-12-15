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
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.ui.screens.ExerciseManagerScreen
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
            Exercise("DB", "Lateral Raise", "Omuz"),
            Exercise("BB", "Incline Bench Press", "Göğüs"),
            Exercise("ZB", "Chin Up", "Sırt"),
            Exercise("Machine", "Cable Crunches", "Karın")
        )
    }
    val workoutDays = remember {
        mutableStateListOf(
            WorkoutDay(1, "Gün 1", "Göğüs • Sırt • Kol"),
            WorkoutDay(2, "Gün 2", "Göğüs • Sırt • Karın"),
            WorkoutDay(3, "Gün 3", "Omuz • Sırt • Kol")
        )
    }
    val scheduledWorkouts = remember { mutableStateListOf<ScheduledWorkout>() }
    val planExercises = remember { mutableStateMapOf<Long, MutableList<PlanExercise>>() }
    val selectedPlan = workoutDays.firstOrNull { it.id == selectedPlanId }
    val title = when (screen) {
        "admin" -> "Egzersiz Yönetimi"
        "dayManager" -> "Antrenman Günlerini Düzenle"
        "detail" -> selectedPlan?.name ?: "Antrenman"
        else -> "Antrenman Günlerim"
    }

    Scaffold { innerPadding ->
        when (screen) {
            "home" -> HomeScreen(
                onOpenFoodTracker = { screen = "food" },
                onOpenActivity = { screen = "activity" },
                onOpenExercise = { screen = "admin" },
                onOpenCalendar = { screen = "days" },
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
            "admin" -> ExerciseManagerScreen(exercises, { screen = "home" }, Modifier.padding(innerPadding))
            "dayManager" -> WorkoutDayManagerScreen(
                days = workoutDays,
                onBack = { screen = "home" },
                modifier = Modifier.padding(innerPadding)
            )
            "detail" -> WorkoutDetailScreen(
                planName = selectedPlan?.name ?: "Antrenman",
                planExercises = selectedPlanId?.let { id ->
                    planExercises.getOrPut(id) { mutableStateListOf() }
                } ?: mutableListOf(),
                exerciseLibrary = exercises,
                onBack = { screen = "days" },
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
                    selectedPlanId = workoutDays.firstOrNull { it.name == workout.planName }?.id
                    screen = "detail"
                },
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}
