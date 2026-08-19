package com.aura.habittracker.data.local.dao

import androidx.room.*
import com.aura.habittracker.data.local.entity.JournalEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface JournalDao {
    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    fun getAllJournalEntries(): Flow<List<JournalEntity>>

    @Query("SELECT * FROM journal_entries ORDER BY date DESC")
    suspend fun getAllJournalEntriesList(): List<JournalEntity>

    @Query("SELECT * FROM journal_entries WHERE date = :date LIMIT 1")
    fun getJournalEntryByDate(date: String): Flow<JournalEntity?>

    @Query("SELECT * FROM journal_entries WHERE id = :id LIMIT 1")
    fun getJournalEntryById(id: Long): Flow<JournalEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(entry: JournalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<JournalEntity>)

    @Query("DELETE FROM journal_entries WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM journal_entries")
    suspend fun deleteAll()
}
