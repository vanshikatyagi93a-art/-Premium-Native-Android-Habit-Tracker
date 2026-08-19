package com.aura.habittracker.domain.usecase

import com.aura.habittracker.domain.model.JournalEntry
import com.aura.habittracker.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GetJournalEntriesUseCase(
    private val journalRepository: JournalRepository
) {
    operator fun invoke(): Flow<List<JournalEntry>> = journalRepository.getAllJournalEntries()
}

class GetJournalEntryForDateUseCase(
    private val journalRepository: JournalRepository
) {
    operator fun invoke(date: String = LocalDate.now().format(DateTimeFormatter.ISO_DATE)): Flow<JournalEntry?> {
        return journalRepository.getJournalEntryByDate(date)
    }
}

class SaveJournalEntryUseCase(
    private val journalRepository: JournalRepository
) {
    suspend operator fun invoke(entry: JournalEntry): Long {
        return journalRepository.insertOrUpdateJournalEntry(entry)
    }
}

class DeleteJournalEntryUseCase(
    private val journalRepository: JournalRepository
) {
    suspend operator fun invoke(id: Long) {
        journalRepository.deleteJournalEntry(id)
    }
}
