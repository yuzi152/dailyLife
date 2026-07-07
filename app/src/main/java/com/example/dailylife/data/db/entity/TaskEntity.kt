package com.example.dailylife.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val dueDate: Long,          // epoch day (start of day in millis)
    val dueTime: Long? = null,  // optional specific time in epoch millis
    val priority: Int = 0,      // 0=low, 1=medium, 2=high
    val isCompleted: Boolean = false,
    val isReminderOn: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
