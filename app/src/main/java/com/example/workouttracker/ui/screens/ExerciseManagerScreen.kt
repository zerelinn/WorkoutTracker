package com.example.workouttracker.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.Exercise

private val equipmentTypes = listOf("DB", "BB", "ZB", "Machine", "Cable", "Bodyweight")
private val muscleGroups = listOf(
    "Chest", "Back", "Shoulders", "Biceps", "Triceps",
    "Quads", "Hamstrings", "Glutes", "Calves", "Abs", "Adductors"
)

@Composable
fun ExerciseManagerScreen(
    exercises: MutableList<Exercise>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    exerciseToEdit: Exercise? = null
) {
    var equipmentType by rememberSaveable { mutableStateOf("DB") }
    var exerciseName by rememberSaveable { mutableStateOf("") }
    var selectedRegionsText by rememberSaveable { mutableStateOf("") }
    var editingIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    LaunchedEffect(exerciseToEdit) {
        val exercise = exerciseToEdit ?: return@LaunchedEffect
        editingIndex = exercises.indexOf(exercise).takeIf { it >= 0 }
        equipmentType = exercise.equipmentType
        exerciseName = exercise.name
        selectedRegionsText = exercise.category.takeUnless { it == "Other" }.orEmpty()
    }

    fun clearForm() {
        equipmentType = "DB"
        exerciseName = ""
        selectedRegionsText = ""
        editingIndex = null
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppScreenHeader(
            title = "EXERCISE_LIBRARY_",
            subtitle = if (editingIndex == null) "ADD A NEW EXERCISE" else "EDIT EXERCISE",
            onBack = onBack
        )
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            equipmentTypes.forEach { type ->
                FilterChip(
                    selected = equipmentType == type,
                    onClick = { equipmentType = type },
                    label = { Text(type) }
                )
            }
        }
        OutlinedTextField(
            value = exerciseName,
            onValueChange = { exerciseName = it },
            label = { Text("Exercise name (e.g. Chest Press)") },
            modifier = Modifier.fillMaxWidth()
        )
        Text("MUSCLE GROUPS", style = MaterialTheme.typography.labelLarge)
        muscleGroups.chunked(2).forEach { regionRow ->
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                regionRow.forEach { region ->
                    val isSelected = selectedRegionsText
                        .split(" • ")
                        .any { it == region }
                    FilterChip(
                        selected = isSelected,
                        onClick = {
                            val selected = selectedRegionsText
                                .split(" • ")
                                .filter { it.isNotBlank() }
                                .toMutableSet()
                            if (region in selected) selected.remove(region) else selected.add(region)
                            selectedRegionsText = muscleGroups.filter { it in selected }.joinToString(" • ")
                        },
                        label = { Text(region) }
                    )
                }
            }
        }
        Button(
            onClick = {
                if (exerciseName.isNotBlank()) {
                    val updatedExercise = Exercise(
                        equipmentType = equipmentType,
                        name = exerciseName.trim(),
                        category = selectedRegionsText.ifBlank { "Other" }
                    )
                    val index = editingIndex
                    if (index == null) exercises.add(updatedExercise) else exercises[index] = updatedExercise
                    clearForm()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editingIndex == null) "+ ADD EXERCISE" else "SAVE CHANGES")
        }
        if (editingIndex != null) {
            TextButton(onClick = ::clearForm) { Text("CANCEL") }
        }

        Text("EXERCISE LIBRARY", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(exercises) { index, exercise ->
                Card(
                    onClick = {
                        equipmentType = exercise.equipmentType
                        exerciseName = exercise.name
                        selectedRegionsText = exercise.category.takeUnless { it == "Other" }.orEmpty()
                        editingIndex = index
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("${exercise.equipmentType} ${exercise.name}", style = MaterialTheme.typography.titleMedium)
                        Text(exercise.category, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
