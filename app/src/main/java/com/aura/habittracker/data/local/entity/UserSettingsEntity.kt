package com.aura.habittracker.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.aura.habittracker.domain.model.ThemeMode

@Entity(tableName = "user_settings")
data class UserSettingsEntity(
    @PrimaryKey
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
    val firstDayOfWeek: Int = 1,
    val userName: String = "Achiever"
)
