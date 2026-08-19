package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Achievement(
    val id: Long = 0,
    val code: String,
    val title: String,
    val description: String,
    val iconName: String,
    val unlockedAt: Long? = null,
    val currentProgress: Int = 0,
    val targetProgress: Int = 1,
    val category: String = "Streaks"
)

val PredefinedAchievements = listOf(
    Achievement(
        id = 1,
        code = "FIRST_STEP",
        title = "First Step",
        description = "Complete your first habit check-in",
        iconName = "flag",
        targetProgress = 1,
        category = "Beginnings"
    ),
    Achievement(
        id = 2,
        code = "STREAK_3_DAYS",
        title = "Ignition",
        description = "Maintain any habit streak for 3 consecutive days",
        iconName = "local_fire_department",
        targetProgress = 3,
        category = "Streaks"
    ),
    Achievement(
        id = 3,
        code = "STREAK_7_DAYS",
        title = "Unstoppable Momentum",
        description = "Maintain a 7-day streak on any habit",
        iconName = "bolt",
        targetProgress = 7,
        category = "Streaks"
    ),
    Achievement(
        id = 4,
        code = "STREAK_30_DAYS",
        title = "Habit Master",
        description = "Maintain a 30-day streak — a habit transformed into lifestyle",
        iconName = "workspace_premium",
        targetProgress = 30,
        category = "Streaks"
    ),
    Achievement(
        id = 5,
        code = "HABIT_CREATOR_5",
        title = "Architect of Life",
        description = "Create 5 active personalized habits",
        iconName = "auto_awesome",
        targetProgress = 5,
        category = "Creation"
    ),
    Achievement(
        id = 6,
        code = "JOURNAL_ENTRIES_7",
        title = "Mindful Reflection",
        description = "Write 7 reflective daily journal entries",
        iconName = "edit_note",
        targetProgress = 7,
        category = "Mindfulness"
    )
)
