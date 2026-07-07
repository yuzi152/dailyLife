package com.example.dailylife.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "journals")
data class JournalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String = "",
    val mood: Int = 0,          // 0=neutral, 1=happy, 2=calm, 3=energetic, 4=sad
    val entryDate: Long,        // epoch day (start of day in millis)
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)
