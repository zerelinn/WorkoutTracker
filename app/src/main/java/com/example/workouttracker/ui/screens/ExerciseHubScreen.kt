package com.example.workouttracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.workouttracker.R
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.PlanExercise
import com.example.workouttracker.data.ScheduledWorkout
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.data.appendWorkout
import com.example.workouttracker.data.findPlan
import com.example.workouttracker.data.startOfWeek
import java.time.LocalDate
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
import com.example.workouttracker.ui.theme.WarmGrey
import kotlinx.coroutines.launch

private enum class ExerciseSection { Plans, Library }

private val weekDayLabels = listOf("MON", "TUE", "WED", "THU", "FRI", "SAT", "SUN")
private val planColors = mapOf(
    "paper" to Paper,
    "paperLight" to PaperLight,
    "sun" to Sun,
    "mint" to Mint,
    "sky" to Sky,
    "pink" to Pink,
    "peach" to Peach,
    "lilac" to Lilac,
    "aquaMint" to AquaMint,
    "salmon" to Salmon,
    "lavender" to Lavender,
    "coral" to Coral,
    "mistBlue" to MistBlue,
    "pistachio" to Pistachio,
    "dustyRed" to Color(0xFFE8A3A3),
    "cyan" to Color(0xFFA9D6DF),
    "olive" to Color(0xFFD5D99A),
    "beige" to Color(0xFFD4B5A0),
    "orchid" to Color(0xFFDAB4DF),
    "dustyBlue" to Color(0xFFA8BBD0),
    "bubblegum" to Color(0xFFF1B4C4),
    "sand" to Color(0xFFE9CB9D),
    "sage" to Color(0xFFA5C9B5),
    "pastelCoral" to Color(0xFFF2AFA0),
    "pastelLavender" to Color(0xFFD3CCE8),
    "warmGrey" to Color(0xFFC8C5BA)
)

internal fun colorForPlan(key: String): Color = planColors[key] ?: Sun

@Composable
fun ExerciseHubScreen(
    plans: List<WorkoutDay>,
    exercises: List<Exercise>,
    planExercises: Map<Long, List<PlanExercise>>,
    scheduledWorkouts: MutableList<ScheduledWorkout>,
    onBack: () -> Unit,
    onOpenPlanManager: () -> Unit,
    onOpenExerciseManager: () -> Unit,
    onExerciseClick: (Exercise) -> Unit,
    onPlanClick: (WorkoutDay) -> Unit,
    onPlanColorChange: (WorkoutDay, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val pagerState = rememberPagerState { ExerciseSection.entries.size }
    val scope = rememberCoroutineScope()
    val section = ExerciseSection.entries[pagerState.currentPage]

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppScreenHeader(
            title = "EXERCISE_",
            subtitle = "EXERCISE & PLAN TRACKING",
            onBack = onBack
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ExerciseSectionButton(
                text = "PLANS",
                background = MistBlue,
                selected = section == ExerciseSection.Plans,
                onClick = { scope.launch { pagerState.animateScrollToPage(ExerciseSection.Plans.ordinal) } },
                modifier = Modifier.weight(1f)
            )
            ExerciseSectionButton(
                text = "LIBRARY",
                background = Pink,
                selected = section == ExerciseSection.Library,
                onClick = { scope.launch { pagerState.animateScrollToPage(ExerciseSection.Library.ordinal) } },
                modifier = Modifier.weight(1f)
            )
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.weight(1f).fillMaxWidth()
        ) { page ->
            when (ExerciseSection.entries[page]) {
                ExerciseSection.Plans -> PlanList(
                    plans = plans,
                    planExercises = planExercises,
                    scheduledWorkouts = scheduledWorkouts,
                    onPlanClick = onPlanClick,
                    onPlanColorChange = onPlanColorChange,
                    modifier = Modifier.fillMaxSize()
                )
                ExerciseSection.Library -> LibrarySection(
                    exercises = exercises,
                    onExerciseClick = onExerciseClick,
                    modifier = Modifier.fillMaxSize()
                )
            }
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
    val weekStart = LocalDate.now().startOfWeek()
    val dayBounds = remember(weekStart) { mutableStateMapOf<LocalDate, Rect>() }
    var draggedPlanId by remember { mutableStateOf<Long?>(null) }
    var dragPosition by remember { mutableStateOf<Offset?>(null) }
    var listOrigin by remember { mutableStateOf(Offset.Zero) }
    var listHeight by remember { mutableStateOf(0f) }
    val listState = rememberScrollState()
    val dragScope = rememberCoroutineScope()
    var colorPickerPlan by remember { mutableStateOf<WorkoutDay?>(null) }
    val draggablePlans = remember { mutableStateMapOf<Long, Boolean>() }

    fun clearPlanDrag() {
        draggedPlanId = null
        dragPosition = null
    }

    fun finishPlanDrag(position: Offset) {
        val plan = plans.firstOrNull { it.id == draggedPlanId }
        val targetDay = dayBounds.entries.firstOrNull { it.value.contains(position) }?.key
        if (plan != null && targetDay != null) {
            scheduledWorkouts.appendWorkout(targetDay, plan)
        }
        clearPlanDrag()
    }

    Box(modifier = modifier.fillMaxWidth().onGloballyPositioned {
        listOrigin = it.positionInRoot()
        listHeight = it.size.height.toFloat()
    }) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(listState),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WeekOverview(
            plans = plans,
            scheduledWorkouts = scheduledWorkouts,
            weekStart = weekStart,
            isDropTarget = { date -> dragPosition?.let { dayBounds[date]?.contains(it) } == true },
            onDayBoundsChanged = { date, bounds -> dayBounds[date] = bounds }
        )
        Text("WORKOUT PLANS", fontWeight = FontWeight.Black)
        plans.forEach { plan ->
            PlanPreviewCard(
                plan = plan,
                exercises = planExercises[plan.id].orEmpty(),
                onOpen = { onPlanClick(plan) },
                onChooseColor = { colorPickerPlan = plan },
                dragEnabled = draggablePlans[plan.id] == true,
                onToggleDrag = { draggablePlans[plan.id] = draggablePlans[plan.id] != true },
                onDragStart = { planId, position -> draggedPlanId = planId; dragPosition = position },
                onDragMove = {
                    dragPosition = it
                    val localY = it.y - listOrigin.y
                    when {
                        localY < 72f -> dragScope.launch { listState.scrollBy(-24f) }
                        localY > listHeight - 72f -> dragScope.launch { listState.scrollBy(24f) }
                    }
                },
                onDragEnd = ::finishPlanDrag,
                onDragCancel = ::clearPlanDrag
            )
        }
    }

    val previewPlan = plans.firstOrNull { it.id == draggedPlanId }
    val previewPosition = dragPosition
    if (previewPlan != null && previewPosition != null) {
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (previewPosition.x - listOrigin.x - 72.dp.toPx()).toInt(),
                        (previewPosition.y - listOrigin.y - 24.dp.toPx()).toInt()
                    )
                }
                .width(190.dp)
                .graphicsLayer { scaleX = 0.78f; scaleY = 0.78f; alpha = 0.92f }
                .background(Ink)
                .padding(end = 4.dp, bottom = 4.dp)
                .background(colorForPlan(previewPlan.colorKey))
                .border(3.dp, Ink)
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Text(previewPlan.name, fontWeight = FontWeight.Black, maxLines = 2)
        }
    }
    }

    colorPickerPlan?.let { plan ->
        PlanColorPicker(
            selectedColorKey = plan.colorKey,
            onDismiss = { colorPickerPlan = null },
            onChooseColor = { colorKey ->
                onPlanColorChange(plan, colorKey)
                colorPickerPlan = null
            }
        )
    }
}

@Composable
internal fun PlanColorPicker(
    selectedColorKey: String,
    onDismiss: () -> Unit,
    onChooseColor: (String) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PaperLight,
        titleContentColor = Ink,
        textContentColor = Ink,
        tonalElevation = 0.dp,
        title = { Text("PLAN COLOR") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                planColors.entries.chunked(5).forEach { rowColors ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowColors.forEach { (colorKey, color) ->
                            Box(
                                modifier = Modifier.size(36.dp).background(color)
                                    .border(if (selectedColorKey == colorKey) 4.dp else 2.dp, Ink)
                                    .clickable { onChooseColor(colorKey) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = Ink)) {
                Text("CLOSE")
            }
        }
    )
}

@Composable
private fun PlanPreviewCard(
    plan: WorkoutDay,
    exercises: List<PlanExercise>,
    onOpen: () -> Unit,
    onChooseColor: () -> Unit,
    dragEnabled: Boolean,
    onToggleDrag: () -> Unit,
    onDragStart: (Long, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: (Offset) -> Unit,
    onDragCancel: () -> Unit
) {
    var cardOrigin by remember(plan.id) { mutableStateOf(Offset.Zero) }
    val planRegions = exercises
        .flatMap { it.category.split("•").map(String::trim) }
        .filter { it.isNotBlank() && it != "Other" }
        .distinct()
    Box(
        modifier = Modifier.fillMaxWidth().onGloballyPositioned { cardOrigin = it.positionInRoot() }
            .clickable(onClick = onOpen)
            .pointerInput(plan.id, dragEnabled) {
                if (dragEnabled) detectDragGestures(
                    orientationLock = Orientation.Vertical,
                    onDragStart = { _, change, _ -> onDragStart(plan.id, cardOrigin + change.position) },
                    onDrag = { change, _ -> onDragMove(cardOrigin + change.position) },
                    onDragEnd = { change -> onDragEnd(cardOrigin + change.position) },
                    onDragCancel = onDragCancel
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
                Icon(
                    painter = painterResource(
                        if (dragEnabled) R.drawable.ic_arrows_out_cardinal_bold
                        else R.drawable.ic_arrows_in_cardinal_bold
                    ),
                    contentDescription = if (dragEnabled) "Disable plan moving" else "Enable plan moving",
                    tint = Ink,
                    modifier = Modifier.padding(start = 8.dp).size(28.dp).clickable(onClick = onToggleDrag)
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
    ExerciseSummaryRow(
        equipmentType = exercise.equipmentType,
        name = exercise.exerciseName,
        category = exercise.category
    ) {
        Text("${exercise.setCount} SETS", style = MaterialTheme.typography.labelLarge)
        Text("☰", modifier = Modifier.padding(start = 8.dp))
    }
}

@Composable
internal fun ExerciseSummaryRow(
    equipmentType: String,
    name: String,
    category: String,
    modifier: Modifier = Modifier,
    trailingContent: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth().background(PaperLight).border(2.dp, Ink).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val equipmentColor = when (equipmentType) {
            "DB" -> Sun
            "BB" -> MistBlue
            "Machine" -> Salmon
            "Bodyweight" -> Peach
            "Cable" -> Pistachio
            "ZB" -> Lilac
            else -> Paper
        }
        Text(
            text = equipmentType,
            fontWeight = FontWeight.Black,
            modifier = Modifier.background(equipmentColor).border(2.dp, Ink).padding(horizontal = 5.dp, vertical = 2.dp)
        )
        Column(modifier = Modifier.weight(1f).padding(start = 8.dp)) {
            Text(name, fontWeight = FontWeight.Bold)
            Text(
                category,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 3.dp).border(1.dp, Ink).padding(horizontal = 4.dp, vertical = 1.dp)
            )
        }
        trailingContent?.invoke()
    }
}

@Composable
private fun WeekOverview(
    plans: List<WorkoutDay>,
    scheduledWorkouts: List<ScheduledWorkout>,
    weekStart: LocalDate,
    isDropTarget: (LocalDate) -> Boolean,
    onDayBoundsChanged: (LocalDate, Rect) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("WEEKLY PLAN", fontWeight = FontWeight.Black)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            weekDayLabels.forEachIndexed { index, dayLabel ->
                val date = weekStart.plusDays(index.toLong())
                val assignments = scheduledWorkouts.filter { it.date == date }.sortedBy { it.order }
                val planNames = assignments.map { it.findPlan(plans)?.name ?: it.planName }
                val dropTarget = isDropTarget(date)
                Box(
                    modifier = Modifier.weight(1f).height(54.dp)
                        .onGloballyPositioned { onDayBoundsChanged(date, it.boundsInRoot()) }
                        .background(if (dropTarget && assignments.isEmpty()) Mint else PaperLight)
                        .border(if (dropTarget) 3.dp else 2.dp, if (dropTarget) Mint else Ink)
                        .clearAndSetSemantics {
                            contentDescription = if (planNames.isEmpty()) {
                                "$dayLabel, no plans"
                            } else {
                                "$dayLabel, ${planNames.joinToString()}"
                            }
                        },
                    contentAlignment = Alignment.TopCenter
                ) {
                    Row(modifier = Modifier.matchParentSize().padding(2.dp)) {
                        assignments.forEach { workout ->
                            val color = workout.findPlan(plans)?.colorKey?.let(::colorForPlan) ?: PaperLight
                            Box(Modifier.weight(1f).fillMaxHeight().background(color))
                        }
                    }
                    Column(
                        modifier = Modifier.padding(top = 5.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(dayLabel, fontWeight = FontWeight.Black)
                        Text(
                            text = when (planNames.size) {
                                0 -> "—"
                                1 -> planNames.first().take(4)
                                else -> planNames.size.toString()
                            },
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ExerciseList(
    exercises: List<Exercise>,
    modifier: Modifier = Modifier,
    onExerciseClick: (Exercise) -> Unit = {}
) {
    LazyColumn(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("EXERCISE LIBRARY", fontWeight = FontWeight.Black) }
        items(exercises, key = { "${it.equipmentType}-${it.name}" }) { exercise ->
            Row(
                modifier = Modifier.fillMaxWidth().background(PaperLight).border(3.dp, Ink)
                    .clickable { onExerciseClick(exercise) }.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically
            ) {
                val equipmentColor = when (exercise.equipmentType) {
                    "DB" -> Sun
                    "BB" -> MistBlue
                    "Machine" -> Salmon
                    "Bodyweight" -> Peach
                    "Cable" -> Pistachio
                    "ZB" -> Lilac
                    else -> Paper
                }
                Text(exercise.equipmentType, fontWeight = FontWeight.Black, modifier = Modifier.background(equipmentColor).border(2.dp, Ink).padding(horizontal = 6.dp, vertical = 3.dp))
                Column { Text(exercise.name, fontWeight = FontWeight.Bold); Text(exercise.category) }
            }
        }
    }
}

@Composable
private fun LibrarySection(
    exercises: List<Exercise>,
    onExerciseClick: (Exercise) -> Unit,
    modifier: Modifier = Modifier
) {
    ExerciseList(exercises, modifier.fillMaxSize(), onExerciseClick)
}
