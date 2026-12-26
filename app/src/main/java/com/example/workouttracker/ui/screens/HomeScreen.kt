package com.example.workouttracker.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.workouttracker.R
import com.example.workouttracker.ui.theme.Ink
import com.example.workouttracker.ui.theme.Pistachio
import com.example.workouttracker.ui.theme.Sun

@Composable
fun HomeScreen(
    onOpenProfile: () -> Unit,
    onOpenFoodTracker: () -> Unit,
    onOpenActivity: () -> Unit,
    onOpenExercise: () -> Unit,
    onOpenCalendar: () -> Unit,
    onOpenArchive: () -> Unit,
    onOpenSettings: () -> Unit = {},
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
    Box(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
            AppNavigationTabs(
                onProfile = onOpenProfile,
                onFoodTracker = onOpenFoodTracker,
                onActivity = onOpenActivity,
                onExercise = onOpenExercise,
                onCalendar = onOpenCalendar,
                onArchive = onOpenArchive
            )
        }
        Box(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp).size(62.dp)
                .clickable(onClick = onOpenSettings),
        ) {
            Box(Modifier.size(58.dp).align(Alignment.BottomEnd).background(Ink))
            Box(
                modifier = Modifier.size(58.dp).align(Alignment.TopStart)
                    .background(Pistachio).border(3.dp, Ink),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_gear),
                    contentDescription = "Settings",
                    tint = Color.Unspecified,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}
