package com.example.dailylife.ui.plan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.dailylife.data.db.entity.TimePlanEntity
import com.example.dailylife.util.DateUtils
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlanEditScreen(
    existingPlan: TimePlanEntity?,
    onSave: (TimePlanEntity) -> Unit,
    onBack: () -> Unit,
    quickCreateDate: Long? = null,
    quickCreateStartTime: Long? = null,
    quickCreateEndTime: Long? = null,
    onClearQuickCreate: () -> Unit = {},
    onClearCopyPlan: () -> Unit = {},
) {
    val isEdit = existingPlan != null && existingPlan.id != 0L
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var planDate by remember { mutableLongStateOf(DateUtils.todayEpochDay()) }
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

    LaunchedEffect(existingPlan) {
        existingPlan?.let { p ->
            title = p.title
            description = p.description
            planDate = p.planDate
            startTime = p.startTime
            endTime = p.endTime
            if (p.id == 0L) onClearCopyPlan()
        }
    }

    // Quick-create pre-fill from week-view tap
    LaunchedEffect(quickCreateDate, quickCreateStartTime, quickCreateEndTime) {
        if (existingPlan == null && quickCreateDate != null && quickCreateStartTime != null && quickCreateEndTime != null) {
            planDate = quickCreateDate!!
            startTime = quickCreateStartTime!!
            endTime = quickCreateEndTime!!
            onClearQuickCreate()
        }
    }

    // Time presets
    val timePresets = remember {
        listOf(
            Triple("上午", 9, 10),
            Triple("午间", 12, 13),
            Triple("下午", 14, 15),
            Triple("傍晚", 17, 18),
            Triple("晚上", 19, 20),
        )
    }

    // Duration display
    val durationMinutes = (endTime - startTime) / (60 * 1000L)
    val durationText = if (durationMinutes > 0) {
        if (durationMinutes % 60 == 0L) "${durationMinutes / 60}小时"
        else "${durationMinutes / 60}小时${durationMinutes % 60}分"
    } else ""

    // Validation messages
    val titleError = title.isBlank()
    val timeError = endTime <= startTime

    val datePickerState = key(planDate) {
        rememberDatePickerState(
            initialSelectedDateMillis = planDate,
            selectableDates = object : androidx.compose.material3.SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return DateUtils.toLocalEpochDay(utcTimeMillis) >= DateUtils.todayEpochDay()
                }
                override fun isSelectableYear(year: Int): Boolean = year >= DateUtils.getYear(DateUtils.todayEpochDay())
            },
        )
    }

    val startTimeState = key(startTime) {
        val cal = Calendar.getInstance().apply { timeInMillis = startTime }
        rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true,
        )
    }

    val endTimeState = key(endTime) {
        val cal = Calendar.getInstance().apply { timeInMillis = endTime }
        rememberTimePickerState(
            initialHour = cal.get(Calendar.HOUR_OF_DAY),
            initialMinute = cal.get(Calendar.MINUTE),
            is24Hour = true,
        )
    }

    Scaffold(
        topBar = {
            com.example.dailylife.ui.components.SimpleTopBar(
                title = if (isEdit) "编辑规划" else "新建规划",
                navigationIcon = Icons.AutoMirrored.Filled.ArrowBack,
                onNavigationClick = onBack,
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val maxWidth = minOf(maxWidth, 600.dp)
            val scrollState = rememberScrollState()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = maxWidth)
                        .padding(padding)
                        .padding(horizontal = 16.dp),
                ) {
                    Spacer(modifier = Modifier.height(8.dp))

                // Date
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("日期", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { showDatePicker = true }) {
                        Text(DateUtils.formatDate(planDate), color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Start time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("开始时间", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { showStartTimePicker = true }) {
                        Text(DateUtils.formatTime(startTime), color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // End time
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("结束时间", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = { showEndTimePicker = true }) {
                        Text(DateUtils.formatTime(endTime), color = MaterialTheme.colorScheme.onSurface)
                    }
                }

                // Duration display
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

                Spacer(modifier = Modifier.height(8.dp))

                // Quick time presets
                Text("快捷时段", style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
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
                                    "$label ${startH}:00-${endH}:00",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                )
                            },
                            colors = AssistChipDefaults.assistChipColors(
                                labelColor = MaterialTheme.colorScheme.onSurface,
                            ),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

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

                Spacer(modifier = Modifier.height(16.dp))

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("详细描述") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.onSurface,
                        focusedLabelColor = MaterialTheme.colorScheme.onSurface,
                        cursorColor = MaterialTheme.colorScheme.onSurface,
                    ),
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Validation error messages
                if (titleError) {
                    Text(
                        text = "请输入事项标题",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }
                if (timeError) {
                    Text(
                        text = "结束时间必须晚于开始时间",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(bottom = 8.dp),
                    )
                }

                Button(
                    onClick = {
                        val plan = TimePlanEntity(
                            id = existingPlan?.id ?: 0,
                            title = title,
                            description = description,
                            startTime = startTime,
                            endTime = endTime,
                            planDate = planDate,
                            createdAt = existingPlan?.createdAt ?: System.currentTimeMillis(),
                        )
                        onSave(plan)
                        onBack()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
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

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        // Date picker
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
                    TextButton(onClick = { showDatePicker = false }) { Text("取消", color = MaterialTheme.colorScheme.onSurface) }
                },
            ) { DatePicker(state = datePickerState) }
        }

        // Start time picker
        if (showStartTimePicker) {
            androidx.compose.material3.AlertDialog(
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
                    TextButton(onClick = { showStartTimePicker = false }) { Text("取消", color = MaterialTheme.colorScheme.onSurface) }
                },
            )
        }

        // End time picker
        if (showEndTimePicker) {
            androidx.compose.material3.AlertDialog(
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
                    TextButton(onClick = { showEndTimePicker = false }) { Text("取消", color = MaterialTheme.colorScheme.onSurface) }
                },
            )
        }
    }
}
}
