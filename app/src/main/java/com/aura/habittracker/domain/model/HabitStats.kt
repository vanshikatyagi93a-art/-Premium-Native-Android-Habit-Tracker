package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class CategoryStat(
    val categoryId: Long,
    val categoryName: String,
    val colorHex: String,
    val totalHabits: Int,
    val totalCompletions: Int,
    val completionRate: Float
)

@Serializable
data class DailyCompletionStat(
    val date: String, // YYYY-MM-DD
    val totalHabitsDue: Int,
    val completedHabits: Int,
    val completionRate: Float
)

@Serializable
data class OverallStats(
    val totalActiveHabits: Int = 0,
    val totalCompletionsAllTime: Int = 0,
    val currentBestStreak: Int = 0,
    val overallCompletionRate: Float = 0f,
    val weeklyCompletionRate: Float = 0f,
    val monthlyCompletionRate: Float = 0f,
    val totalJournalEntries: Int = 0,
    val categoryBreakdown: List<CategoryStat> = emptyList(),
    val past30DaysStats: List<DailyCompletionStat> = emptyList()
)
