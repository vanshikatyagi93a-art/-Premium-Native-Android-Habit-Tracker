package com.aura.habittracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aura.habittracker.domain.model.Mood

@Entity(
    tableName = "journal_entries",
    indices = [
        Index(value = ["date"], unique = true)
    ]
)
data class JournalEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val mood: Mood = Mood.GOOD,
    val energyLevel: Int = 3,
    val title: String = "",
    val reflectionText: String = "",
    val gratitudeText: String = "",
    val linkedHabitIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
