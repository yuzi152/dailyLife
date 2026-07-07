package com.example.dailylife.data.repository

import com.example.dailylife.data.db.dao.TaskDao
import com.example.dailylife.data.db.entity.TaskEntity
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {

    fun getAllTasks(): Flow<List<TaskEntity>> = dao.getAllTasks()

    fun getTasksByDate(date: Long): Flow<List<TaskEntity>> = dao.getTasksByDate(date)

    fun getDatesWithTasks(): Flow<List<Long>> = dao.getDatesWithTasks()

    suspend fun getTaskById(id: Long): TaskEntity? = dao.getTaskById(id)

    suspend fun getTasksWithReminders(): List<TaskEntity> = dao.getTasksWithReminders()

    suspend fun insert(task: TaskEntity): Long = dao.insert(task)

    suspend fun update(task: TaskEntity) = dao.update(task)

    suspend fun delete(task: TaskEntity) = dao.delete(task)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun toggleComplete(id: Long) {
        val task = dao.getTaskById(id) ?: return
        dao.update(task.copy(isCompleted = !task.isCompleted, updatedAt = System.currentTimeMillis()))
    }
}
