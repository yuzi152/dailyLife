package com.example.dailylife.ui.plan

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.dailylife.data.db.entity.TimePlanEntity
import com.example.dailylife.ui.components.ConfirmDialog
import com.example.dailylife.ui.components.EmptyState
import com.example.dailylife.util.DateUtils
import com.example.dailylife.util.isWideLayout
import java.util.Calendar

private val HOUR_HEIGHT = 60.dp
private const val COLLAPSE_HOUR = 8

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanScreen(
    viewModel: PlanViewModel,
    onAddClick: () -> Unit,
    onPlanClick: (Long) -> Unit,
    onDelete: (Long) -> Unit,
) {
    val context = LocalContext.current
    val mode by viewModel.mode.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()
    val plansForDate by viewModel.plansForDate.collectAsState()
    val weekDays by viewModel.weekDays.collectAsState()
    val plansForWeek by viewModel.plansForWeek.collectAsState()
    var showImportDialog by remember { mutableStateOf(false) }
    var showOverflowMenu by remember { mutableStateOf(false) }
    var showQuickCreateSheet by remember { mutableStateOf(false) }
    var batchDeleteMode by remember { mutableStateOf(false) }
    var selectedPlanIds by remember { mutableStateOf(setOf<Long>()) }
    var showBatchDeleteConfirm by remember { mutableStateOf(false) }
    var copyTargetPlan by remember { mutableStateOf<TimePlanEntity?>(null) }
    var showCopyDateDialog by remember { mutableStateOf(false) }
    var batchCopyTargetPlan by remember { mutableStateOf<TimePlanEntity?>(null) }
    var showBatchCopyDialog by remember { mutableStateOf(false) }
    val wideLayout = isWideLayout()

    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri -> uri?.let { viewModel.importFromFile(it) { count ->
        Toast.makeText(context, "已导入 $count 条日程", Toast.LENGTH_SHORT).show() } }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportToFile(it) {
        Toast.makeText(context, "导出成功", Toast.LENGTH_SHORT).show() } }
    }
    val templateLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> uri?.let { viewModel.exportTemplateToFile(it) {
        Toast.makeText(context, "模板已导出", Toast.LENGTH_SHORT).show() } }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(top = 10.dp),
        ) { padding ->
            Column(modifier = Modifier.fillMaxSize().padding(padding)) {
                PlanTopBar(
                    mode = mode, selectedDate = selectedDate,
                    onToggleMode = { viewModel.toggleMode() },
                    onNavigateDay = { viewModel.navigateDay(it) },
                    onNavigateWeek = { viewModel.navigateWeek(it) },
                    onGoToToday = { viewModel.goToToday() },
                    onImportPreviousWeek = { showImportDialog = true },
                    onImportJson = { importLauncher.launch(arrayOf("application/json")) },
                    onExportJson = { exportLauncher.launch("weekly_plans.json") },
                    onExportTemplate = { templateLauncher.launch("weekly_template.json") },
                    showOverflowMenu = showOverflowMenu,
                    onToggleOverflowMenu = { showOverflowMenu = !showOverflowMenu },
                    onBatchDelete = {
                        batchDeleteMode = true
                        selectedPlanIds = emptySet()
                    },
                )
                when (mode) {
                    PlanViewModel.Mode.DAY -> DayView(
                        plans = plansForDate, onPlanClick = onPlanClick,
                        onDelete = onDelete,
                        onCopyRequest = { plan ->
                            copyTargetPlan = plan
                            showCopyDateDialog = true
                        },
                        onBatchCopyRequest = { plan ->
                            batchCopyTargetPlan = plan
                            showBatchCopyDialog = true
                        },
                        wideLayout = wideLayout,
                        batchDeleteMode = batchDeleteMode,
                        selectedIds = selectedPlanIds,
                        onToggleSelection = { id ->
                            selectedPlanIds = if (id in selectedPlanIds) selectedPlanIds - id
                            else selectedPlanIds + id
                        },
                    )
                    PlanViewModel.Mode.WEEK -> WeekView(
                        weekDays = weekDays, plans = plansForWeek,
                        onPlanClick = onPlanClick, onDelete = onDelete,
                        onCopyRequest = { plan ->
                            copyTargetPlan = plan
                            showCopyDateDialog = true
                        },
                        onBatchCopyRequest = { plan ->
                            batchCopyTargetPlan = plan
                            showBatchCopyDialog = true
                        },
                        onNavigateWeek = { viewModel.navigateWeek(it) },
                        onSlotClick = { day, hour ->
                            viewModel.setQuickCreate(day, hour)
                            onAddClick()
                        },
                        batchDeleteMode = batchDeleteMode,
                        selectedIds = selectedPlanIds,
                        onToggleSelection = { id ->
                            selectedPlanIds = if (id in selectedPlanIds) selectedPlanIds - id
                            else selectedPlanIds + id
                        },
                    )
                }
            }
        }

        // Right-edge floating side button (hidden in batch mode)
        if (!batchDeleteMode) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(36.dp)
                    .height(100.dp)
                    .clip(RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp))
                    .background(Color(0xFF1A1A1A))
                .clickable { showQuickCreateSheet = true },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Icon(
                    Icons.Filled.Add,
                    contentDescription = "快速新建",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.height(2.dp))
                Text("新", style = MaterialTheme.typography.labelSmall, color = Color.White)
                Text("建", style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
        } // close if (!batchDeleteMode)

    // Batch delete bottom bar
    if (batchDeleteMode) {
        val allIds = when (mode) {
            PlanViewModel.Mode.DAY -> plansForDate.map { it.id }.toSet()
            PlanViewModel.Mode.WEEK -> plansForWeek.map { it.id }.toSet()
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = {
                    batchDeleteMode = false
                    selectedPlanIds = emptySet()
                }) { Text("取消") }
                TextButton(onClick = {
                    selectedPlanIds = if (selectedPlanIds.size == allIds.size) emptySet() else allIds
                }) {
                    Text(if (selectedPlanIds.size == allIds.size) "取消全选" else "全选")
                }
                Button(
                    onClick = { showBatchDeleteConfirm = true },
                    enabled = selectedPlanIds.isNotEmpty(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    ),
                ) {
                    Text("删除(${selectedPlanIds.size})", color = Color.White)
                }
            }
        }
    }
    } // close outer Box

    if (showBatchDeleteConfirm) {
        ConfirmDialog(
            title = "批量删除",
            message = "确定要删除选中的 ${selectedPlanIds.size} 条规划吗？此操作不可撤销。",
            confirmText = "删除",
            onConfirm = {
                viewModel.deletePlans(selectedPlanIds.toList())
                selectedPlanIds = emptySet()
                batchDeleteMode = false
                showBatchDeleteConfirm = false
            },
            onDismiss = { showBatchDeleteConfirm = false },
        )
    }

    if (showImportDialog) {
        com.example.dailylife.ui.components.ConfirmDialog(
            title = "导入上周日程", message = "将上周的日程安排复制到本周，继续？",
            confirmText = "导入", dismissText = "取消",
            onConfirm = { viewModel.importPreviousWeek(); showImportDialog = false },
            onDismiss = { showImportDialog = false },
        )
    }

    if (showQuickCreateSheet) {
        QuickCreateSheet(
            initialDate = selectedDate,
            onDismiss = { showQuickCreateSheet = false },
            onSave = { plan ->
                viewModel.savePlan(plan)
                showQuickCreateSheet = false
            },
            onFullEdit = {
                showQuickCreateSheet = false
                onAddClick()
            },
        )
    }

    // Copy-to-date dialog — collapsed date, expands on tap, auto-copies on selection
    if (showCopyDateDialog) {
        key(showCopyDateDialog) {
            val initialDate = copyTargetPlan?.planDate?.plus(86_400_000L) ?: DateUtils.todayEpochDay()
            val datePickerState = rememberDatePickerState(
                initialSelectedDateMillis = initialDate,
                selectableDates = object : androidx.compose.material3.SelectableDates {
                    override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                        return DateUtils.toLocalEpochDay(utcTimeMillis) >= DateUtils.todayEpochDay()
                    }
                    override fun isSelectableYear(year: Int): Boolean = year >= DateUtils.getYear(DateUtils.todayEpochDay())
                },
            )
            var showPicker by remember { mutableStateOf(false) }

            // Auto-close as soon as the user taps a date in the picker
            if (showPicker) {
                LaunchedEffect(datePickerState.selectedDateMillis) {
                    val selected = datePickerState.selectedDateMillis
                    if (selected != null && selected != initialDate) {
                        copyTargetPlan?.let { plan ->
                            viewModel.copyPlanToDate(plan, DateUtils.toLocalEpochDay(selected))
                        }
                        showCopyDateDialog = false
                        copyTargetPlan = null
                    }
                }
            }

            AlertDialog(
                onDismissRequest = { showCopyDateDialog = false; copyTargetPlan = null },
                title = {
                    Text("复制「${copyTargetPlan?.title ?: ""}」到")
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        if (showPicker) {
                            DatePicker(state = datePickerState)
                        } else {
                            // Collapsed state — clickable date display
                            TextButton(onClick = { showPicker = true }) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        DateUtils.formatDate(datePickerState.selectedDateMillis ?: initialDate),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        DateUtils.formatWeekday(datePickerState.selectedDateMillis ?: initialDate),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        "点击选择日期",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { targetDate ->
                            copyTargetPlan?.let { plan ->
                                viewModel.copyPlanToDate(plan, DateUtils.toLocalEpochDay(targetDate))
                            }
                        }
                        showCopyDateDialog = false
                        copyTargetPlan = null
                    }) { Text("复制", color = MaterialTheme.colorScheme.onSurface) }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showCopyDateDialog = false
                        copyTargetPlan = null
                    }) { Text("取消", color = MaterialTheme.colorScheme.onSurface) }
                },
            )
        }
    }

    // Batch-copy dialog — pick start/end date range
    if (showBatchCopyDialog) {
        key(showBatchCopyDialog) {
            val plan = batchCopyTargetPlan
            val nextDay = (plan?.planDate ?: DateUtils.todayEpochDay()) + 86_400_000L
            var startDate by remember { mutableLongStateOf(nextDay) }
            var endDate by remember { mutableLongStateOf(nextDay) }
            var showStartPicker by remember { mutableStateOf(false) }
            var showEndPicker by remember { mutableStateOf(false) }

            val dayCount = ((endDate - startDate) / 86_400_000L + 1).coerceAtLeast(1)

            AlertDialog(
                onDismissRequest = {
                    showBatchCopyDialog = false
                    batchCopyTargetPlan = null
                },
                title = { Text("批量复制「${plan?.title ?: ""}」") },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        // Start date row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("开始：", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { showStartPicker = true }) {
                                Text(
                                    DateUtils.formatDate(startDate),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        // End date row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("结束：", style = MaterialTheme.typography.bodyMedium)
                            TextButton(onClick = { showEndPicker = true }) {
                                Text(
                                    DateUtils.formatDate(endDate),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "共 $dayCount 天",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = {
                        plan?.let { viewModel.copyPlanToDateRange(it, startDate, endDate) }
                        showBatchCopyDialog = false
                        batchCopyTargetPlan = null
                    }) {
                        Text("复制到${dayCount}天", color = MaterialTheme.colorScheme.onSurface)
                    }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showBatchCopyDialog = false
                        batchCopyTargetPlan = null
                    }) {
                        Text("取消", color = MaterialTheme.colorScheme.onSurface)
                    }
                },
            )

            // Start date picker
            if (showStartPicker) {
                val startPickerState = rememberDatePickerState(
                    initialSelectedDateMillis = startDate,
                    selectableDates = object : androidx.compose.material3.SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                            return DateUtils.toLocalEpochDay(utcTimeMillis) >= DateUtils.todayEpochDay()
                        }
                        override fun isSelectableYear(year: Int): Boolean = year >= DateUtils.getYear(DateUtils.todayEpochDay())
                    },
                )
                DatePickerDialog(
                    onDismissRequest = { showStartPicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            startPickerState.selectedDateMillis?.let { newStart ->
                                startDate = DateUtils.toLocalEpochDay(newStart)
                                if (endDate < startDate) endDate = startDate
                            }
                            showStartPicker = false
                        }) { Text("确定", color = MaterialTheme.colorScheme.onSurface) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showStartPicker = false }) {
                            Text("取消", color = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                ) { DatePicker(state = startPickerState) }
            }

            // End date picker
            if (showEndPicker) {
                val endPickerState = rememberDatePickerState(
                    initialSelectedDateMillis = endDate,
                    selectableDates = object : androidx.compose.material3.SelectableDates {
                        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                            return DateUtils.toLocalEpochDay(utcTimeMillis) >= DateUtils.todayEpochDay()
                        }
                        override fun isSelectableYear(year: Int): Boolean = year >= DateUtils.getYear(DateUtils.todayEpochDay())
                    },
                )
                DatePickerDialog(
                    onDismissRequest = { showEndPicker = false },
                    confirmButton = {
                        TextButton(onClick = {
                            endPickerState.selectedDateMillis?.let { newEnd ->
                                endDate = DateUtils.toLocalEpochDay(newEnd)
                                if (startDate > endDate) startDate = endDate
                            }
                            showEndPicker = false
                        }) { Text("确定", color = MaterialTheme.colorScheme.onSurface) }
                    },
                    dismissButton = {
                        TextButton(onClick = { showEndPicker = false }) {
                            Text("取消", color = MaterialTheme.colorScheme.onSurface)
                        }
                    },
                ) { DatePicker(state = endPickerState) }
            }
        }
    }
}

// ── Top Bar ─────────────────────────────────────────────

@Composable
private fun PlanTopBar(
    mode: PlanViewModel.Mode, selectedDate: Long,
    onToggleMode: () -> Unit, onNavigateDay: (Int) -> Unit, onNavigateWeek: (Int) -> Unit,
    onGoToToday: () -> Unit,
    onImportPreviousWeek: () -> Unit, onImportJson: () -> Unit,
    onExportJson: () -> Unit, onExportTemplate: () -> Unit,
    showOverflowMenu: Boolean, onToggleOverflowMenu: () -> Unit,
    onBatchDelete: () -> Unit = {},
) {
    val isToday = DateUtils.isToday(selectedDate)
    val isCurrentWeek = DateUtils.getWeekStart(DateUtils.todayEpochDay()) == DateUtils.getWeekStart(selectedDate)
    val showTodayButton = if (mode == PlanViewModel.Mode.DAY) !isToday else !isCurrentWeek

    Column(
        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
            .padding(horizontal = 8.dp, vertical = 4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = {
                if (mode == PlanViewModel.Mode.DAY) onNavigateDay(-1) else onNavigateWeek(-1)
            }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, "前", tint = MaterialTheme.colorScheme.onSurface) }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (mode == PlanViewModel.Mode.DAY)
                        "${DateUtils.formatDate(selectedDate)} ${DateUtils.formatWeekday(selectedDate)}"
                    else DateUtils.formatWeekRange(selectedDate),
                    style = MaterialTheme.typography.titleMedium,
                )
                if (showTodayButton) {
                    Spacer(Modifier.width(8.dp))
                    TextButton(onClick = onGoToToday) {
                        Text("今天", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            IconButton(onClick = {
                if (mode == PlanViewModel.Mode.DAY) onNavigateDay(1) else onNavigateWeek(1)
            }) { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, "后", tint = MaterialTheme.colorScheme.onSurface) }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilterChip(
                selected = mode == PlanViewModel.Mode.DAY,
                onClick = { if (mode != PlanViewModel.Mode.DAY) onToggleMode() },
                label = { Text("日") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                    selectedLabelColor = MaterialTheme.colorScheme.surface,
                ),
            )
            Spacer(Modifier.width(8.dp))
            FilterChip(
                selected = mode == PlanViewModel.Mode.WEEK,
                onClick = { if (mode != PlanViewModel.Mode.WEEK) onToggleMode() },
                label = { Text("周") },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.onSurface,
                    selectedLabelColor = MaterialTheme.colorScheme.surface,
                ),
            )
            Spacer(Modifier.weight(1f))
            if (mode == PlanViewModel.Mode.WEEK) {
                TextButton(onClick = onImportPreviousWeek) {
                    Icon(Icons.Filled.ContentCopy, "导入上周", Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurface)
                    Spacer(Modifier.width(2.dp))
                    Text("导入上周", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                }
            }
            Box {
                IconButton(onClick = onToggleOverflowMenu) {
                    Icon(Icons.Filled.MoreVert, "更多", tint = MaterialTheme.colorScheme.onSurface)
                }
                DropdownMenu(
                    expanded = showOverflowMenu,
                    onDismissRequest = onToggleOverflowMenu,
                ) {
                    DropdownMenuItem(
                        text = { Text("导入 JSON") },
                        onClick = { onToggleOverflowMenu(); onImportJson() },
                        leadingIcon = { Icon(Icons.Filled.FileUpload, null, Modifier.size(18.dp)) },
                    )
                    DropdownMenuItem(
                        text = { Text("导出 JSON") },
                        onClick = { onToggleOverflowMenu(); onExportJson() },
                        leadingIcon = { Icon(Icons.Filled.FileDownload, null, Modifier.size(18.dp)) },
                    )
                    DropdownMenuItem(
                        text = { Text("导出模板") },
                        onClick = { onToggleOverflowMenu(); onExportTemplate() },
                        leadingIcon = { Icon(Icons.Filled.FileDownload, null, Modifier.size(18.dp)) },
                    )
                    DropdownMenuItem(
                        text = { Text("批量删除", color = MaterialTheme.colorScheme.error) },
                        onClick = { onToggleOverflowMenu(); onBatchDelete() },
                    )
                }
            }
        }
    }
}

// ── Day View ────────────────────────────────────────────

private sealed class DayViewItem {
    data class Plan(val entity: TimePlanEntity) : DayViewItem()
    data object NowMarker : DayViewItem()
}

@Composable
private fun DayView(
    plans: List<TimePlanEntity>,
    onPlanClick: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onCopyRequest: (TimePlanEntity) -> Unit = {},
    onBatchCopyRequest: (TimePlanEntity) -> Unit = {},
    wideLayout: Boolean,
    batchDeleteMode: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onToggleSelection: (Long) -> Unit = {},
) {
    if (plans.isEmpty()) {
        EmptyState(icon = Icons.Outlined.Schedule, message = "暂无时间规划\n点击 + 添加", modifier = Modifier.height(400.dp))
        return
    }

    // Build items with current-time marker inserted between plans
    val now = System.currentTimeMillis()
    val items = remember(plans, now) {
        buildList {
            var markerInserted = false
            for (plan in plans) {
                if (!markerInserted && now < plan.startTime) {
                    add(DayViewItem.NowMarker)
                    markerInserted = true
                }
                add(DayViewItem.Plan(plan))
            }
            if (!markerInserted) {
                add(DayViewItem.NowMarker)
            }
        }
    }

    if (wideLayout) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            contentPadding = PaddingValues(bottom = 80.dp),
        ) {
            items(items.size, key = { i -> when (val item = items[i]) {
                is DayViewItem.Plan -> "p${item.entity.id}"
                is DayViewItem.NowMarker -> "_now"
            }}) { i ->
                when (val item = items[i]) {
                    is DayViewItem.Plan -> TimelineItem(plan = item.entity, onClick = { onPlanClick(item.entity.id) }, onDelete = { onDelete(item.entity.id) }, onCopyRequest = { onCopyRequest(item.entity) }, onBatchCopyRequest = { onBatchCopyRequest(item.entity) }, batchDeleteMode = batchDeleteMode, isSelected = item.entity.id in selectedIds, onToggleSelection = { onToggleSelection(item.entity.id) })
                    is DayViewItem.NowMarker -> NowIndicator()
                }
            }
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp),
            contentPadding = PaddingValues(bottom = 80.dp),
        ) {
            items(items.size, key = { i -> when (val item = items[i]) {
                is DayViewItem.Plan -> "p${item.entity.id}"
                is DayViewItem.NowMarker -> "_now"
            }}) { i ->
                when (val item = items[i]) {
                    is DayViewItem.Plan -> TimelineItem(plan = item.entity, onClick = { onPlanClick(item.entity.id) }, onDelete = { onDelete(item.entity.id) }, onCopyRequest = { onCopyRequest(item.entity) }, onBatchCopyRequest = { onBatchCopyRequest(item.entity) }, batchDeleteMode = batchDeleteMode, isSelected = item.entity.id in selectedIds, onToggleSelection = { onToggleSelection(item.entity.id) })
                    is DayViewItem.NowMarker -> NowIndicator()
                }
            }
        }
    }
}

@Composable
private fun NowIndicator() {
    val now = Calendar.getInstance()
    val timeStr = "${now.get(Calendar.HOUR_OF_DAY).toString().padStart(2, '0')}:${now.get(Calendar.MINUTE).toString().padStart(2, '0')}"
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.width(40.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(8.dp).clip(CircleShape)
                    .background(Color(0xFFE53935))
            )
        }
        Spacer(Modifier.width(24.dp))
        Text(
            text = "现在 · $timeStr",
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFE53935),
            modifier = Modifier.padding(start = 12.dp),
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TimelineItem(
    plan: TimePlanEntity, onClick: () -> Unit, onDelete: () -> Unit, onCopyRequest: () -> Unit = {},
    onBatchCopyRequest: () -> Unit = {},
    batchDeleteMode: Boolean = false, isSelected: Boolean = false, onToggleSelection: () -> Unit = {},
) {
    var showContextMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)
                .then(if (batchDeleteMode) Modifier.clickable { onToggleSelection() } else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (batchDeleteMode) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = { onToggleSelection() },
                    colors = CheckboxDefaults.colors(
                        checkedColor = MaterialTheme.colorScheme.error,
                    ),
                )
                Spacer(Modifier.width(4.dp))
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(40.dp)) {
                    Text(DateUtils.formatTime(plan.startTime), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface)
                    Box(modifier = Modifier.padding(vertical = 4.dp).size(10.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onSurface))
                    Text(DateUtils.formatTime(plan.endTime), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(Modifier.width(2.dp).height(80.dp).background(MaterialTheme.colorScheme.outline))
                Spacer(Modifier.width(12.dp))
            }
            Card(
                modifier = Modifier.weight(1f).then(
                    if (batchDeleteMode) Modifier.clickable { onToggleSelection() }
                    else Modifier.combinedClickable(
                        onClick = onClick,
                        onLongClick = { showContextMenu = true },
                    )
                ),
                colors = CardDefaults.cardColors(
                    containerColor = if (isSelected) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.3f)
                    else MaterialTheme.colorScheme.surface
                ),
                shape = MaterialTheme.shapes.medium,
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(plan.title, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    if (plan.description.isNotBlank()) {
                        Spacer(Modifier.height(4.dp))
                        Text(plan.description, style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // Context menu — positioned near the item with a small offset
        DropdownMenu(
            expanded = showContextMenu,
            onDismissRequest = { showContextMenu = false },
            offset = androidx.compose.ui.unit.DpOffset(48.dp, 0.dp),
        ) {
            DropdownMenuItem(
                text = { Text("编辑") },
                onClick = { showContextMenu = false; onClick() },
            )
            DropdownMenuItem(
                text = { Text("复制") },
                onClick = { showContextMenu = false; onCopyRequest() },
            )
            DropdownMenuItem(
                text = { Text("批量复制") },
                onClick = { showContextMenu = false; onBatchCopyRequest() },
            )
            DropdownMenuItem(
                text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                onClick = { showContextMenu = false; showDeleteDialog = true },
            )
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = "删除规划", message = "确定要删除「${plan.title}」吗？",
            confirmText = "删除",
            onConfirm = { onDelete(); showDeleteDialog = false },
            onDismiss = { showDeleteDialog = false },
        )
    }
}

// ── Week View ───────────────────────────────────────────

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun WeekView(
    weekDays: List<Long>, plans: List<TimePlanEntity>,
    onPlanClick: (Long) -> Unit, onDelete: (Long) -> Unit,
    onCopyRequest: (TimePlanEntity) -> Unit = {},
    onBatchCopyRequest: (TimePlanEntity) -> Unit = {},
    onNavigateWeek: (Int) -> Unit,
    onSlotClick: (Long, Int) -> Unit,
    batchDeleteMode: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onToggleSelection: (Long) -> Unit = {},
) {
    if (weekDays.isEmpty()) return
    val verticalScrollState = rememberScrollState()

    val hasNightPlans = plans.any { plan ->
        Calendar.getInstance().apply { timeInMillis = plan.startTime }
            .get(Calendar.HOUR_OF_DAY) < COLLAPSE_HOUR
    }
    var nightExpanded by remember(hasNightPlans) { mutableStateOf(hasNightPlans) }
    val startHour = if (nightExpanded) 0 else COLLAPSE_HOUR

    // Current time for the red "now" line
    val nowCal = Calendar.getInstance()
    val nowFractionalHour = nowCal.get(Calendar.HOUR_OF_DAY) + nowCal.get(Calendar.MINUTE) / 60f
    val showNowLine = nowFractionalHour >= startHour && nowFractionalHour < 24

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val timeColWidth = if (maxWidth < 360.dp) 32.dp else 40.dp

        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface),
            ) {
                Spacer(Modifier.width(timeColWidth))
                weekDays.forEach { day ->
                    val isToday = DateUtils.isToday(day)
                    Box(
                        Modifier.weight(1f)
                            .background(if (isToday) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface)
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(DateUtils.shortWeekday(day), style = MaterialTheme.typography.labelSmall,
                                color = if (isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(DateUtils.getDay(day).toString(),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal),
                                color = if (isToday) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                }
            }

            Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outline))

            Row(
                modifier = Modifier.fillMaxSize().pointerInput(Unit) {
                    var totalDrag = 0f
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (totalDrag < -200f) onNavigateWeek(1)
                            else if (totalDrag > 200f) onNavigateWeek(-1)
                            totalDrag = 0f
                        },
                        onHorizontalDrag = { _, dragAmount -> totalDrag += dragAmount },
                        onDragCancel = { totalDrag = 0f },
                    )
                },
            ) {
                // Time column with now-dot
                Box {
                    Column(
                        Modifier.width(timeColWidth).verticalScroll(verticalScrollState)
                            .background(MaterialTheme.colorScheme.surface),
                    ) {
                        for (hour in startHour until 24) {
                            Box(Modifier.width(timeColWidth).height(HOUR_HEIGHT), contentAlignment = Alignment.TopEnd) {
                                Text("${hour.toString().padStart(2, '0')}:00", style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(end = 2.dp, top = 0.dp))
                            }
                        }
                    }
                    // Red dot on time column at current time
                    if (showNowLine) {
                        Box(
                            Modifier
                                .offset(y = HOUR_HEIGHT * (nowFractionalHour - startHour) - 5.dp)
                                .size(10.dp).clip(CircleShape)
                                .background(Color(0xFFE53935))
                                .align(Alignment.TopEnd),
                        )
                    }
                }
                Box(Modifier.width(1.dp).fillMaxSize().background(MaterialTheme.colorScheme.outline))
                Box(Modifier.weight(1f).clipToBounds().verticalScroll(verticalScrollState)) {
                    Row {
                        weekDays.forEach { day ->
                            DayColumn(
                                day = day, plans = plans.filter { it.planDate == day },
                                onPlanClick = onPlanClick, onDelete = onDelete,
                                onCopyRequest = onCopyRequest, onBatchCopyRequest = onBatchCopyRequest,
                                startHour = startHour, modifier = Modifier.weight(1f),
                                onSlotClick = { hour -> onSlotClick(day, hour) },
                                batchDeleteMode = batchDeleteMode,
                                selectedIds = selectedIds,
                                onToggleSelection = onToggleSelection,
                            )
                        }
                    }
                    // Current time horizontal line across all columns
                    if (showNowLine) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .offset(y = HOUR_HEIGHT * (nowFractionalHour - startHour))
                                .height(2.dp)
                                .background(Color(0xFFE53935)),
                        )
                    }
                }
            }

            Box(
                Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface)
                    .clickable { nightExpanded = !nightExpanded }.padding(8.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (nightExpanded) "收起 00:00-08:00 ▲" else "展开 00:00-08:00 ▼",
                    style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DayColumn(
    day: Long, plans: List<TimePlanEntity>,
    onPlanClick: (Long) -> Unit, onDelete: (Long) -> Unit,
    onCopyRequest: (TimePlanEntity) -> Unit = {},
    onBatchCopyRequest: (TimePlanEntity) -> Unit = {},
    startHour: Int = 0, modifier: Modifier = Modifier,
    onSlotClick: (Int) -> Unit = {},
    batchDeleteMode: Boolean = false,
    selectedIds: Set<Long> = emptySet(),
    onToggleSelection: (Long) -> Unit = {},
) {
    val visibleHours = 24 - startHour
    val totalHeight = HOUR_HEIGHT * visibleHours
    var showContextMenuPlan by remember { mutableStateOf<TimePlanEntity?>(null) }
    var contextMenuY by remember { mutableStateOf(0.dp) }
    var showDeleteDialog by remember { mutableStateOf<TimePlanEntity?>(null) }

    Box(modifier = modifier.height(totalHeight)) {
        Box(
            modifier = Modifier.fillMaxWidth().height(totalHeight).clipToBounds()
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val tappedHour = startHour + (offset.y / HOUR_HEIGHT.toPx()).toInt()
                        if (tappedHour in startHour until 24) {
                            // Only trigger if tap is not on an existing plan
                            val tappedStart = tappedHour.toFloat()
                            val tappedEnd = (tappedHour + 1).toFloat()
                            val overlaps = plans.any { plan ->
                                val s = DateUtils.timeToFractionalHours(plan.startTime) - startHour
                                val e = DateUtils.timeToFractionalHours(plan.endTime) - startHour
                                tappedStart < e && tappedEnd > s
                            }
                            if (!overlaps) {
                                onSlotClick(tappedHour)
                            }
                        }
                    }
                },
        ) {
            for (i in 0 until visibleHours) {
                Box(
                    Modifier.fillMaxWidth().height(HOUR_HEIGHT).offset(y = HOUR_HEIGHT * i)
                        .border(0.5.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                )
            }

            plans.forEach { plan ->
                val startH = DateUtils.timeToFractionalHours(plan.startTime) - startHour
                val endH = DateUtils.timeToFractionalHours(plan.endTime) - startHour
                val dur = (endH - startH).coerceAtLeast(0.5f)

                if (endH > 0 && startH < visibleHours) {
                    val isSelected = plan.id in selectedIds
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 1.dp).fillMaxWidth()
                            .offset(y = HOUR_HEIGHT * startH.coerceAtLeast(0f))
                            .height(HOUR_HEIGHT * dur)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isSelected) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f)
                                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) MaterialTheme.colorScheme.error
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                shape = RoundedCornerShape(4.dp),
                            )
                            .then(
                                if (batchDeleteMode) Modifier.clickable { onToggleSelection(plan.id) }
                                else Modifier.combinedClickable(
                                    onClick = { onPlanClick(plan.id) },
                                    onLongClick = {
                                        showContextMenuPlan = plan
                                        contextMenuY = HOUR_HEIGHT * startH.coerceAtLeast(0f)
                                    },
                                )
                            )
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = plan.title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            maxLines = if (batchDeleteMode) 2 else 3, overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }

        // Context menu inside outer Box — positioned near the long-pressed plan
        showContextMenuPlan?.let { plan ->
        DropdownMenu(
            expanded = true,
            onDismissRequest = { showContextMenuPlan = null },
            offset = androidx.compose.ui.unit.DpOffset(0.dp, contextMenuY),
        ) {
            DropdownMenuItem(
                text = { Text("编辑") },
                onClick = { showContextMenuPlan = null; onPlanClick(plan.id) },
            )
            DropdownMenuItem(
                text = { Text("复制") },
                onClick = { showContextMenuPlan = null; onCopyRequest(plan) },
            )
            DropdownMenuItem(
                text = { Text("批量复制") },
                onClick = { showContextMenuPlan = null; onBatchCopyRequest(plan) },
            )
            DropdownMenuItem(
                text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                onClick = { showContextMenuPlan = null; showDeleteDialog = plan },
            )
        }
    }

    if (!batchDeleteMode) {
        showDeleteDialog?.let { plan ->
            ConfirmDialog(
                title = "删除规划", message = "确定要删除「${plan.title}」吗？",
                confirmText = "删除",
                onConfirm = { onDelete(plan.id); showDeleteDialog = null },
                onDismiss = { showDeleteDialog = null },
            )
        }
    }
    } // close outer Box
}

// ── Quick Create Bottom Sheet ────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuickCreateSheet(
    initialDate: Long,
    onDismiss: () -> Unit,
    onSave: (TimePlanEntity) -> Unit,
    onFullEdit: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var planDate by remember { mutableLongStateOf(initialDate) }
    var startTime by remember {
        mutableLongStateOf(
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 9); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
    }
    var endTime by remember {
        mutableLongStateOf(
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 10); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        )
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }

    val durationMinutes = (endTime - startTime) / (60 * 1000L)
    val durationText = if (durationMinutes > 0) {
        if (durationMinutes % 60 == 0L) "${durationMinutes / 60}小时"
        else "${durationMinutes / 60}小时${durationMinutes % 60}分"
    } else ""
    val titleError = title.isBlank()
    val timeError = endTime <= startTime

    val timePresets = remember {
        listOf(
            Triple("上午", 9, 10),
            Triple("午间", 12, 13),
            Triple("下午", 14, 15),
            Triple("傍晚", 17, 18),
            Triple("晚上", 19, 20),
        )
    }

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = planDate,
        selectableDates = object : androidx.compose.material3.SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return DateUtils.toLocalEpochDay(utcTimeMillis) >= DateUtils.todayEpochDay()
            }
            override fun isSelectableYear(year: Int): Boolean = year >= DateUtils.getYear(DateUtils.todayEpochDay())
        },
    )
    val startCal = Calendar.getInstance().apply { timeInMillis = startTime }
    val startTimeState = rememberTimePickerState(
        initialHour = startCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = startCal.get(Calendar.MINUTE),
        is24Hour = true,
    )
    val endCal = Calendar.getInstance().apply { timeInMillis = endTime }
    val endTimeState = rememberTimePickerState(
        initialHour = endCal.get(Calendar.HOUR_OF_DAY),
        initialMinute = endCal.get(Calendar.MINUTE),
        is24Hour = true,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
                .navigationBarsPadding(),
        ) {
            // Header
            Text(
                "快速新建规划",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                modifier = Modifier.padding(bottom = 16.dp),
            )

            // Title
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("事项标题") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                    focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                    cursorColor = MaterialTheme.colorScheme.onSurface,
                ),
            )

            Spacer(Modifier.height(12.dp))

            // Date + Times row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = { showDatePicker = true }) {
                    Text(
                        DateUtils.formatDate(planDate),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { showStartTimePicker = true }) {
                    Text(
                        DateUtils.formatTime(startTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Text("—", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                TextButton(onClick = { showEndTimePicker = true }) {
                    Text(
                        DateUtils.formatTime(endTime),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }

            // Duration
            if (durationText.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    Text(
                        text = "时长：$durationText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            // Quick time presets
            Text("快捷时段", style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                timePresets.forEach { (label, startH, endH) ->
                    val cal = Calendar.getInstance().apply { timeInMillis = planDate }
                    val presetStart = cal.clone() as Calendar
                    presetStart.set(Calendar.HOUR_OF_DAY, startH); presetStart.set(Calendar.MINUTE, 0)
                    val presetEnd = cal.clone() as Calendar
                    presetEnd.set(Calendar.HOUR_OF_DAY, endH); presetEnd.set(Calendar.MINUTE, 0)

                    AssistChip(
                        onClick = {
                            startTime = presetStart.timeInMillis
                            endTime = presetEnd.timeInMillis
                        },
                        label = {
                            Text(
                                "${label}\n${startH}:00-${endH}:00",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            labelColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // Validation errors
            if (titleError) {
                Text(
                    text = "请输入事项标题",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }
            if (timeError) {
                Text(
                    text = "结束时间必须晚于开始时间",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(bottom = 4.dp),
                )
            }

            // Save button
            Button(
                onClick = {
                    val plan = TimePlanEntity(
                        title = title,
                        description = "",
                        startTime = startTime,
                        endTime = endTime,
                        planDate = planDate,
                    )
                    onSave(plan)
                },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                enabled = !titleError && !timeError,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.onSurface,
                    contentColor = MaterialTheme.colorScheme.surface,
                    disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                shape = MaterialTheme.shapes.medium,
            ) {
                Text("保存", style = MaterialTheme.typography.titleMedium)
            }

            Spacer(Modifier.height(4.dp))

            // Full edit link
            TextButton(
                onClick = onFullEdit,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("完整编辑 →", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }

        // Date picker dialog
        if (showDatePicker) {
            DatePickerDialog(
                onDismissRequest = { showDatePicker = false },
                confirmButton = {
                    TextButton(onClick = {
                        datePickerState.selectedDateMillis?.let { planDate = DateUtils.toLocalEpochDay(it) }
                        showDatePicker = false
                    }) { Text("确定", color = MaterialTheme.colorScheme.onSurface) }
                },
                dismissButton = {
                    TextButton(onClick = { showDatePicker = false }) {
                        Text("取消", color = MaterialTheme.colorScheme.onSurface)
                    }
                },
            ) { DatePicker(state = datePickerState) }
        }

        // Start time picker
        if (showStartTimePicker) {
            AlertDialog(
                onDismissRequest = { showStartTimePicker = false },
                title = { Text("开始时间") },
                text = { TimePicker(state = startTimeState) },
                confirmButton = {
                    TextButton(onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = planDate }
                        cal.set(Calendar.HOUR_OF_DAY, startTimeState.hour)
                        cal.set(Calendar.MINUTE, startTimeState.minute)
                        startTime = cal.timeInMillis
                        if (endTime <= startTime) {
                            cal.add(Calendar.HOUR_OF_DAY, 1)
                            endTime = cal.timeInMillis
                        }
                        showStartTimePicker = false
                    }) { Text("确定", color = MaterialTheme.colorScheme.onSurface) }
                },
                dismissButton = {
                    TextButton(onClick = { showStartTimePicker = false }) {
                        Text("取消", color = MaterialTheme.colorScheme.onSurface)
                    }
                },
            )
        }

        // End time picker
        if (showEndTimePicker) {
            AlertDialog(
                onDismissRequest = { showEndTimePicker = false },
                title = { Text("结束时间") },
                text = { TimePicker(state = endTimeState) },
                confirmButton = {
                    TextButton(onClick = {
                        val cal = Calendar.getInstance().apply { timeInMillis = planDate }
                        cal.set(Calendar.HOUR_OF_DAY, endTimeState.hour)
                        cal.set(Calendar.MINUTE, endTimeState.minute)
                        endTime = cal.timeInMillis
                        showEndTimePicker = false
                    }) { Text("确定", color = MaterialTheme.colorScheme.onSurface) }
                },
                dismissButton = {
                    TextButton(onClick = { showEndTimePicker = false }) {
                        Text("取消", color = MaterialTheme.colorScheme.onSurface)
                    }
                },
            )
        }
    }
}
