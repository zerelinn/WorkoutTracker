package com.example.workouttracker.ui.screens

import com.example.workouttracker.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.ScheduledWorkout
import com.example.workouttracker.data.appendWorkout
import com.example.workouttracker.data.findPlan
import com.example.workouttracker.data.startOfWeek
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.ui.theme.AquaMint
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.PaperLight
import com.example.workouttracker.ui.theme.Lilac
import com.example.workouttracker.ui.theme.MistBlue
import com.example.workouttracker.ui.theme.Peach
import com.example.workouttracker.ui.theme.Pistachio
import com.example.workouttracker.ui.theme.Salmon
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState

import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val weekDateFormat = DateTimeFormatter.ofPattern("d MMM yyyy")

@Composable
fun WeekScheduleScreen(
    plans: List<WorkoutDay>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    onPlanColorChange: (WorkoutDay, String) -> Unit,
    onOpenPlanManager: () -> Unit,
    onOpenExerciseManager: () -> Unit,
    onOpenFoodTracker: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenProfile: () -> Unit,
    onOpenArchive: () -> Unit,
    onBack: () -> Unit,
    onWorkoutClick: (ScheduledWorkout) -> Unit,
    modifier: Modifier = Modifier
) {
    val weekStart = LocalDate.now().startOfWeek()
    val weekEnd = weekStart.plusDays(6)
    val dayBounds = remember(weekStart) { mutableStateMapOf<LocalDate, Rect>() }
    val workoutBounds = remember(weekStart) { mutableStateMapOf<Long, Rect>() }
    var removeBounds by remember(weekStart) { mutableStateOf<Rect?>(null) }
    var draggedWorkoutId by remember { mutableStateOf<Long?>(null) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }
    var workoutPendingRemoval by remember { mutableStateOf<ScheduledWorkout?>(null) }

    fun finishDrag() {
        val workoutId = draggedWorkoutId
        val targetDay = dragPosition?.let { position ->
            dayBounds.entries.firstOrNull { (_, bounds) -> bounds.contains(position) }?.key
        }
        if (workoutId != null) {
            val position = dragPosition
            if (position != null && removeBounds?.contains(position) == true) {
                workoutPendingRemoval = scheduledWorkouts.firstOrNull { it.id == workoutId }
            } else if (position != null && targetDay != null) {
                val targetWorkoutId = workoutBounds.entries
                    .firstOrNull { (id, bounds) -> id != workoutId && bounds.contains(position) }
                    ?.key
                moveWorkoutToPosition(scheduledWorkouts, workoutId, targetDay, targetWorkoutId)
            }
        }
        draggedWorkoutId = null
        dragPosition = null
    }

    Column(
        modifier = modifier.fillMaxSize().padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppScreenHeader(
            title = "WORKOUT_TRACKER_",
            subtitle = "${weekStart.format(weekDateFormat)} - ${weekEnd.format(weekDateFormat)}",
            onBack = onBack,
            modifier = Modifier.padding(horizontal = 16.dp)
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(7, key = { weekStart.plusDays(it.toLong()).toEpochDay() }) { index ->
                val date = weekStart.plusDays(index.toLong())
                DaySlot(
                    date = date,
                    plans = plans,
                    scheduledWorkouts = scheduledWorkouts,
                    onPlanColorChange = onPlanColorChange,
                    onWorkoutClick = onWorkoutClick,
                    isDropTarget = dragPosition?.let { position ->
                        dayBounds[date]?.contains(position) == true
                    } == true,
                    onBoundsChanged = { bounds -> dayBounds[date] = bounds },
                    onDragStart = { workout, position ->
                        draggedWorkoutId = workout.id
                        dragPosition = position
                    },
                    onDragMove = { position -> dragPosition = position },
                    onDragEnd = ::finishDrag,
                    onWorkoutBoundsChanged = { workoutId, bounds -> workoutBounds[workoutId] = bounds }
                )
            }
        }
        if (draggedWorkoutId != null) {
            val overRemoveTarget = dragPosition?.let { removeBounds?.contains(it) } == true
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(54.dp)
                    .onGloballyPositioned { removeBounds = it.boundsInRoot() }
                    .background(if (overRemoveTarget) Salmon else PaperLight)
                    .border(3.dp, Ink),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_trash),
                        contentDescription = null,
                        tint = Color.Unspecified,
                        modifier = Modifier.size(22.dp)
                    )
                    Text("DROP HERE TO REMOVE", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }

    workoutPendingRemoval?.let { workout ->
        ConfirmDeleteDialog(
            itemName = "${workout.planName} from the schedule",
            onConfirm = {
                removeWorkoutFromSchedule(scheduledWorkouts, workout.id)
                workoutPendingRemoval = null
            },
            onDismiss = { workoutPendingRemoval = null }
        )
    }
}

private fun removeWorkoutFromSchedule(
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    workoutId: Long
) {
    val workout = scheduledWorkouts.firstOrNull { it.id == workoutId } ?: return
    scheduledWorkouts.removeAll { it.id == workoutId }
    scheduledWorkouts.filter { it.date == workout.date }
        .sortedBy { it.order }
        .forEachIndexed { order, remaining ->
            val index = scheduledWorkouts.indexOfFirst { it.id == remaining.id }
            if (index >= 0) scheduledWorkouts[index] = remaining.copy(order = order)
        }
}

@Composable
private fun DaySlot(
    date: LocalDate,
    plans: List<WorkoutDay>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    onPlanColorChange: (WorkoutDay, String) -> Unit,
    onWorkoutClick: (ScheduledWorkout) -> Unit,
    isDropTarget: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onDragStart: (ScheduledWorkout, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onWorkoutBoundsChanged: (Long, Rect) -> Unit
) {
    var showPlanPicker by rememberSaveable { mutableStateOf(false) }
    var colorPickerPlanId by rememberSaveable { mutableStateOf<Long?>(null) }
    val workoutsForDay = scheduledWorkouts.filter { it.date == date }

    fun updateWorkout(id: Long, update: (ScheduledWorkout) -> ScheduledWorkout) {
        val index = scheduledWorkouts.indexOfFirst { it.id == id }
        if (index >= 0) scheduledWorkouts[index] = update(scheduledWorkouts[index])
    }

    Column(modifier = Modifier.width(190.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .height(310.dp)
                .onGloballyPositioned { onBoundsChanged(it.boundsInRoot()) },
            colors = CardDefaults.cardColors(
                containerColor = if (isDropTarget) Color(0xFFB6C6F9) else MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(3.dp, Color(0xFF171717))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = date.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { contentDescription = date.format(weekDateFormat) }
                )
                if (workoutsForDay.isEmpty()) {
                    Text("Empty", style = MaterialTheme.typography.bodyMedium)
                }
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(workoutsForDay.sortedBy { it.order }, key = { it.id }) { workout ->
                        val plan = workout.findPlan(plans)
                        ScheduledWorkoutCard(
                            workout = workout,
                            background = plan?.colorKey?.let(::colorForPlan) ?: PaperLight,
                            onOpen = { onWorkoutClick(workout) },
                            onChooseColor = plan?.let { selectedPlan -> { colorPickerPlanId = selectedPlan.id } },
                            onCompletionChange = { isCompleted ->
                                updateWorkout(workout.id) { it.copy(isCompleted = isCompleted) }
                            },
                            onDragStart = { position -> onDragStart(workout, position) },
                            onDragMove = onDragMove,
                            onDragEnd = onDragEnd,
                            onBoundsChanged = { bounds -> onWorkoutBoundsChanged(workout.id, bounds) }
                        )
                    }
                }
            }
        }
        OutlinedButton(onClick = { showPlanPicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+")
        }
    }

    plans.firstOrNull { it.id == colorPickerPlanId }?.let { plan ->
        PlanColorPicker(
            selectedColorKey = plan.colorKey,
            onDismiss = { colorPickerPlanId = null },
            onChooseColor = { colorKey ->
                onPlanColorChange(plan, colorKey)
                colorPickerPlanId = null
            }
        )
    }

    if (showPlanPicker) {
        AlertDialog(
            onDismissRequest = { showPlanPicker = false },
            containerColor = PaperLight,
            titleContentColor = Ink,
            textContentColor = Ink,
            tonalElevation = 0.dp,
            title = { Text("Choose workout plan") },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (plans.isEmpty()) {
                        item { Text("Create a workout plan first.") }
                    } else {
                        items(plans, key = { it.id }) { plan ->
                            Card(
                                onClick = {
                                    scheduledWorkouts.appendWorkout(date, plan)
                                    showPlanPicker = false
                                },
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = PaperLight, contentColor = Ink),
                                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                border = BorderStroke(2.dp, Ink)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        Modifier.size(width = 12.dp, height = 26.dp)
                                            .background(colorForPlan(plan.colorKey))
                                            .border(1.dp, Ink)
                                    )
                                    Text(
                                        text = plan.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showPlanPicker = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Ink)
                ) { Text("Close") }
            }
        )
    }
}

@Composable
private fun ScheduledWorkoutCard(
    workout: ScheduledWorkout,
    background: Color,
    onOpen: () -> Unit,
    onChooseColor: (() -> Unit)?,
    onCompletionChange: (Boolean) -> Unit,
    onDragStart: (Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onBoundsChanged: (Rect) -> Unit
) {
    var cardBounds by remember { mutableStateOf<Rect?>(null) }
    Card(
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned {
                cardBounds = it.boundsInRoot()
                onBoundsChanged(cardBounds!!)
            }
            .pointerInput(workout.id) {
                detectDragGestures(
                    onDragStart = { position ->
                        cardBounds?.let { bounds ->
                            onDragStart(Offset(bounds.left + position.x, bounds.top + position.y))
                        }
                    },
                    onDrag = { change, _ ->
                        change.consume()
                        cardBounds?.let { bounds ->
                            onDragMove(Offset(bounds.left + change.position.x, bounds.top + change.position.y))
                        }
                    },
                    onDragEnd = onDragEnd,
                    onDragCancel = onDragEnd
                )
            },
        colors = CardDefaults.cardColors(containerColor = background, contentColor = Ink),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(3.dp, Color(0xFF171717))
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                workout.planName,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f).padding(vertical = 8.dp)
            )
            if (onChooseColor != null) {
                IconButton(onClick = onChooseColor) {
                    Icon(
                        painter = painterResource(R.drawable.ic_palette),
                        contentDescription = "Change plan color for ${workout.planName}",
                        tint = Ink,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Checkbox(
                checked = workout.isCompleted,
                onCheckedChange = onCompletionChange,
                colors = CheckboxDefaults.colors(
                    checkedColor = Ink,
                    uncheckedColor = Ink,
                    checkmarkColor = PaperLight
                ),
                modifier = Modifier.semantics {
                    contentDescription = "${workout.planName} completion"
                }
            )
        }
    }
}

private fun moveWorkoutToPosition(
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    workoutId: Long,
    targetDay: LocalDate,
    targetWorkoutId: Long?
) {
    val movingWorkout = scheduledWorkouts.firstOrNull { it.id == workoutId } ?: return
    val sourceDay = movingWorkout.date
    val sourceWorkouts = scheduledWorkouts
        .filter { it.date == sourceDay && it.id != workoutId }
        .sortedBy { it.order }
        .toMutableList()
    val targetWorkouts = if (sourceDay == targetDay) {
        sourceWorkouts
    } else {
        scheduledWorkouts.filter { it.date == targetDay }.sortedBy { it.order }.toMutableList()
    }
    val targetIndex = targetWorkoutId
        ?.let { id -> targetWorkouts.indexOfFirst { it.id == id } }
        ?.takeIf { it >= 0 }
        ?: targetWorkouts.size

    targetWorkouts.add(targetIndex, movingWorkout.copy(date = targetDay))
    val groupsToNormalize = if (sourceDay == targetDay) {
        listOf(targetWorkouts)
    } else {
        listOf(sourceWorkouts, targetWorkouts)
    }
    groupsToNormalize.forEach { group ->
        group.forEachIndexed { order, workout ->
            val index = scheduledWorkouts.indexOfFirst { it.id == workout.id }
            if (index != -1) {
                scheduledWorkouts[index] = workout.copy(order = order)
            }
        }
    }
}
