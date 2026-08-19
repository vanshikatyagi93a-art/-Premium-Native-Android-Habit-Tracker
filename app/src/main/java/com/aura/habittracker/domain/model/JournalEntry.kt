package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class Mood(val emoji: String, val label: String) {
    EXCELLENT("😄", "Radiant"),
    GOOD("😊", "Good"),
    NEUTRAL("😐", "Neutral"),
    LOW("😔", "Low"),
    EXHAUSTED("😫", "Exhausted")
}

@Serializable
data class JournalEntry(
    val id: Long = 0,
    val date: String, // YYYY-MM-DD
    val mood: Mood = Mood.GOOD,
    val energyLevel: Int = 3, // 1 to 5
    val title: String = "",
    val reflectionText: String = "",
    val gratitudeText: String = "",
    val linkedHabitIds: List<Long> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)
