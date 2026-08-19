package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

@Serializable
data class UserSettings(
    val id: Long = 1,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val primaryAccentHex: String = "#6366F1",
    val notificationsEnabled: Boolean = true,
    val soundEnabled: Boolean = true,
    val hapticFeedbackEnabled: Boolean = true,
    val dailyDigestEnabled: Boolean = true,
    val dailyDigestTimeHour: Int = 20,
    val dailyDigestTimeMinute: Int = 0,
    val firstDayOfWeek: Int = 1, // 1 = Monday, 7 = Sunday
    val userName: String = "Achiever"
)
