package com.example.dailylife.data.repository

import com.example.dailylife.data.db.dao.JournalDao
import com.example.dailylife.data.db.entity.JournalEntity
import kotlinx.coroutines.flow.Flow

class JournalRepository(private val dao: JournalDao) {

    fun getAllJournals(): Flow<List<JournalEntity>> = dao.getAllJournals()

    fun getJournalByDate(date: Long): Flow<JournalEntity?> = dao.getJournalByDate(date)

    suspend fun getJournalById(id: Long): JournalEntity? = dao.getJournalById(id)

    suspend fun insert(journal: JournalEntity): Long = dao.insert(journal)

    suspend fun update(journal: JournalEntity) = dao.update(journal)

    suspend fun delete(journal: JournalEntity) = dao.delete(journal)

    suspend fun deleteById(id: Long) = dao.deleteById(id)
}
