package com.aura.habittracker.domain.repository

import com.aura.habittracker.domain.model.JournalEntry
import kotlinx.coroutines.flow.Flow

interface JournalRepository {
    fun getAllJournalEntries(): Flow<List<JournalEntry>>
    fun getJournalEntryByDate(date: String): Flow<JournalEntry?>
    fun getJournalEntryById(id: Long): Flow<JournalEntry?>
    suspend fun insertOrUpdateJournalEntry(entry: JournalEntry): Long
    suspend fun deleteJournalEntry(id: Long)
}
