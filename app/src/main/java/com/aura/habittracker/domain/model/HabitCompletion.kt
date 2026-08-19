package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class HabitCompletion(
    val id: Long = 0,
    val habitId: Long,
    val date: String, // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis(),
    val value: Double = 1.0,
    val notes: String = ""
)
