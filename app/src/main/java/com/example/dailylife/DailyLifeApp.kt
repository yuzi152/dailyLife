package com.example.dailylife

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.example.dailylife.data.db.AppDatabase
import com.example.dailylife.data.repository.JournalRepository
import com.example.dailylife.data.repository.TaskRepository
import com.example.dailylife.data.repository.TimePlanRepository

class DailyLifeApp : Application() {

    val database by lazy { AppDatabase.getInstance(this) }
    val taskRepository by lazy { TaskRepository(database.taskDao()) }
    val journalRepository by lazy { JournalRepository(database.journalDao()) }
    val timePlanRepository by lazy { TimePlanRepository(database.timePlanDao()) }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            REMINDER_CHANNEL_ID,
            "提醒",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "待办事项提醒通知"
        }
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val REMINDER_CHANNEL_ID = "reminder_channel"
    }
}
