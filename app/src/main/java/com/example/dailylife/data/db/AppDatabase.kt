package com.example.dailylife.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.dailylife.data.db.dao.JournalDao
import com.example.dailylife.data.db.dao.TaskDao
import com.example.dailylife.data.db.dao.TimePlanDao
import com.example.dailylife.data.db.entity.JournalEntity
import com.example.dailylife.data.db.entity.TaskEntity
import com.example.dailylife.data.db.entity.TimePlanEntity

@Database(
    entities = [TaskEntity::class, JournalEntity::class, TimePlanEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun journalDao(): JournalDao
    abstract fun timePlanDao(): TimePlanDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "dailylife.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
