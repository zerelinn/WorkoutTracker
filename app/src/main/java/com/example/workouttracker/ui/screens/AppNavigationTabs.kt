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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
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
import com.example.workouttracker.ui.theme.Sun
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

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
        BrutalIconTab(R.drawable.ic_profile, "Profile", Lilac, onProfile)
        BrutalIconTab(R.drawable.ic_food, "Food tracker", Peach, onFoodTracker)
        BrutalIconTab(R.drawable.ic_lightning, "Activity", Salmon, onActivity)
        BrutalIconTab(R.drawable.ic_barbell, "Exercise", AquaMint, onExercise)
        BrutalIconTab(R.drawable.ic_calendar, "Calendar", MistBlue, onCalendar)
        BrutalIconTab(R.drawable.ic_archive_bold, "Archive", Sun, onArchive)
    }
}

@Composable
private fun BrutalIconTab(
    iconRes: Int,
    description: String,
    background: Color,
    onClick: () -> Unit
) {
    val interactionSource = androidx.compose.runtime.remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    var isOpening by androidx.compose.runtime.remember { mutableStateOf(false) }
    val pressOffset by animateDpAsState(
        targetValue = if (isPressed || isOpening) 4.dp else 0.dp,
        animationSpec = tween(durationMillis = 90),
        label = "tabPressOffset"
    )
    val scope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .size(58.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    scope.launch {
                        isOpening = true
                        delay(90)
                        onClick()
                    }
                }
            )
    ) {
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
                .border(3.dp, Color(0xFF171717))
                .graphicsLayer { translationY = pressOffset.toPx() },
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
