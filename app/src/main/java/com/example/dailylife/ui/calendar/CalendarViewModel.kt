package com.example.dailylife.ui.calendar

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailylife.DailyLifeApp
import com.example.dailylife.data.db.entity.TaskEntity
import com.example.dailylife.data.repository.TaskRepository
import com.example.dailylife.util.DateUtils
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn

class CalendarViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository = (application as DailyLifeApp).taskRepository

    private val _selectedDate = MutableStateFlow(DateUtils.todayEpochDay())
    val selectedDate: StateFlow<Long> = _selectedDate

    private val _currentMonth = MutableStateFlow(
        DateUtils.toEpochDay(
            DateUtils.getYear(DateUtils.todayEpochDay()),
            DateUtils.getMonth(DateUtils.todayEpochDay()),
            1
        )
    )
    val currentMonth: StateFlow<Long> = _currentMonth

    val monthGridDays: StateFlow<List<Long>> = _currentMonth
        .combine(repository.getDatesWithTasks()) { month, _ ->
            val year = DateUtils.getYear(month)
            val mon = DateUtils.getMonth(month)
            DateUtils.getCalendarGridDays(year, mon)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val tasksForSelectedDate: StateFlow<List<TaskEntity>> = _selectedDate
        .flatMapLatest { date -> repository.getTasksByDate(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val datesWithTasks: StateFlow<List<Long>> = repository.getDatesWithTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectDate(date: Long) {
        _selectedDate.value = date
    }

    fun navigateMonth(delta: Int) {
        val cal = java.util.Calendar.getInstance()
        cal.timeInMillis = _currentMonth.value
        cal.add(java.util.Calendar.MONTH, delta)
        _currentMonth.value = DateUtils.toEpochDay(
            cal.get(java.util.Calendar.YEAR),
            cal.get(java.util.Calendar.MONTH),
            1
        )
    }
}
