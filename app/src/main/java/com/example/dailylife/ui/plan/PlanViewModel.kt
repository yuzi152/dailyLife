package com.example.dailylife.ui.plan

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailylife.DailyLifeApp
import com.example.dailylife.data.db.entity.TimePlanEntity
import com.example.dailylife.data.repository.TimePlanRepository
import com.example.dailylife.util.DateUtils
import com.example.dailylife.util.PlanJsonHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

class PlanViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TimePlanRepository = (application as DailyLifeApp).timePlanRepository

    // ── Mode ─────────────────────────────────────────────
    enum class Mode { DAY, WEEK }
    private val _mode = MutableStateFlow(Mode.DAY)
    val mode: StateFlow<Mode> = _mode

    // ── Day mode state ───────────────────────────────────
    private val _selectedDate = MutableStateFlow(DateUtils.todayEpochDay())
    val selectedDate: StateFlow<Long> = _selectedDate

    @OptIn(ExperimentalCoroutinesApi::class)
    val plansForDate: StateFlow<List<TimePlanEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getPlansByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Week mode state ──────────────────────────────────
    private val _weekStart = MutableStateFlow(DateUtils.getWeekStart(DateUtils.todayEpochDay()))
    val weekDays: StateFlow<List<Long>> = _weekStart
        .combine(_mode) { start, _ -> DateUtils.getWeekDays(start) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val weekRange: StateFlow<Pair<Long, Long>> = _weekStart
        .combine(_mode) { start, _ -> DateUtils.getWeekRange(start) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DateUtils.getWeekRange(DateUtils.todayEpochDay()))

    @OptIn(ExperimentalCoroutinesApi::class)
    val plansForWeek: StateFlow<List<TimePlanEntity>> = _weekStart
        .flatMapLatest { start ->
            val end = start + 6 * 24 * 60 * 60 * 1000L
            repository.getPlansByDateRange(start, end)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ── Quick create state (pre-fill from week-view tap) ─
    private val _quickCreateDate = MutableStateFlow<Long?>(null)
    val quickCreateDate: StateFlow<Long?> = _quickCreateDate
    private val _quickCreateStartTime = MutableStateFlow<Long?>(null)
    val quickCreateStartTime: StateFlow<Long?> = _quickCreateStartTime
    private val _quickCreateEndTime = MutableStateFlow<Long?>(null)
    val quickCreateEndTime: StateFlow<Long?> = _quickCreateEndTime

    // ── Copy state ───────────────────────────────────────
    private val _copyPlan = MutableStateFlow<TimePlanEntity?>(null)
    val copyPlan: StateFlow<TimePlanEntity?> = _copyPlan
    fun setCopyPlan(plan: TimePlanEntity) {
        val cal = Calendar.getInstance()
        // Extract time-of-day from original plan
        cal.timeInMillis = plan.startTime
        val startH = cal.get(Calendar.HOUR_OF_DAY); val startM = cal.get(Calendar.MINUTE)
        cal.timeInMillis = plan.endTime
        val endH = cal.get(Calendar.HOUR_OF_DAY); val endM = cal.get(Calendar.MINUTE)
        // Apply to currently selected date
        cal.timeInMillis = _selectedDate.value
        cal.set(Calendar.HOUR_OF_DAY, startH); cal.set(Calendar.MINUTE, startM)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val newStart = cal.timeInMillis
        cal.set(Calendar.HOUR_OF_DAY, endH); cal.set(Calendar.MINUTE, endM)
        val newEnd = cal.timeInMillis
        _copyPlan.value = plan.copy(
            id = 0,
            planDate = _selectedDate.value,
            startTime = newStart,
            endTime = newEnd,
            createdAt = System.currentTimeMillis(),
        )
    }
    fun clearCopyPlan() { _copyPlan.value = null }

    /** Copy a plan to a target date — copies title, description, times; only date changes. */
    fun copyPlanToDate(source: TimePlanEntity, targetDate: Long) {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            cal.timeInMillis = source.startTime
            val startH = cal.get(Calendar.HOUR_OF_DAY); val startM = cal.get(Calendar.MINUTE)
            cal.timeInMillis = source.endTime
            val endH = cal.get(Calendar.HOUR_OF_DAY); val endM = cal.get(Calendar.MINUTE)
            // Apply time-of-day to target date
            cal.timeInMillis = targetDate
            cal.set(Calendar.HOUR_OF_DAY, startH); cal.set(Calendar.MINUTE, startM)
            cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
            val newStart = cal.timeInMillis
            cal.set(Calendar.HOUR_OF_DAY, endH); cal.set(Calendar.MINUTE, endM)
            val newEnd = cal.timeInMillis
            repository.insert(
                source.copy(
                    id = 0,
                    planDate = targetDate,
                    startTime = newStart,
                    endTime = newEnd,
                    createdAt = System.currentTimeMillis(),
                )
            )
        }
    }

    /** Batch-copy a plan to a date range — same title/description/times, one copy per day. */
    fun copyPlanToDateRange(source: TimePlanEntity, startDate: Long, endDate: Long) {
        viewModelScope.launch {
            val cal = Calendar.getInstance()
            cal.timeInMillis = source.startTime
            val startH = cal.get(Calendar.HOUR_OF_DAY); val startM = cal.get(Calendar.MINUTE)
            cal.timeInMillis = source.endTime
            val endH = cal.get(Calendar.HOUR_OF_DAY); val endM = cal.get(Calendar.MINUTE)

            var currentDate = startDate
            while (currentDate <= endDate) {
                cal.timeInMillis = currentDate
                cal.set(Calendar.HOUR_OF_DAY, startH); cal.set(Calendar.MINUTE, startM)
                cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
                val newStart = cal.timeInMillis
                cal.set(Calendar.HOUR_OF_DAY, endH); cal.set(Calendar.MINUTE, endM)
                val newEnd = cal.timeInMillis
                repository.insert(
                    source.copy(
                        id = 0,
                        planDate = currentDate,
                        startTime = newStart,
                        endTime = newEnd,
                        createdAt = System.currentTimeMillis(),
                    )
                )
                currentDate += 86_400_000L
            }
        }
    }

    // ── Actions ──────────────────────────────────────────

    fun toggleMode() {
        _mode.value = if (_mode.value == Mode.DAY) Mode.WEEK else Mode.DAY
    }

    fun selectDate(date: Long) {
        _selectedDate.value = date
        _weekStart.value = DateUtils.getWeekStart(date)
    }

    fun navigateDay(delta: Int) {
        val cal = Calendar.getInstance()
        cal.timeInMillis = _selectedDate.value
        cal.add(Calendar.DAY_OF_MONTH, delta)
        val newDate = DateUtils.toEpochDay(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        )
        _selectedDate.value = newDate
        _weekStart.value = DateUtils.getWeekStart(newDate)
    }

    fun navigateWeek(delta: Int) {
        val cal = Calendar.getInstance()
        cal.timeInMillis = _weekStart.value
        cal.add(Calendar.WEEK_OF_YEAR, delta)
        val newStart = DateUtils.toEpochDay(
            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)
        )
        _weekStart.value = DateUtils.getWeekStart(newStart)
        _selectedDate.value = newStart
    }

    fun savePlan(plan: TimePlanEntity) {
        viewModelScope.launch {
            if (plan.id == 0L) repository.insert(plan)
            else repository.update(plan)
        }
    }

    fun deletePlan(id: Long) {
        viewModelScope.launch { repository.deleteById(id) }
    }

    fun deletePlans(ids: List<Long>) {
        viewModelScope.launch { repository.deleteByIds(ids) }
    }

    fun setQuickCreate(day: Long, startHour: Int) {
        val cal = Calendar.getInstance().apply { timeInMillis = day }
        cal.set(Calendar.HOUR_OF_DAY, startHour)
        cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        _quickCreateDate.value = day
        _quickCreateStartTime.value = cal.timeInMillis
        cal.set(Calendar.HOUR_OF_DAY, startHour + 1)
        _quickCreateEndTime.value = cal.timeInMillis
    }
    fun clearQuickCreate() {
        _quickCreateDate.value = null
        _quickCreateStartTime.value = null
        _quickCreateEndTime.value = null
    }
    fun goToToday() {
        val today = DateUtils.todayEpochDay()
        _selectedDate.value = today
        _weekStart.value = DateUtils.getWeekStart(today)
    }

    suspend fun getPlan(id: Long): TimePlanEntity? = repository.getPlanById(id)

    // ── JSON import / export ───────────────────────────

    fun getTemplateJson(): String = PlanJsonHelper.templateJson()

    fun exportToFile(uri: Uri, onDone: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val start = _weekStart.value
                val end = start + 6 * 24 * 60 * 60 * 1000L
                val plans = repository.getPlansByDateRangeOnce(start, end)
                val json = PlanJsonHelper.toJson(plans)
                getApplication<DailyLifeApp>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
            onDone()
        }
    }

    fun exportTemplateToFile(uri: Uri, onDone: () -> Unit) {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val json = PlanJsonHelper.templateJson()
                getApplication<DailyLifeApp>().contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
            }
            onDone()
        }
    }

    fun importFromFile(uri: Uri, onResult: (Int) -> Unit) {
        viewModelScope.launch {
            val count = withContext(Dispatchers.IO) {
                val json = getApplication<DailyLifeApp>().contentResolver.openInputStream(uri)?.use { inp ->
                    String(inp.readBytes(), Charsets.UTF_8)
                } ?: return@withContext 0
                val plans = PlanJsonHelper.fromJson(json)
                plans.forEach { repository.insert(it) }
                plans.size
            }
            onResult(count)
        }
    }

    /** Import plans from previous week to current week */
    fun importPreviousWeek() {
        viewModelScope.launch {
            val currentStart = _weekStart.value
            val prevStart = currentStart - 7 * 24 * 60 * 60 * 1000L
            val prevEnd = prevStart + 6 * 24 * 60 * 60 * 1000L
            val prevPlans = repository.getPlansByDateRangeOnce(prevStart, prevEnd)
            prevPlans.forEach { plan ->
                val newPlan = plan.copy(
                    id = 0,
                    planDate = plan.planDate + 7 * 24 * 60 * 60 * 1000L,
                    startTime = plan.startTime + 7 * 24 * 60 * 60 * 1000L,
                    endTime = plan.endTime + 7 * 24 * 60 * 60 * 1000L,
                    createdAt = System.currentTimeMillis(),
                )
                repository.insert(newPlan)
            }
        }
    }
}
