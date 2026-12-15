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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.ScheduledWorkout
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.ui.theme.AquaMint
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

private val weekDays = listOf(
    "Pazartesi", "Salı", "Çarşamba", "Perşembe", "Cuma", "Cumartesi", "Pazar"
)

@Composable
fun WeekScheduleScreen(
    plans: List<WorkoutDay>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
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
    val dayBounds = remember { mutableStateMapOf<Int, Rect>() }
    val workoutBounds = remember { mutableStateMapOf<Long, Rect>() }
    var draggedWorkoutId by remember { mutableStateOf<Long?>(null) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }

    fun finishDrag() {
        val workoutId = draggedWorkoutId
        val targetDay = dragPosition?.let { position ->
            dayBounds.entries.firstOrNull { (_, bounds) -> bounds.contains(position) }?.key
        }
        if (workoutId != null && targetDay != null) {
            val targetWorkoutId = workoutBounds.entries
                .firstOrNull { (id, bounds) -> id != workoutId && bounds.contains(dragPosition!!) }
                ?.key
            moveWorkoutToPosition(scheduledWorkouts, workoutId, targetDay, targetWorkoutId)
        }
        draggedWorkoutId = null
        dragPosition = null
    }

    Column(
        modifier = modifier.fillMaxSize().padding(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = "Geri",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = "WORKOUT_TRACKER_",
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.headlineLarge
            )
        }
        Text(
            text = "HAFTALIK PLAN / SÜRÜKLE & BIRAK",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleMedium
        )
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(weekDays.size) { dayIndex ->
                DaySlot(
                    dayName = weekDays[dayIndex],
                    dayIndex = dayIndex,
                    plans = plans,
                    scheduledWorkouts = scheduledWorkouts,
                    onWorkoutClick = onWorkoutClick,
                    isDropTarget = dragPosition?.let { position ->
                        dayBounds[dayIndex]?.contains(position) == true
                    } == true,
                    onBoundsChanged = { bounds -> dayBounds[dayIndex] = bounds },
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
    }
}

@Composable
private fun DaySlot(
    dayName: String,
    dayIndex: Int,
    plans: List<WorkoutDay>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    onWorkoutClick: (ScheduledWorkout) -> Unit,
    isDropTarget: Boolean,
    onBoundsChanged: (Rect) -> Unit,
    onDragStart: (ScheduledWorkout, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onWorkoutBoundsChanged: (Long, Rect) -> Unit
) {
    var showPlanPicker by rememberSaveable { mutableStateOf(false) }
    val workoutsForDay = scheduledWorkouts.filter { it.dayIndex == dayIndex }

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
                Text(dayName, style = MaterialTheme.typography.titleMedium)
                if (workoutsForDay.isEmpty()) {
                    Text("Boş", style = MaterialTheme.typography.bodyMedium)
                }
                LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(workoutsForDay.sortedBy { it.order }, key = { it.id }) { workout ->
                        ScheduledWorkoutCard(
                            workout = workout,
                            onOpen = { onWorkoutClick(workout) },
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

    if (showPlanPicker) {
        AlertDialog(
            onDismissRequest = { showPlanPicker = false },
            title = { Text("Antrenman planı seç") },
            text = {
                Column {
                    if (plans.isEmpty()) {
                        Text("Önce antrenman planı oluşturmalısın.")
                    } else {
                        plans.forEach { plan ->
                            TextButton(
                                onClick = {
                                    scheduledWorkouts.add(
                                        ScheduledWorkout(
                                            id = System.currentTimeMillis(),
                                            dayIndex = dayIndex,
                                            planName = plan.name,
                                            order = scheduledWorkouts.count { it.dayIndex == dayIndex }
                                        )
                                    )
                                    showPlanPicker = false
                                }
                            ) {
                                Text(plan.name)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPlanPicker = false }) { Text("Kapat") }
            }
        )
    }
}

@Composable
private fun ScheduledWorkoutCard(
    workout: ScheduledWorkout,
    onOpen: () -> Unit,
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
        colors = CardDefaults.cardColors(containerColor = Color(0xFFB7DFA1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(3.dp, Color(0xFF171717))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(workout.planName, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun moveWorkoutToPosition(
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    workoutId: Long,
    targetDay: Int,
    targetWorkoutId: Long?
) {
    val movingWorkout = scheduledWorkouts.firstOrNull { it.id == workoutId } ?: return
    val sourceDay = movingWorkout.dayIndex
    val sourceWorkouts = scheduledWorkouts
        .filter { it.dayIndex == sourceDay && it.id != workoutId }
        .sortedBy { it.order }
        .toMutableList()
    val targetWorkouts = if (sourceDay == targetDay) {
        sourceWorkouts
    } else {
        scheduledWorkouts.filter { it.dayIndex == targetDay }.sortedBy { it.order }.toMutableList()
    }
    val targetIndex = targetWorkoutId
        ?.let { id -> targetWorkouts.indexOfFirst { it.id == id } }
        ?.takeIf { it >= 0 }
        ?: targetWorkouts.size

    targetWorkouts.add(targetIndex, movingWorkout.copy(dayIndex = targetDay))
    val groupsToNormalize = if (sourceDay == targetDay) {
        listOf(targetWorkouts)
    } else {
        listOf(sourceWorkouts, targetWorkouts)
    }
    groupsToNormalize.forEach { group ->
        group.forEachIndexed { order, workout ->
            val index = scheduledWorkouts.indexOfFirst { it.id == workout.id }
            if (index != -1) {
                scheduledWorkouts[index] = workout.copy(dayIndex = workout.dayIndex, order = order)
            }
        }
    }
}
