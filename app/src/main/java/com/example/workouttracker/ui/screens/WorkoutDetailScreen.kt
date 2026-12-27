package com.example.workouttracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.PlanExercise
import com.example.workouttracker.data.SetData
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.PaperLight
import com.example.workouttracker.ui.theme.Paper
@Composable
fun WorkoutDetailScreen(
    planName: String,
    planExercises: MutableList<PlanExercise>,
    exerciseLibrary: List<Exercise>,
    onStartWorkout: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showExercisePicker by rememberSaveable { mutableStateOf(false) }
    var selectedExercise by remember { mutableStateOf<Exercise?>(null) }
    var planExercisePendingDelete by remember { mutableStateOf<PlanExercise?>(null) }
    var setCountText by rememberSaveable { mutableStateOf("3") }

    Column(modifier = modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppScreenHeader(
            title = "PLAN_",
            subtitle = planName.uppercase(),
            onBack = onBack
        )
        Button(onClick = { showExercisePicker = true }, modifier = Modifier.fillMaxWidth()) {
            Text("+ ADD EXERCISE FROM LIBRARY")
        }
        Button(
            onClick = onStartWorkout,
            enabled = planExercises.isNotEmpty(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("START WORKOUT")
        }
        if (planExercises.isEmpty()) Text("No exercises have been added to this plan yet.")
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(planExercises, key = { it.id }) { planExercise ->
                PlanExerciseCard(
                    planExercise = planExercise,
                    onUpdate = { updated ->
                        val index = planExercises.indexOfFirst { it.id == updated.id }
                        if (index != -1) planExercises[index] = updated
                    },
                    onDelete = { planExercisePendingDelete = planExercise }
                )
            }
        }
    }

    if (showExercisePicker) {
        AlertDialog(
            onDismissRequest = { showExercisePicker = false },
            containerColor = Paper,
            titleContentColor = Ink,
            textContentColor = Ink,
            tonalElevation = 0.dp,
            title = { Text("Choose exercise") },
            text = {
                LazyColumn(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (exerciseLibrary.isEmpty()) {
                        item { Text("Add an exercise to the library first.") }
                    } else {
                        items(exerciseLibrary) { exercise ->
                            ExerciseSummaryRow(
                                equipmentType = exercise.equipmentType,
                                name = exercise.name,
                                category = exercise.category,
                                modifier = Modifier.clickable(role = Role.Button) {
                                    selectedExercise = exercise
                                    setCountText = "3"
                                    showExercisePicker = false
                                }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showExercisePicker = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Ink)
                ) { Text("Close") }
            }
        )
    }

    selectedExercise?.let { exercise ->
        AlertDialog(
            onDismissRequest = { selectedExercise = null },
            containerColor = PaperLight,
            titleContentColor = Ink,
            textContentColor = Ink,
            tonalElevation = 0.dp,
            title = { Text("How many sets?") },
            text = {
                OutlinedTextField(
                    value = setCountText,
                    onValueChange = { value -> setCountText = value.filter(Char::isDigit) },
                    label = { Text("Set count") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    val count = setCountText.toIntOrNull()?.coerceIn(1, 20)
                    if (count != null) {
                        planExercises.add(
                            PlanExercise(
                                id = System.currentTimeMillis(),
                                equipmentType = exercise.equipmentType,
                                exerciseName = exercise.name,
                                category = exercise.category,
                                setCount = count,
                                setData = List(count) { SetData() }
                            )
                        )
                        selectedExercise = null
                    }
                }, colors = ButtonDefaults.textButtonColors(contentColor = Ink)) { Text("Create") }
            },
            dismissButton = {
                TextButton(
                    onClick = { selectedExercise = null },
                    colors = ButtonDefaults.textButtonColors(contentColor = Ink)
                ) { Text("Cancel") }
            }
        )
    }

    planExercisePendingDelete?.let { planExercise ->
        ConfirmDeleteDialog(
            itemName = planExercise.exerciseName,
            onConfirm = {
                planExercises.remove(planExercise)
                planExercisePendingDelete = null
            },
            onDismiss = { planExercisePendingDelete = null }
        )
    }
}

@Composable
private fun PlanExerciseCard(
    planExercise: PlanExercise,
    onUpdate: (PlanExercise) -> Unit,
    onDelete: () -> Unit
) {
    var showNoteField by rememberSaveable(planExercise.id) { mutableStateOf(planExercise.notes.isNotBlank()) }
    Card(modifier = Modifier.fillMaxWidth(), border = BorderStroke(1.dp, Color(0xFF455A64))) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("${planExercise.equipmentType} ${planExercise.exerciseName}", style = MaterialTheme.typography.titleMedium)
            Text(planExercise.category, style = MaterialTheme.typography.bodySmall)
            Text("Set table", style = MaterialTheme.typography.titleSmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(planExercise.setData) { index, set ->
                    SetColumn(
                        setNumber = index + 1,
                        set = set,
                        onUpdate = { updatedSet ->
                            val updatedSets = planExercise.setData.toMutableList()
                            updatedSets[index] = updatedSet
                            onUpdate(planExercise.copy(setData = updatedSets))
                        }
                    )
                }
            }
            if (showNoteField) {
                OutlinedTextField(
                    value = planExercise.notes,
                    onValueChange = { onUpdate(planExercise.copy(notes = it)) },
                    label = { Text("Note") },
                    modifier = Modifier.fillMaxWidth()
                )
            } else {
                TextButton(onClick = { showNoteField = true }) { Text("+ Add note") }
            }
            TextButton(onClick = onDelete) { Text("Remove exercise") }
        }
    }
}

@Composable
private fun SetColumn(setNumber: Int, set: SetData, onUpdate: (SetData) -> Unit) {
    Column(modifier = Modifier.width(150.dp).padding(vertical = 2.dp)) {
        Text("Set $setNumber", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(set.load, { onUpdate(set.copy(load = it)) }, label = { Text("Kg") })
        OutlinedTextField(set.reps, { onUpdate(set.copy(reps = it)) }, label = { Text("Reps") })
        OutlinedTextField(set.rir, { onUpdate(set.copy(rir = it)) }, label = { Text("RiR") })
    }
}
