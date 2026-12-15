package com.example.workouttracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.Exercise

private val equipmentTypes = listOf("DB", "BB", "ZB", "Machine")

@Composable
fun ExerciseManagerScreen(
    exercises: MutableList<Exercise>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var equipmentType by rememberSaveable { mutableStateOf("DB") }
    var exerciseName by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("") }
    var editingIndex by rememberSaveable { mutableStateOf<Int?>(null) }

    fun clearForm() {
        equipmentType = "DB"
        exerciseName = ""
        category = ""
        editingIndex = null
    }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (editingIndex == null) "Yeni egzersiz" else "Egzersizi düzenle",
            style = MaterialTheme.typography.titleMedium
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
            label = { Text("Egzersiz adı (örn. Chest Press)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = category,
            onValueChange = { category = it },
            label = { Text("Bölge (örn. Göğüs)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (exerciseName.isNotBlank()) {
                    val updatedExercise = Exercise(
                        equipmentType = equipmentType,
                        name = exerciseName.trim(),
                        category = category.trim().ifBlank { "Diğer" }
                    )
                    val index = editingIndex
                    if (index == null) exercises.add(updatedExercise) else exercises[index] = updatedExercise
                    clearForm()
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (editingIndex == null) "+ Egzersiz ekle" else "Değişiklikleri kaydet")
        }
        if (editingIndex != null) {
            TextButton(onClick = ::clearForm) { Text("Düzenlemeyi iptal et") }
        }

        Text("Egzersiz kütüphanesi", style = MaterialTheme.typography.titleMedium)
        LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(exercises) { index, exercise ->
                Card(
                    onClick = {
                        equipmentType = exercise.equipmentType
                        exerciseName = exercise.name
                        category = exercise.category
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
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) { Text("Geri dön") }
    }
}
