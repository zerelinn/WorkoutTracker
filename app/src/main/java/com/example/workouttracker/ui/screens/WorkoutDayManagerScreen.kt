package com.example.workouttracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.workouttracker.R
import com.example.workouttracker.data.WorkoutDay
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.Paper
import com.example.workouttracker.ui.theme.PaperLight

@Composable
fun WorkoutDayManagerScreen(
    days: MutableList<WorkoutDay>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var name by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var dayPendingDelete by remember { mutableStateOf<WorkoutDay?>(null) }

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
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 14.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(
                            modifier = Modifier.weight(1f).padding(vertical = 14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(day.name, style = MaterialTheme.typography.titleMedium)
                            if (day.description.isNotBlank()) {
                                Text(day.description, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                        IconButton(onClick = { dayPendingDelete = day }) {
                            Icon(
                                painter = painterResource(R.drawable.ic_trash),
                                contentDescription = "Delete ${day.name}",
                                tint = Color.Unspecified,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(PaperLight)
                                    .border(2.dp, Paper, RoundedCornerShape(6.dp))
                                    .padding(5.dp)
                                    .size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    dayPendingDelete?.let { day ->
        ConfirmDeleteDialog(
            itemName = "${day.name} plan",
            onConfirm = {
                days.remove(day)
                dayPendingDelete = null
            },
            onDismiss = { dayPendingDelete = null }
        )
    }
}
