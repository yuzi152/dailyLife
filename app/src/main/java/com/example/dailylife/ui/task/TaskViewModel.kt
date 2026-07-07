package com.example.dailylife.ui.task

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailylife.DailyLifeApp
import com.example.dailylife.data.db.entity.TaskEntity
import com.example.dailylife.data.repository.TaskRepository
import com.example.dailylife.util.ReminderManager
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: TaskRepository = (application as DailyLifeApp).taskRepository

    val tasks: StateFlow<List<TaskEntity>> = repository.getAllTasks()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun toggleComplete(id: Long) {
        viewModelScope.launch {
            repository.toggleComplete(id)
        }
    }

    fun deleteTask(id: Long) {
        viewModelScope.launch {
            ReminderManager.cancelTaskReminder(getApplication(), id)
            repository.deleteById(id)
        }
    }

    fun saveTask(task: TaskEntity, enableReminder: Boolean) {
        viewModelScope.launch {
            if (task.id == 0L) {
                val newId = repository.insert(task)
                if (enableReminder && task.dueTime != null) {
                    val saved = repository.getTaskById(newId)
                    saved?.let { ReminderManager.scheduleTaskReminder(getApplication(), it) }
                }
            } else {
                repository.update(task.copy(updatedAt = System.currentTimeMillis()))
                // Re-schedule reminder
                ReminderManager.cancelTaskReminder(getApplication(), task.id)
                if (enableReminder && task.dueTime != null && !task.isCompleted) {
                    ReminderManager.scheduleTaskReminder(getApplication(), task)
                }
            }
        }
    }

    suspend fun getTask(id: Long): TaskEntity? = repository.getTaskById(id)
}
