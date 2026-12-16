package com.example.workouttracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.workouttracker.R
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.PlanExercise
import com.example.workouttracker.data.ScheduledWorkout
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.Lilac
import com.example.workouttracker.ui.theme.Mint
import com.example.workouttracker.ui.theme.MistBlue
import com.example.workouttracker.ui.theme.AquaMint
import com.example.workouttracker.ui.theme.Coral
import com.example.workouttracker.ui.theme.Lavender
import com.example.workouttracker.ui.theme.PaperLight
import com.example.workouttracker.ui.theme.Paper
import com.example.workouttracker.ui.theme.Peach
import com.example.workouttracker.ui.theme.Pink
import com.example.workouttracker.ui.theme.Pistachio
import com.example.workouttracker.ui.theme.Salmon
import com.example.workouttracker.ui.theme.Sky
import com.example.workouttracker.ui.theme.Sun

private enum class ExerciseSection { Plans, Library }

private val weekDayLabels = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
private val planColorKeys = listOf(
    "paper", "paperLight", "sun", "mint", "sky", "pink", "peach",
    "lilac", "aquaMint", "salmon", "lavender", "coral", "mistBlue", "pistachio"
)

private fun colorForPlan(key: String): Color = when (key) {
    "paper" -> Paper
    "paperLight" -> PaperLight
    "mint" -> Mint
    "sky" -> Sky
    "pink" -> Pink
    "peach" -> Peach
    "lilac" -> Lilac
    "aquaMint" -> AquaMint
    "salmon" -> Salmon
    "lavender" -> Lavender
    "coral" -> Coral
    "mistBlue" -> MistBlue
    "pistachio" -> Pistachio
    else -> Sun
}

@Composable
fun ExerciseHubScreen(
    plans: List<WorkoutDay>,
    exercises: List<Exercise>,
    planExercises: Map<Long, List<PlanExercise>>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    onBack: () -> Unit,
    onOpenPlanManager: () -> Unit,
    onOpenExerciseManager: () -> Unit,
    onPlanClick: (WorkoutDay) -> Unit,
    onPlanColorChange: (WorkoutDay, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var sectionName by rememberSaveable { mutableStateOf(ExerciseSection.Plans.name) }
    val section = ExerciseSection.valueOf(sectionName)

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "Back",
                tint = Color.Unspecified,
                modifier = Modifier.size(30.dp).clickable(onClick = onBack)
            )
            Text(
                "EXERCISE_",
                style = MaterialTheme.typography.headlineLarge,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
        Text("EXERCISE & PLAN TRACKING", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExerciseSectionButton("PLANS", MistBlue, section == ExerciseSection.Plans, { sectionName = ExerciseSection.Plans.name }, Modifier.weight(1f))
            ExerciseSectionButton("LIBRARY", Pink, section == ExerciseSection.Library, { sectionName = ExerciseSection.Library.name }, Modifier.weight(1f))
        }
        when (section) {
            ExerciseSection.Plans -> PlanList(
                plans = plans,
                planExercises = planExercises,
                scheduledWorkouts = scheduledWorkouts,
                onPlanClick = onPlanClick,
                onPlanColorChange = onPlanColorChange,
                modifier = Modifier.weight(1f)
            )
            ExerciseSection.Library -> ExerciseList(exercises, Modifier.weight(1f))
        }
        BrutalAddButton(
            onClick = { if (section == ExerciseSection.Plans) onOpenPlanManager() else onOpenExerciseManager() },
            modifier = Modifier.align(Alignment.End)
        )
    }
}

@Composable
private fun ExerciseSectionButton(text: String, background: Color, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.height(50.dp).background(background)
            .border(if (selected) 4.dp else 3.dp, Ink).clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) { Text(text, fontWeight = FontWeight.Black) }
}

@Composable
private fun BrutalAddButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Box(modifier = modifier.size(62.dp).clickable(onClick = onClick)) {
        Box(Modifier.size(58.dp).align(Alignment.BottomEnd).background(Ink))
        Box(
            modifier = Modifier.size(58.dp).align(Alignment.TopStart).background(Mint).border(3.dp, Ink),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_plus),
                contentDescription = "Add",
                tint = Color.Unspecified,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

@Composable
private fun PlanList(
    plans: List<WorkoutDay>,
    planExercises: Map<Long, List<PlanExercise>>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    onPlanClick: (WorkoutDay) -> Unit,
    onPlanColorChange: (WorkoutDay, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val dayBounds = remember { mutableStateMapOf<Int, Rect>() }
    var draggedPlanId by remember { mutableStateOf<Long?>(null) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }
    var colorPickerPlan by remember { mutableStateOf<WorkoutDay?>(null) }

    fun finishPlanDrag() {
        val plan = plans.firstOrNull { it.id == draggedPlanId }
        val targetDay = dragPosition?.let { position -> dayBounds.entries.firstOrNull { it.value.contains(position) }?.key }
        if (plan != null && targetDay != null) {
            scheduledWorkouts.removeAll { it.dayIndex == targetDay }
            scheduledWorkouts.add(ScheduledWorkout(System.currentTimeMillis(), targetDay, plan.name, 0))
        }
        draggedPlanId = null
        dragPosition = null
    }

    LazyColumn(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            WeekOverview(
                plans = plans,
                scheduledWorkouts = scheduledWorkouts,
                isDropTarget = { dayIndex -> dragPosition?.let { dayBounds[dayIndex]?.contains(it) } == true },
                onDayBoundsChanged = { index, bounds -> dayBounds[index] = bounds }
            )
        }
        item { Text("WORKOUT PLANS", fontWeight = FontWeight.Black) }
        items(plans, key = { it.id }) { plan ->
            PlanPreviewCard(
                plan = plan,
                exercises = planExercises[plan.id].orEmpty(),
                onOpen = { onPlanClick(plan) },
                onChooseColor = { colorPickerPlan = plan },
                onDragStart = { planId, position -> draggedPlanId = planId; dragPosition = position },
                onDragMove = { dragPosition = it },
                onDragEnd = ::finishPlanDrag
            )
        }
    }

    colorPickerPlan?.let { plan ->
        AlertDialog(
            onDismissRequest = { colorPickerPlan = null },
            title = { Text("PLAN COLOR") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    planColorKeys.chunked(5).forEach { rowColors ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowColors.forEach { colorKey ->
                                Box(
                                    modifier = Modifier.size(36.dp).background(colorForPlan(colorKey))
                                        .border(if (plan.colorKey == colorKey) 4.dp else 2.dp, Ink)
                                        .clickable { onPlanColorChange(plan, colorKey); colorPickerPlan = null }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { colorPickerPlan = null }) { Text("CLOSE") } }
        )
    }
}

@Composable
private fun PlanPreviewCard(
    plan: WorkoutDay,
    exercises: List<PlanExercise>,
    onOpen: () -> Unit,
    onChooseColor: () -> Unit,
    onDragStart: (Long, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit
) {
    var cardBounds by remember(plan.id) { mutableStateOf<Rect?>(null) }
    val planRegions = exercises
        .flatMap { it.category.split("•").map(String::trim) }
        .filter { it.isNotBlank() && it != "Other" }
        .distinct()
    Box(
        modifier = Modifier.fillMaxWidth().onGloballyPositioned { cardBounds = it.boundsInRoot() }
            .clickable(onClick = onOpen)
            .pointerInput(plan.id) {
                detectDragGestures(
                    onDragStart = { position -> cardBounds?.let { bounds -> onDragStart(plan.id, Offset(bounds.left + position.x, bounds.top + position.y)) } },
                    onDrag = { change, _ ->
                        change.consume()
                        cardBounds?.let { bounds -> onDragMove(Offset(bounds.left + change.position.x, bounds.top + change.position.y)) }
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd
                )
            }
    ) {
        Box(Modifier.fillMaxSize().align(Alignment.BottomEnd).background(Ink))
        Column(
            modifier = Modifier.fillMaxWidth().padding(end = 4.dp, bottom = 4.dp)
                .background(colorForPlan(plan.colorKey)).border(3.dp, Ink).padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(plan.name, style = MaterialTheme.typography.headlineSmall)
                    if (planRegions.isNotEmpty()) {
                        Box(
                            modifier = Modifier.padding(top = 6.dp).background(PaperLight)
                                .border(2.dp, Ink).padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(planRegions.joinToString(" • "), style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    if (plan.description.isNotBlank()) {
                        Box(
                            modifier = Modifier.padding(top = 6.dp).background(PaperLight)
                                .border(2.dp, Ink).padding(horizontal = 7.dp, vertical = 4.dp)
                        ) {
                            Text(plan.description, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
                Icon(
                    painter = painterResource(R.drawable.ic_palette),
                    contentDescription = "Change plan color",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(28.dp).clickable(onClick = onChooseColor)
                )
            }
            if (exercises.isEmpty()) {
                Text("TAP THE CARD TO ADD EXERCISES", style = MaterialTheme.typography.bodySmall)
            } else {
                LazyColumn(modifier = Modifier.height(156.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(exercises, key = { it.id }) { exercise -> PlanExercisePreview(exercise) }
                }
            }
        }
    }
}

@Composable
private fun PlanExercisePreview(exercise: PlanExercise) {
    Row(
        modifier = Modifier.fillMaxWidth().background(PaperLight).border(2.dp, Ink).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(exercise.equipmentType, fontWeight = FontWeight.Black, modifier = Modifier.border(2.dp, Ink).padding(horizontal = 5.dp, vertical = 2.dp))
        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
            Text(exercise.exerciseName, fontWeight = FontWeight.Bold)
            Text(
                exercise.category,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 3.dp).border(1.dp, Ink).padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
        val reps = exercise.setData.firstOrNull()?.reps?.ifBlank { "?" } ?: "?"
        Text("${exercise.setCount} × $reps", style = MaterialTheme.typography.labelLarge)
        Text("☰", modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
private fun WeekOverview(
    plans: List<WorkoutDay>,
    scheduledWorkouts: List<ScheduledWorkout>,
    isDropTarget: (Int) -> Boolean,
    onDayBoundsChanged: (Int, Rect) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("WEEKLY PLAN", fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            weekDayLabels.forEachIndexed { index, dayLabel ->
                val scheduled = scheduledWorkouts.filter { it.dayIndex == index }.minByOrNull { it.order }
                val plan = scheduled?.let { workout -> plans.firstOrNull { it.name == workout.planName } }
                Column(
                    modifier = Modifier.weight(1f).height(54.dp)
                        .onGloballyPositioned { onDayBoundsChanged(index, it.boundsInRoot()) }
                        .background(if (isDropTarget(index)) Mint else plan?.let { colorForPlan(it.colorKey) } ?: PaperLight)
                        .border(2.dp, Ink).padding(top = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(dayLabel, fontWeight = FontWeight.Black)
                    Text(plan?.name?.take(4) ?: "—", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun ExerciseList(exercises: List<Exercise>, modifier: Modifier = Modifier) {
    LazyColumn(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("EXERCISE LIBRARY", fontWeight = FontWeight.Black) }
        items(exercises, key = { "${it.equipmentType}-${it.name}" }) { exercise ->
            Row(
                modifier = Modifier.fillMaxWidth().border(3.dp, Ink).padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                Text(exercise.equipmentType, fontWeight = FontWeight.Black, modifier = Modifier.border(2.dp, Ink).padding(horizontal = 6.dp, vertical = 3.dp))
                Column { Text(exercise.name, fontWeight = FontWeight.Bold); Text(exercise.category) }
            }
        }
    }
}
