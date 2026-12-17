package com.example.workouttracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.PlanExercise
import com.example.workouttracker.data.SetData

@Composable
fun ActiveWorkoutScreen(
    planName: String,
    exercises: MutableList<PlanExercise>,
    onFinish: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppScreenHeader(
            title = "WORKOUT_",
            subtitle = planName.uppercase(),
            onBack = onCancel
        )
        Text("Enter the actual result for each set.", style = MaterialTheme.typography.bodyMedium)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(exercises, key = { it.id }) { exercise ->
                ActiveExerciseCard(
                    exercise = exercise,
                    onUpdate = { updated ->
                        val index = exercises.indexOfFirst { it.id == updated.id }
                        if (index != -1) exercises[index] = updated
                    }
                )
            }
        }
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth()) {
            Text("FINISH WORKOUT")
        }
    }
}

@Composable
private fun ActiveExerciseCard(
    exercise: PlanExercise,
    onUpdate: (PlanExercise) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        border = BorderStroke(2.dp, Color(0xFF171717))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("${exercise.equipmentType} ${exercise.exerciseName}", style = MaterialTheme.typography.titleMedium)
            Text(exercise.category, style = MaterialTheme.typography.bodySmall)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                itemsIndexed(exercise.setData) { index, set ->
                    ActiveSetColumn(
                        setNumber = index + 1,
                        set = set,
                        onUpdate = { updatedSet ->
                            val updatedSets = exercise.setData.toMutableList()
                            updatedSets[index] = updatedSet
                            onUpdate(exercise.copy(setData = updatedSets))
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ActiveSetColumn(
    setNumber: Int,
    set: SetData,
    onUpdate: (SetData) -> Unit
) {
    Column(modifier = Modifier.width(150.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("SET $setNumber", style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(set.load, { onUpdate(set.copy(load = it)) }, label = { Text("Kg") })
        OutlinedTextField(set.reps, { onUpdate(set.copy(reps = it)) }, label = { Text("Reps") })
        OutlinedTextField(set.rir, { onUpdate(set.copy(rir = it)) }, label = { Text("RiR") })
    }
}
