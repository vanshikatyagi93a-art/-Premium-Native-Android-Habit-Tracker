package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class BackupData(
    val version: Int = 1,
    val exportedAt: Long = System.currentTimeMillis(),
    val appVersion: String = "1.0.0",
    val habits: List<Habit> = emptyList(),
    val categories: List<Category> = emptyList(),
    val completions: List<HabitCompletion> = emptyList(),
    val journalEntries: List<JournalEntry> = emptyList(),
    val settings: UserSettings = UserSettings(),
    val achievements: List<Achievement> = emptyList()
)
