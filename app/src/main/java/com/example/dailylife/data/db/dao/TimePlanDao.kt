package com.example.dailylife.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.dailylife.data.db.entity.TimePlanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimePlanDao {

    @Query("SELECT * FROM time_plans WHERE planDate = :date ORDER BY startTime ASC")
    fun getPlansByDate(date: Long): Flow<List<TimePlanEntity>>

    @Query("SELECT * FROM time_plans WHERE planDate >= :startDate AND planDate <= :endDate ORDER BY planDate ASC, startTime ASC")
    fun getPlansByDateRange(startDate: Long, endDate: Long): Flow<List<TimePlanEntity>>

    @Query("SELECT * FROM time_plans WHERE planDate >= :startDate AND planDate <= :endDate")
    suspend fun getPlansByDateRangeOnce(startDate: Long, endDate: Long): List<TimePlanEntity>

    @Query("SELECT * FROM time_plans ORDER BY planDate DESC, startTime ASC")
    fun getAllPlans(): Flow<List<TimePlanEntity>>

    @Query("SELECT * FROM time_plans WHERE id = :id")
    suspend fun getPlanById(id: Long): TimePlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(plan: TimePlanEntity): Long

    @Update
    suspend fun update(plan: TimePlanEntity)

    @Delete
    suspend fun delete(plan: TimePlanEntity)

    @Query("DELETE FROM time_plans WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM time_plans WHERE id IN (:ids)")
    suspend fun deleteByIds(ids: List<Long>)
}
