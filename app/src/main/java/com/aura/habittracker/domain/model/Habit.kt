package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class FrequencyType {
    DAILY,
    SPECIFIC_DAYS,
    TIMES_PER_WEEK,
    MONTHLY
}

@Serializable
enum class HabitTimeOfDay {
    ANYTIME,
    MORNING,
    AFTERNOON,
    EVENING
}

@Serializable
data class Habit(
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val categoryId: Long = 1,
    val categoryName: String = "General",
    val categoryColor: String = "#6366F1",
    val frequencyType: FrequencyType = FrequencyType.DAILY,
    val targetDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7), // 1=Mon, 7=Sun
    val timesPerWeek: Int = 7,
    val targetValue: Double = 1.0,
    val unit: String = "times",
    val reminderHour: Int? = null,
    val reminderMinute: Int? = null,
    val reminderEnabled: Boolean = false,
    val colorHex: String = "#6366F1",
    val iconName: String = "sparkles",
    val timeOfDay: HabitTimeOfDay = HabitTimeOfDay.ANYTIME,
    val isArchived: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    // Calculated runtime fields
    val isCompletedToday: Boolean = false,
    val currentProgress: Double = 0.0,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0
)
