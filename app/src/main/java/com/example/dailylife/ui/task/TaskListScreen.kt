package com.example.dailylife.ui.task

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dailylife.data.db.entity.TaskEntity
import com.example.dailylife.ui.components.ConfirmDialog
import com.example.dailylife.ui.components.EmptyState
import com.example.dailylife.ui.components.SimpleTopBar
import com.example.dailylife.ui.theme.PriorityHigh
import com.example.dailylife.ui.theme.PriorityLow
import com.example.dailylife.ui.theme.PriorityMedium
import com.example.dailylife.util.DateUtils

/** Filter modes for task list. 0=all, 1=active, 2=completed */
private const val FILTER_ALL = 0
private const val FILTER_ACTIVE = 1
private const val FILTER_COMPLETED = 2

/** Overdue accent color (red) — shared by priority-high indicator bar and overdue date text. */
private val OverdueRed = Color(0xFFD32F2F)

// ── Date-based grouping ─────────────────────────────────────

private enum class TaskGroup { OVERDUE, TODAY, TOMORROW, THIS_WEEK, LATER, COMPLETED }

private data class TaskSection(
    val group: TaskGroup,
    val title: String,
    val tasks: List<TaskEntity>,
)

/**
 * Group already-filtered tasks into date-based sections.
 * Within each section tasks are sorted by priority (high → low).
 */
private fun groupTasks(tasks: List<TaskEntity>): List<TaskSection> {
    val today = DateUtils.todayEpochDay()
    val weekEnd = DateUtils.getWeekStart(today) + 7 * 24 * 60 * 60 * 1000L
    val dayMs = 24 * 60 * 60 * 1000L

    val grouped = tasks.groupBy { task ->
        when {
            task.isCompleted -> TaskGroup.COMPLETED
            task.dueDate < today -> TaskGroup.OVERDUE
            task.dueDate == today -> TaskGroup.TODAY
            task.dueDate == today + dayMs -> TaskGroup.TOMORROW
            task.dueDate < weekEnd -> TaskGroup.THIS_WEEK
            else -> TaskGroup.LATER
        }
    }

    val order = listOf(
        TaskGroup.OVERDUE, TaskGroup.TODAY, TaskGroup.TOMORROW,
        TaskGroup.THIS_WEEK, TaskGroup.LATER, TaskGroup.COMPLETED,
    )
    val titles = mapOf(
        TaskGroup.OVERDUE to "已逾期",
        TaskGroup.TODAY to "今天",
        TaskGroup.TOMORROW to "明天",
        TaskGroup.THIS_WEEK to "本周",
        TaskGroup.LATER to "以后",
        TaskGroup.COMPLETED to "已完成",
    )

    return order.mapNotNull { group ->
        val list = grouped[group]?.sortedByDescending { it.priority } ?: emptyList()
        if (list.isEmpty()) null
        else TaskSection(group, titles[group]!!, list)
    }
}

// ── Main Screen ────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    tasks: List<TaskEntity>,
    onToggleComplete: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onAddClick: () -> Unit,
    onTaskClick: (Long) -> Unit,
) {
    // ── Search & filter state ─────────────────────────────
    var rawQuery by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableIntStateOf(FILTER_ALL) }

    // Simple debounce: delay applying search to avoid jank on fast typing
    androidx.compose.runtime.LaunchedEffect(rawQuery) {
        kotlinx.coroutines.delay(200)
        searchQuery = rawQuery
    }

    val filteredTasks = remember(tasks, searchQuery, filterMode) {
        tasks.filter { task ->
            val matchesFilter = when (filterMode) {
                FILTER_ACTIVE -> !task.isCompleted
                FILTER_COMPLETED -> task.isCompleted
                else -> true
            }
            val matchesSearch = searchQuery.isBlank() ||
                task.title.contains(searchQuery, ignoreCase = true) ||
                task.description.contains(searchQuery, ignoreCase = true)
            matchesFilter && matchesSearch
        }
    }

    // ── Group into date-based sections ────────────────────
    val sections = remember(filteredTasks) { groupTasks(filteredTasks) }

    // Completed section collapsed by default; auto-expand when viewing "已完成" filter
    var completedExpanded by remember(filterMode) {
        mutableStateOf(filterMode == FILTER_COMPLETED)
    }

    Scaffold(
        topBar = { SimpleTopBar(title = "待办事项") },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = Color(0xFF1A1A1A),
                contentColor = Color.White,
                modifier = Modifier.navigationBarsPadding(),
            ) { Icon(Icons.Filled.Add, contentDescription = "添加") }
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // ── Search bar ────────────────────────────────
            OutlinedTextField(
                value = rawQuery,
                onValueChange = { rawQuery = it },
                placeholder = { Text("搜索待办…", color = MaterialTheme.colorScheme.onSurfaceVariant) },
                leadingIcon = {
                    Icon(Icons.Filled.Search, "搜索", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                },
                trailingIcon = {
                    if (rawQuery.isNotEmpty()) {
                        IconButton(onClick = { rawQuery = "" }) {
                            Icon(Icons.Filled.Close, "清除", tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = MaterialTheme.shapes.medium,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                ),
            )

            // ── Filter chips ──────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                val filters = listOf(
                    FILTER_ALL to "全部",
                    FILTER_ACTIVE to "未完成",
                    FILTER_COMPLETED to "已完成",
                )
                filters.forEach { (mode, label) ->
                    FilterChip(
                        selected = filterMode == mode,
                        onClick = { filterMode = mode },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                            selectedLabelColor = MaterialTheme.colorScheme.surface,
                        ),
                    )
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${filteredTasks.size} 项",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Spacer(Modifier.height(8.dp))

            // ── Task list with sections ───────────────────
            if (sections.isEmpty()) {
                EmptyState(
                    icon = Icons.Outlined.Circle,
                    message = if (rawQuery.isNotBlank()) "没有匹配的待办事项" else "暂无待办事项\n点击下方按钮添加",
                    modifier = Modifier.weight(1f),
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 80.dp),
                ) {
                    sections.forEach { section ->
                        val isCompletedSection = section.group == TaskGroup.COMPLETED
                        val expanded = !isCompletedSection || completedExpanded

                        item(key = "hdr_${section.group.name}") {
                            SectionHeader(
                                section = section,
                                expanded = expanded,
                                onToggle = if (isCompletedSection)
                                    ({ completedExpanded = !completedExpanded }) else null,
                            )
                        }

                        if (expanded) {
                            items(
                                section.tasks,
                                key = { it.id },
                            ) { task ->
                                val isOverdue = !task.isCompleted &&
                                    task.dueDate < DateUtils.todayEpochDay()

                                SwipeableTaskCard(
                                    task = task,
                                    isOverdue = isOverdue,
                                    onToggleComplete = { onToggleComplete(task.id) },
                                    onDelete = { onDelete(task.id) },
                                    onClick = { onTaskClick(task.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ── Section Header ──────────────────────────────────────────

@Composable
private fun SectionHeader(
    section: TaskSection,
    expanded: Boolean,
    onToggle: (() -> Unit)?,
) {
    val isOverdue = section.group == TaskGroup.OVERDUE
    val headerColor = if (isOverdue) OverdueRed else MaterialTheme.colorScheme.onSurface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (onToggle != null) Modifier.clickable { onToggle() }
                else Modifier
            )
            .background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = section.title,
            style = MaterialTheme.typography.titleSmall,
            color = headerColor,
            fontWeight = FontWeight.Bold,
        )
        Spacer(Modifier.width(6.dp))
        Text(
            "${section.tasks.size}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (onToggle != null) {
            Spacer(Modifier.weight(1f))
            Text(
                if (expanded) "▴" else "▸",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ── Swipeable Task Card (phone-style, with swipe-to-complete) ─

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun SwipeableTaskCard(
    task: TaskEntity,
    isOverdue: Boolean,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
    onClick: () -> Unit,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value == SwipeToDismissBoxValue.StartToEnd) {
                onToggleComplete()
                false // stay in place — we toggle state, not dismiss the card
            } else false
        }
    )

    SwipeToDismissBox(
        state = dismissState,
        enableDismissFromStartToEnd = true,
        enableDismissFromEndToStart = false,
        backgroundContent = {
            val shape = MaterialTheme.shapes.medium
            Box(
                Modifier.width(80.dp).fillMaxHeight().clip(shape)
                    .background(Color(0xFF4CAF50)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Filled.Check, "完成", tint = Color.White, modifier = Modifier.size(28.dp))
            }
            Spacer(Modifier.weight(1f))
        },
        content = {
            // Background layer prevents the green swipe indicator from
            // showing through the horizontal padding of the task card.
            Box(Modifier.background(MaterialTheme.colorScheme.background)) {
                TaskCardContent(
                    task = task,
                    isOverdue = isOverdue,
                    onToggleComplete = onToggleComplete,
                    onClick = onClick,
                    onLongClick = { showDeleteDialog = true },
                )
            }
        },
    )

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "删除待办",
            message = "确定要删除「${task.title}」吗？此操作不可撤销。",
            confirmText = "删除",
            onConfirm = { onDelete(); showDeleteDialog = false },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

// ── Task Card Content ──────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskCardContent(
    task: TaskEntity,
    isOverdue: Boolean,
    onToggleComplete: () -> Unit,
    onClick: () -> Unit,
    onLongClick: (() -> Unit)?,
) {
    val priorityColor = when (task.priority) {
        2 -> PriorityHigh
        1 -> PriorityMedium
        else -> PriorityLow
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .then(
                if (onLongClick != null) Modifier.combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ) else Modifier.clickable(onClick = onClick)
            ),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Priority color bar
            Box(
                Modifier
                    .size(4.dp, 40.dp)
                    .background(priorityColor, MaterialTheme.shapes.small)
            )
            Spacer(Modifier.width(12.dp))

            // Complete toggle icon
            Icon(
                imageVector = if (task.isCompleted) Icons.Filled.CheckCircle
                else Icons.Outlined.Circle,
                contentDescription = if (task.isCompleted) "已完成" else "未完成",
                modifier = Modifier.size(28.dp).clickable { onToggleComplete() },
                tint = if (task.isCompleted) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.outline,
            )
            Spacer(Modifier.width(12.dp))

            // Title + description
            Column(Modifier.weight(1f)) {
                Text(
                    task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough
                    else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (task.description.isNotBlank()) {
                    Text(
                        task.description,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        DateUtils.formatDate(task.dueDate),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isOverdue) OverdueRed
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (task.dueTime != null) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            DateUtils.formatTime(task.dueTime),
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isOverdue) OverdueRed
                            else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }
    }
}
