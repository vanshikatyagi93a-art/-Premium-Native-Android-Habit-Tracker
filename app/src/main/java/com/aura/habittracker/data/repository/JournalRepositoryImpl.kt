package com.aura.habittracker.data.repository

import com.aura.habittracker.data.local.dao.JournalDao
import com.aura.habittracker.data.mapper.toDomain
import com.aura.habittracker.data.mapper.toEntity
import com.aura.habittracker.domain.model.JournalEntry
import com.aura.habittracker.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JournalRepositoryImpl @Inject constructor(
    private val journalDao: JournalDao
) : JournalRepository {

    override fun getAllJournalEntries(): Flow<List<JournalEntry>> {
        return journalDao.getAllJournalEntries().map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getJournalEntryByDate(date: String): Flow<JournalEntry?> {
        return journalDao.getJournalEntryByDate(date).map { it?.toDomain() }
    }

    override fun getJournalEntryById(id: Long): Flow<JournalEntry?> {
        return journalDao.getJournalEntryById(id).map { it?.toDomain() }
    }

    override suspend fun insertOrUpdateJournalEntry(entry: JournalEntry): Long {
        return journalDao.insertOrUpdate(entry.toEntity())
    }

    override suspend fun deleteJournalEntry(id: Long) {
        journalDao.deleteById(id)
    }
}
