package com.example.workouttracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.workouttracker.R
import com.example.workouttracker.ui.theme.AquaMint
import com.example.workouttracker.ui.theme.Lilac
import com.example.workouttracker.ui.theme.Mint
import com.example.workouttracker.ui.theme.Peach
import com.example.workouttracker.ui.theme.Pink
import com.example.workouttracker.ui.theme.Salmon
import com.example.workouttracker.ui.theme.Sky
import com.example.workouttracker.ui.theme.Sun

private data class HealthMetric(
    val title: String,
    val iconRes: Int,
    val color: Color
)

private val healthMetrics = listOf(
    HealthMetric("Steps", R.drawable.ic_footprints, Mint),
    HealthMetric("Calories burned", R.drawable.ic_fire, Peach),
    HealthMetric("Heart rate", R.drawable.ic_heartbeat, Pink),
    HealthMetric("Sleep", R.drawable.ic_moon_stars, Lilac),
    HealthMetric("Walking distance", R.drawable.ic_path, Sky),
    HealthMetric("Workout history", R.drawable.ic_activity_barbell, Sun),
    HealthMetric("Active time", R.drawable.ic_timer, AquaMint),
    HealthMetric("SpO2", R.drawable.ic_stethoscope, Salmon)
)

@Composable
fun HealthDashboardScreen(
    onBack: () -> Unit,
    onOpenMetric: (String) -> Unit,
    notificationsEnabled: Boolean = false,
    hasUnreadNotifications: Boolean = false,
    onSearch: () -> Unit = {},
    onNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val notificationIcon = when {
        !notificationsEnabled -> R.drawable.ic_bell_slash
        hasUnreadNotifications -> R.drawable.ic_bell_ringing
        else -> R.drawable.ic_bell
    }
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = "Back",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(21.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "ACTIVITY_", style = MaterialTheme.typography.headlineLarge)
                Text(text = "TODAY / HEALTH SUMMARY", style = MaterialTheme.typography.titleMedium)
            }
            IconButton(onClick = onSearch, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_search),
                    contentDescription = "Search",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(21.dp)
                )
            }
            IconButton(onClick = onNotifications, modifier = Modifier.size(36.dp)) {
                Icon(
                    painter = painterResource(notificationIcon),
                    contentDescription = "Notifications",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(21.dp)
                )
            }
        }
        Text(
            text = "HEALTH DATA",
            modifier = Modifier.padding(horizontal = 16.dp),
            style = MaterialTheme.typography.titleMedium
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(start = 16.dp, end = 20.dp, bottom = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(healthMetrics) { metric ->
                HealthMetricCard(metric = metric, onClick = { onOpenMetric(metric.title) })
            }
        }
    }
}

@Composable
private fun HealthMetricCard(metric: HealthMetric, onClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().aspectRatio(1f)) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 4.dp, top = 4.dp)
                .background(Color(0xFF171717))
        )
        Card(
            onClick = onClick,
            modifier = Modifier
                .fillMaxSize()
                .padding(end = 4.dp, bottom = 4.dp),
            colors = CardDefaults.cardColors(containerColor = metric.color),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(3.dp, Color(0xFF171717))
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    painter = painterResource(metric.iconRes),
                    contentDescription = null,
                    tint = Color.Unspecified
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(metric.title, style = MaterialTheme.typography.labelLarge)
                    Text("--", style = MaterialTheme.typography.headlineSmall)
                    Text("NO DATA AVAILABLE", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun HealthMetricDetailScreen(
    metricTitle: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(metricTitle.uppercase(), style = MaterialTheme.typography.headlineSmall)
        Text("No data available. This area will update when you connect a health data provider.")
        androidx.compose.material3.Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("BACK")
        }
    }
}
