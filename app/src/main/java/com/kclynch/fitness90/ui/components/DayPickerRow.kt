package com.kclynch.fitness90.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.ui.home.DayProgress
import com.kclynch.fitness90.ui.theme.BrandTeal

private val PastDayColor = Color(0xFF9CA3AF)
private val FutureDayBackground = Color(0xFFE5E7EB)
private val FutureDayContent = Color(0xFF9CA3AF)

/**
 * Three-tier coloring matching the designs: past days are solid gray,
 * today is always teal (the fixed brand color, not the active tab's own
 * accent — the mockups show today's ring as teal on every tab), future
 * days are a lighter gray. An explicitly tapped day that isn't today is an
 * app-specific addition beyond the static mockup, shown filled with the
 * tab's own accent so it's visually distinct from just "today".
 */
@Composable
fun DayPickerRow(
    totalDays: Int,
    selectedDay: Int,
    todayDayNumber: Int,
    dayProgress: Map<Int, DayProgress>,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(selectedDay) {
        listState.animateScrollToItem((selectedDay - 3).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(horizontal = 4.dp)
    ) {
        items((1..totalDays).toList()) { day ->
            val progress = dayProgress[day]
            val isSelected = day == selectedDay
            val isToday = day == todayDayNumber
            val isPast = day < todayDayNumber

            val isComplete = progress != null && progress.total > 0 && progress.completed >= progress.total
            val isPartial = !isPast && progress != null && progress.completed > 0 && !isComplete
            val isSelectedNotToday = isSelected && !isToday

            val backgroundColor = when {
                isToday && isSelected -> BrandTeal
                isSelectedNotToday -> MaterialTheme.colorScheme.primary
                isPast -> PastDayColor
                isToday -> Color.White
                else -> FutureDayBackground
            }
            val contentColor = when {
                isToday && isSelected -> Color.White
                isSelectedNotToday -> MaterialTheme.colorScheme.onPrimary
                isPast -> Color.White
                isToday -> BrandTeal
                else -> FutureDayContent
            }
            val borderWidth = if (isToday && !isSelected) 2.dp else 0.dp

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .background(backgroundColor, CircleShape)
                    .border(width = borderWidth, color = BrandTeal, shape = CircleShape)
                    .clickable { onDaySelected(day) }
            ) {
                Text(
                    text = day.toString(),
                    color = contentColor,
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (isPartial) {
                    Box(
                        modifier = Modifier
                            .padding(top = 34.dp)
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.tertiary, CircleShape)
                    )
                }
            }
        }
    }
}
