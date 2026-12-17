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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.workouttracker.data.WorkoutDay

@Composable
fun WorkoutDayManagerScreen(
    days: MutableList<WorkoutDay>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AppScreenHeader(
            title = "PLANS_",
            subtitle = "CREATE & MANAGE WORKOUT PLANS",
            onBack = onBack
        )
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Plan name (e.g. Push)") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                if (name.isNotBlank()) {
                    days.add(
                        WorkoutDay(
                            id = System.currentTimeMillis(),
                            name = name.trim(),
                            description = description.trim()
                        )
                    )
                    name = ""
                    description = ""
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("+ ADD WORKOUT PLAN")
        }

        Text("SAVED PLANS", style = MaterialTheme.typography.titleMedium)
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(days, key = { it.id }) { day ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(day.name, style = MaterialTheme.typography.titleMedium)
                        if (day.description.isNotBlank()) {
                            Text(day.description, style = MaterialTheme.typography.bodyMedium)
                        }
                        Button(onClick = { days.remove(day) }) {
                            Text("DELETE")
                        }
                    }
                }
            }
        }
    }
}
