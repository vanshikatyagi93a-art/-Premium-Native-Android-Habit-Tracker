package com.aura.habittracker.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aura.habittracker.domain.model.DailyCompletionStat
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CalendarHeatmap(
    dailyStats: List<DailyCompletionStat>,
    onDateSelected: (String) -> Unit,
    selectedDate: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surface)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Consistency Matrix",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Less",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf(0.0f, 0.3f, 0.6f, 1.0f).forEach { intensity ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(getHeatmapColor(intensity))
                    )
                }
                Text(
                    text = "More",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Heatmap Grid (past 28/30 days)
        val statsMap = dailyStats.associateBy { it.date }
        val today = LocalDate.now()
        val days = (0..27).map { today.minusDays(it.toLong()) }.reversed()

        LazyVerticalGrid(
            columns = GridCells.Fixed(7),
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(days.size) { index ->
                val date = days[index]
                val dateStr = date.format(DateTimeFormatter.ISO_DATE)
                val stat = statsMap[dateStr]
                val rate = stat?.completionRate ?: 0f
                val isSelected = dateStr == selectedDate

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .aspectRatio(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            if (isSelected) MaterialTheme.colorScheme.primary else getHeatmapColor(rate)
                        )
                        .clickable { onDateSelected(dateStr) }
                ) {
                    Text(
                        text = date.dayOfMonth.toString(),
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected || rate > 0.5f) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun getHeatmapColor(rate: Float): Color {
    return when {
        rate == 0f -> Color(0xFFE2E8F0).copy(alpha = 0.4f)
        rate < 0.35f -> Color(0xFF818CF8).copy(alpha = 0.35f)
        rate < 0.75f -> Color(0xFF6366F1).copy(alpha = 0.7f)
        else -> Color(0xFF10B981)
    }
}
