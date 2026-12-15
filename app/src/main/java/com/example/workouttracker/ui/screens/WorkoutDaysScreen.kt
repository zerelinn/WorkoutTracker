package com.example.workouttracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.WorkoutDay

@Composable
fun WorkoutDaysScreen(
    days: List<WorkoutDay>,
    onDayClick: (WorkoutDay) -> Unit,
    onOpenManager: () -> Unit,
    onManageDays: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(days, key = { it.id }) { day ->
            WorkoutDayCard(day.name, day.description) { onDayClick(day) }
        }
        item {
            Button(onClick = onManageDays, modifier = Modifier.fillMaxWidth()) {
                Text("Antrenman günlerini düzenle")
            }
        }
        item {
        Button(onClick = onOpenManager, modifier = Modifier.fillMaxWidth()) { Text("Egzersiz yönetimi") }
        }
    }
}

@Composable
private fun WorkoutDayCard(title: String, description: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(description, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
