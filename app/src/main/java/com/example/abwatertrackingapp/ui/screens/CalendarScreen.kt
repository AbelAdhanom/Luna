package com.example.abwatertrackingapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.abwatertrackingapp.data.local.model.DailyHydrationSummary
import com.example.abwatertrackingapp.ui.theme.getThemeColors
import com.example.abwatertrackingapp.ui.viewmodel.HistoryViewModel
import com.example.abwatertrackingapp.ui.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale

@Composable
fun CalendarScreen(
    modifier: Modifier = Modifier,
    historyViewModel: HistoryViewModel,
    mainViewModel: MainViewModel
) {
    val mainState by mainViewModel.uiState.collectAsState()
    val historyState by historyViewModel.uiState.collectAsState()
    val colors = getThemeColors(mainState.themeMode)

    val monthYearText = remember(historyState.currentYear, historyState.currentMonth) {
        val date = LocalDate.of(historyState.currentYear, historyState.currentMonth, 1)
        date.format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    }

    Box(modifier = modifier.fillMaxSize().background(colors.background)) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(modifier = Modifier.height(12.dp)) }

            // Month Header with Nav Arrows
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { historyViewModel.previousMonth() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Month", tint = colors.onPrimary)
                    }

                    Text(
                        text = monthYearText,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = colors.onPrimary
                    )

                    IconButton(onClick = { historyViewModel.nextMonth() }) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Month", tint = colors.onPrimary)
                    }
                }
            }

            // Days of Week Header
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                        Text(
                            text = day,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = colors.onPrimary.copy(alpha = 0.6f),
                            modifier = Modifier.width(36.dp),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            // Calendar Grid Items
            item {
                val startOfMonth = LocalDate.of(historyState.currentYear, historyState.currentMonth, 1)
                val dayOfWeekOffset = startOfMonth.dayOfWeek.value % 7 // Sunday = 0
                val daysInMonth = startOfMonth.lengthOfMonth()

                val totalGridCells = dayOfWeekOffset + daysInMonth

                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = colors.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        val rows = (totalGridCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                for (c in 0..6) {
                                    val cellIndex = r * 7 + c
                                    val dayNum = cellIndex - dayOfWeekOffset + 1

                                    if (cellIndex < dayOfWeekOffset || dayNum > daysInMonth) {
                                        Spacer(modifier = Modifier.size(38.dp))
                                    } else {
                                        val date = LocalDate.of(historyState.currentYear, historyState.currentMonth, dayNum)
                                        val summary = historyState.monthlySummaries[date.toString()]
                                        val isSelected = date == historyState.selectedDate

                                        CalendarDayCell(
                                            dayNumber = dayNum,
                                            summary = summary,
                                            isSelected = isSelected,
                                            colors = colors,
                                            onClick = { historyViewModel.selectDate(date) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Breakdown Header for Selected Date
            item {
                val dateFormatted = historyState.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"))
                Text(
                    text = "Logs for $dateFormatted",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimary,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp)
                )
            }

            if (historyState.selectedDateLogs.isEmpty()) {
                item {
                    Text(
                        text = "No water logs recorded for this day.",
                        fontSize = 14.sp,
                        color = colors.onPrimary.copy(alpha = 0.6f),
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            } else {
                items(historyState.selectedDateLogs, key = { it.id }) { log ->
                    WaterLogItemCard(
                        log = log,
                        colors = colors,
                        onDelete = { historyViewModel.deleteLog(log) }
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }
}

@Composable
fun CalendarDayCell(
    dayNumber: Int,
    summary: DailyHydrationSummary?,
    isSelected: Boolean,
    colors: com.example.abwatertrackingapp.ui.theme.ThemeColors,
    onClick: () -> Unit
) {
    val pct = summary?.percentage ?: 0
    val isMet = summary?.isGoalMet ?: false

    val cellBg = when {
        isSelected -> colors.primary
        isMet -> colors.waterDeep
        pct > 50 -> colors.secondary.copy(alpha = 0.6f)
        pct > 0 -> colors.tertiary.copy(alpha = 0.4f)
        else -> Color.Transparent
    }

    val textColor = when {
        isSelected || isMet -> Color.White
        pct > 50 -> colors.onPrimary
        else -> colors.onPrimary.copy(alpha = 0.8f)
    }

    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(cellBg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = dayNumber.toString(),
                fontSize = 13.sp,
                fontWeight = if (isSelected || isMet) FontWeight.Bold else FontWeight.Medium,
                color = textColor
            )
        }
    }
}
