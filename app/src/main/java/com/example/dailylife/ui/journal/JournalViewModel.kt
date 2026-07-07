package com.example.dailylife.ui.journal

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.dailylife.DailyLifeApp
import com.example.dailylife.data.db.entity.JournalEntity
import com.example.dailylife.data.repository.JournalRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class JournalViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: JournalRepository = (application as DailyLifeApp).journalRepository

    val journals: StateFlow<List<JournalEntity>> = repository.getAllJournals()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun saveJournal(journal: JournalEntity) {
        viewModelScope.launch {
            if (journal.id == 0L) {
                repository.insert(journal)
            } else {
                repository.update(journal.copy(updatedAt = System.currentTimeMillis()))
            }
        }
    }

    fun deleteJournal(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
        }
    }

    suspend fun getJournal(id: Long): JournalEntity? = repository.getJournalById(id)
}
