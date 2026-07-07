package com.example.dailylife.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "time_plans")
data class TimePlanEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val startTime: Long,        // epoch millis
    val endTime: Long,          // epoch millis
    val planDate: Long,         // epoch day (start of day in millis)
    val createdAt: Long = System.currentTimeMillis(),
)
