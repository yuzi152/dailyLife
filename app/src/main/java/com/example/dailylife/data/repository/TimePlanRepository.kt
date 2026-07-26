package com.example.dailylife.data.repository

import com.example.dailylife.data.db.dao.TimePlanDao
import com.example.dailylife.data.db.entity.TimePlanEntity
import kotlinx.coroutines.flow.Flow

class TimePlanRepository(private val dao: TimePlanDao) {

    fun getPlansByDate(date: Long): Flow<List<TimePlanEntity>> = dao.getPlansByDate(date)

    fun getPlansByDateRange(start: Long, end: Long): Flow<List<TimePlanEntity>> =
        dao.getPlansByDateRange(start, end)

    suspend fun getPlansByDateRangeOnce(start: Long, end: Long): List<TimePlanEntity> =
        dao.getPlansByDateRangeOnce(start, end)

    fun getAllPlans(): Flow<List<TimePlanEntity>> = dao.getAllPlans()

    suspend fun getPlanById(id: Long): TimePlanEntity? = dao.getPlanById(id)

    suspend fun insert(plan: TimePlanEntity): Long = dao.insert(plan)

    suspend fun update(plan: TimePlanEntity) = dao.update(plan)

    suspend fun delete(plan: TimePlanEntity) = dao.delete(plan)

    suspend fun deleteById(id: Long) = dao.deleteById(id)

    suspend fun deleteByIds(ids: List<Long>) = dao.deleteByIds(ids)
}
