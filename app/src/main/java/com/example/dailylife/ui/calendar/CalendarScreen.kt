package com.example.dailylife.ui.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dailylife.data.db.entity.TaskEntity
import com.example.dailylife.ui.components.EmptyState
import com.example.dailylife.util.DateUtils
import com.example.dailylife.util.isWideLayout

@Composable
fun CalendarScreen(
    viewModel: CalendarViewModel,
    onTaskClick: (Long) -> Unit,
) {
    val selectedDate by viewModel.selectedDate.collectAsState()
    val monthGridDays by viewModel.monthGridDays.collectAsState()
    val tasksForDate by viewModel.tasksForSelectedDate.collectAsState()
    val datesWithTasks by viewModel.datesWithTasks.collectAsState()
    val currentMonth by viewModel.currentMonth.collectAsState()
    val year = DateUtils.getYear(currentMonth)
    val month = DateUtils.getMonth(currentMonth)
    val wideLayout = isWideLayout()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(top = 10.dp),
    ) { padding ->
        if (wideLayout) {
            // Tablet: side-by-side layout
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .navigationBarsPadding(),
            ) {
                // Calendar grid — left half
                Column(
                    modifier = Modifier
                        .weight(0.55f)
                        .fillMaxHeight()
                        .padding(start = 16.dp, end = 8.dp),
                ) {
                    CalendarGrid(
                        year = year,
                        month = month,
                        monthGridDays = monthGridDays,
                        selectedDate = selectedDate,
                        datesWithTasks = datesWithTasks,
                        onSelectDate = { viewModel.selectDate(it) },
                        onNavigateMonth = { viewModel.navigateMonth(it) },
                    )
                }

                // Divider
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                )

                // Task list — right half
                Column(
                    modifier = Modifier
                        .weight(0.45f)
                        .fillMaxHeight()
                        .padding(start = 8.dp, end = 16.dp),
                ) {
                    Text(
                        text = "${DateUtils.formatDate(selectedDate)} ${DateUtils.formatWeekday(selectedDate)}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    if (tasksForDate.isEmpty()) {
                        EmptyState(
                            icon = Icons.Outlined.EventNote,
                            message = "当天没有待办事项",
                            modifier = Modifier.weight(1f),
                        )
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            items(tasksForDate, key = { it.id }) { task ->
                                CalendarTaskCard(task = task, onClick = { onTaskClick(task.id) })
                            }
                        }
                    }
                }
            }
        } else {
            // Phone: stacked layout
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .navigationBarsPadding(),
            ) {
                // Calendar Header
                item {
                    CalendarGrid(
                        year = year,
                        month = month,
                        monthGridDays = monthGridDays,
                        selectedDate = selectedDate,
                        datesWithTasks = datesWithTasks,
                        onSelectDate = { viewModel.selectDate(it) },
                        onNavigateMonth = { viewModel.navigateMonth(it) },
                    )
                }

                // Selected date header
                item {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "${DateUtils.formatDate(selectedDate)} ${DateUtils.formatWeekday(selectedDate)}",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 16.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                // Tasks for selected date
                if (tasksForDate.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            EmptyState(
                                icon = Icons.Outlined.EventNote,
                                message = "当天没有待办事项",
                            )
                        }
                    }
                } else {
                    items(tasksForDate, key = { it.id }) { task ->
                        CalendarTaskCard(task = task, onClick = { onTaskClick(task.id) })
                    }
                }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

/** Extracted calendar grid component, reused in both phone and tablet layouts. */
@Composable
private fun CalendarGrid(
    year: Int,
    month: Int,
    monthGridDays: List<Long>,
    selectedDate: Long,
    datesWithTasks: List<Long>,
    onSelectDate: (Long) -> Unit,
    onNavigateMonth: (Int) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 12.dp, vertical = 8.dp),
    ) {
        // Month navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = { onNavigateMonth(-1) }) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "上月",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                text = DateUtils.formatMonth(year, month),
                style = MaterialTheme.typography.titleLarge,
            )
            IconButton(onClick = { onNavigateMonth(1) }) {
                Icon(
                    Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "下月",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // Weekday headers
        val weekDays = listOf("日", "一", "二", "三", "四", "五", "六")
        Row(modifier = Modifier.fillMaxWidth()) {
            weekDays.forEach { day ->
                Text(
                    text = day,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Spacer(modifier = Modifier.height(2.dp))

        // Calendar grid
        val rows = monthGridDays.chunked(7)
        rows.forEach { week ->
            Row(modifier = Modifier.fillMaxWidth()) {
                week.forEach { day ->
                    val isCurrentMonth = DateUtils.getMonth(day) == month
                    val isSelected = day == selectedDate
                    val isToday = DateUtils.isToday(day)
                    val hasTask = datesWithTasks.contains(day)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                            .padding(1.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isSelected -> MaterialTheme.colorScheme.onSurface
                                    isToday -> MaterialTheme.colorScheme.surfaceVariant
                                    else -> MaterialTheme.colorScheme.surface
                                }
                            )
                            .clickable { onSelectDate(day) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = DateUtils.getDay(day).toString(),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = when {
                                        isSelected -> MaterialTheme.colorScheme.surface
                                        isCurrentMonth -> MaterialTheme.colorScheme.onSurface
                                        else -> MaterialTheme.colorScheme.outline
                                    },
                                    fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
                                ),
                            )
                            if (hasTask) {
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.surface
                                            else MaterialTheme.colorScheme.onSurface
                                        ),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarTaskCard(
    task: TaskEntity,
    onClick: () -> Unit,
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (task.dueTime != null) {
                    Text(
                        text = DateUtils.formatTime(task.dueTime),
                        style = MaterialTheme.typography.labelSmall,
                    )
                }
            }
            if (task.isCompleted) {
                Text(
                    text = "✓",
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
