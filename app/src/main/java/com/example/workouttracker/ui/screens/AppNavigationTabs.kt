package com.example.workouttracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Icon
import com.example.workouttracker.R
import com.example.workouttracker.ui.theme.AquaMint
import com.example.workouttracker.ui.theme.Lilac
import com.example.workouttracker.ui.theme.MistBlue
import com.example.workouttracker.ui.theme.Peach
import com.example.workouttracker.ui.theme.Pistachio
import com.example.workouttracker.ui.theme.Salmon

@Composable
fun AppNavigationTabs(
    onProfile: () -> Unit,
    onFoodTracker: () -> Unit,
    onActivity: () -> Unit,
    onExercise: () -> Unit,
    onCalendar: () -> Unit,
    onArchive: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        BrutalIconTab(R.drawable.ic_profile, "Profil", Lilac, onProfile)
        BrutalIconTab(R.drawable.ic_food, "Yemek takipçisi", Peach, onFoodTracker)
        BrutalIconTab(R.drawable.ic_lightning, "Aktivite", Salmon, onActivity)
        BrutalIconTab(R.drawable.ic_barbell, "Egzersiz", AquaMint, onExercise)
        BrutalIconTab(R.drawable.ic_calendar, "Takvim", MistBlue, onCalendar)
        BrutalIconTab(R.drawable.ic_archive, "Arşiv", Pistachio, onArchive)
    }
}

@Composable
private fun BrutalIconTab(
    iconRes: Int,
    description: String,
    background: Color,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.size(58.dp).clickable(onClick = onClick)) {
        Box(
            modifier = Modifier
                .size(54.dp)
                .align(Alignment.BottomEnd)
                .background(Color(0xFF171717))
        )
        Box(
            modifier = Modifier
                .size(54.dp)
                .align(Alignment.TopStart)
                .background(background)
                .border(3.dp, Color(0xFF171717)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = description,
                tint = Color.Unspecified,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}
