package com.example.workouttracker.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.Exercise
import com.example.workouttracker.data.MuscleGroups
import com.example.workouttracker.data.MuscleView
import com.example.workouttracker.ui.components.MuscleMap
import com.example.workouttracker.ui.components.rememberMuscleSvgDocument
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.PaperLight

private val equipmentTypes = listOf("DB", "BB", "ZB", "Machine", "Cable", "Bodyweight")
@Composable
fun ExerciseManagerScreen(
    exercises: MutableList<Exercise>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    exerciseToEdit: Exercise? = null
) {
    var equipmentType by rememberSaveable { mutableStateOf("DB") }
    var exerciseName by rememberSaveable { mutableStateOf("") }
    var editingIndex by rememberSaveable { mutableStateOf<Int?>(null) }
    var targetMuscleView by remember { mutableStateOf(MuscleView.FRONT) }
    val selectedTargetMuscleIds = remember { mutableStateListOf<String>() }
    var showTargetMusclePicker by rememberSaveable { mutableStateOf(false) }
    val muscleSvg = rememberMuscleSvgDocument(targetMuscleView)

    LaunchedEffect(exerciseToEdit) {
        val exercise = exerciseToEdit ?: return@LaunchedEffect
        editingIndex = exercises.indexOf(exercise).takeIf { it >= 0 }
        equipmentType = exercise.equipmentType
        exerciseName = exercise.name
        selectedTargetMuscleIds.clear()
        selectedTargetMuscleIds.addAll(
            exercise.targetMuscleIds.ifEmpty { MuscleGroups.idsForCategories(exercise.category) }
        )
    }

    fun toggleTargetMuscle(id: String) {
        if (!selectedTargetMuscleIds.remove(id)) selectedTargetMuscleIds.add(id)
    }

    fun clearForm() {
        equipmentType = "DB"
        exerciseName = ""
        selectedTargetMuscleIds.clear()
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
        Text("TARGET REGIONS", style = MaterialTheme.typography.labelLarge)
        OutlinedButton(
            onClick = { showTargetMusclePicker = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                selectedTargetMuscleIds.mapNotNull(MuscleGroups::find)
                    .joinToString(" • ") { it.displayName }
                    .ifBlank { "SELECT TARGET MUSCLES" },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = targetMuscleView == MuscleView.FRONT, onClick = { targetMuscleView = MuscleView.FRONT }, label = { Text("FRONT") })
            FilterChip(selected = targetMuscleView == MuscleView.BACK, onClick = { targetMuscleView = MuscleView.BACK }, label = { Text("BACK") })
        }
        MuscleMap(
            view = targetMuscleView,
            document = muscleSvg.document,
            selectedMuscleIds = selectedTargetMuscleIds.toSet(),
            onMuscleSelected = ::toggleTargetMuscle,
            loadError = muscleSvg.errorMessage,
            modifier = Modifier.fillMaxWidth().height(170.dp)
        )
        Button(
            onClick = {
                if (exerciseName.isNotBlank()) {
                    val category = MuscleGroups.categoriesForIds(selectedTargetMuscleIds)
                        .joinToString(" • ").ifBlank { "Other" }
                    val updatedExercise = Exercise(
                        equipmentType = equipmentType,
                        name = exerciseName.trim(),
                        category = category,
                        targetMuscleIds = selectedTargetMuscleIds.toList()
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
                        selectedTargetMuscleIds.clear()
                        selectedTargetMuscleIds.addAll(
                            exercise.targetMuscleIds.ifEmpty { MuscleGroups.idsForCategories(exercise.category) }
                        )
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

    if (showTargetMusclePicker) {
        val muscleSvg = rememberMuscleSvgDocument(targetMuscleView)
        AlertDialog(
            onDismissRequest = { showTargetMusclePicker = false },
            containerColor = PaperLight,
            titleContentColor = Ink,
            textContentColor = Ink,
            tonalElevation = 0.dp,
            title = { Text("TARGET MUSCLES") },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth().heightIn(max = 560.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = targetMuscleView == MuscleView.FRONT,
                            onClick = { targetMuscleView = MuscleView.FRONT },
                            label = { Text("FRONT") }
                        )
                        FilterChip(
                            selected = targetMuscleView == MuscleView.BACK,
                            onClick = { targetMuscleView = MuscleView.BACK },
                            label = { Text("BACK") }
                        )
                    }
                    MuscleMap(
                        view = targetMuscleView,
                        document = muscleSvg.document,
                        selectedMuscleIds = selectedTargetMuscleIds.toSet(),
                        onMuscleSelected = ::toggleTargetMuscle,
                        loadError = muscleSvg.errorMessage,
                        modifier = Modifier.fillMaxWidth().height(240.dp)
                    )
                    if (selectedTargetMuscleIds.isNotEmpty()) {
                        Text(
                            "Selected: " + selectedTargetMuscleIds.mapNotNull(MuscleGroups::find)
                                .joinToString(" • ") { it.displayName },
                            fontWeight = FontWeight.Bold
                        )
                    }
                    MuscleGroups.forView(targetMuscleView).chunked(2).forEach { muscleRow ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            muscleRow.forEach { muscle ->
                                FilterChip(
                                    selected = muscle.id in selectedTargetMuscleIds,
                                    onClick = { toggleTargetMuscle(muscle.id) },
                                    label = { Text(muscle.displayName) }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { showTargetMusclePicker = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Ink)
                ) { Text("DONE") }
            }
        )
    }
}
