package com.palone.paloneapp.timetable.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DayPillSelector(
    selectedDay: String,
    modifier: Modifier = Modifier,
    onDaySelected: (String) -> Unit = {},
    days: List<String> = listOf("Pn", "Wt", "Śr", "Czw", "Pi"),
    showGroupFilterIndicator: Boolean = false,
    onGroupFilterClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .background(colors.primaryVariant)
                .padding(4.dp)
        ) {
            days.forEach { day ->
                val selected = day == selectedDay
                val background = animateColorAsState(
                    targetValue = if (selected) colors.surface else Color.Transparent,
                    animationSpec = tween(200)
                ).value
                val textColor = animateColorAsState(
                    targetValue = if (selected) colors.onBackground else colors.primary,
                    animationSpec = tween(200)
                ).value
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(38.dp)
                        .clip(RoundedCornerShape(50))
                        .background(background)
                        .clickable { onDaySelected(day) }
                ) {
                    Text(
                        text = day,
                        fontSize = 15.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor
                    )
                }
            }
        }

        if (showGroupFilterIndicator)
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(colors.primaryVariant)
                    .clickable { onGroupFilterClick() }
            ) {
                Icon(
                    imageVector = Icons.Default.FilterAlt,
                    contentDescription = null,
                    tint = colors.surface
                )
            }
    }
}