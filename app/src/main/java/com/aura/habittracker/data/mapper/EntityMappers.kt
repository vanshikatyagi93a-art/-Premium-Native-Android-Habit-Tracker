package com.aura.habittracker.data.mapper

import com.aura.habittracker.data.local.entity.*
import com.aura.habittracker.domain.model.*

fun HabitEntity.toDomain(
    categoryName: String = "General",
    categoryColor: String = "#6366F1",
    isCompletedToday: Boolean = false,
    currentProgress: Double = 0.0,
    currentStreak: Int = 0,
    bestStreak: Int = 0
): Habit {
    return Habit(
        id = id,
        title = title,
        description = description,
        categoryId = categoryId,
        categoryName = categoryName,
        categoryColor = categoryColor,
        frequencyType = frequencyType,
        targetDays = targetDays,
        timesPerWeek = timesPerWeek,
        targetValue = targetValue,
        unit = unit,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        reminderEnabled = reminderEnabled,
        colorHex = colorHex,
        iconName = iconName,
        timeOfDay = timeOfDay,
        isArchived = isArchived,
        createdAt = createdAt,
        isCompletedToday = isCompletedToday,
        currentProgress = currentProgress,
        currentStreak = currentStreak,
        bestStreak = bestStreak
    )
}

fun Habit.toEntity(): HabitEntity {
    return HabitEntity(
        id = id,
        title = title,
        description = description,
        categoryId = categoryId,
        frequencyType = frequencyType,
        targetDays = targetDays,
        timesPerWeek = timesPerWeek,
        targetValue = targetValue,
        unit = unit,
        reminderHour = reminderHour,
        reminderMinute = reminderMinute,
        reminderEnabled = reminderEnabled,
        colorHex = colorHex,
        iconName = iconName,
        timeOfDay = timeOfDay,
        isArchived = isArchived,
        createdAt = createdAt
    )
}

fun CategoryEntity.toDomain(): Category {
    return Category(
        id = id,
        name = name,
        colorHex = colorHex,
        iconName = iconName,
        sortOrder = sortOrder
    )
}

fun Category.toEntity(): CategoryEntity {
    return CategoryEntity(
        id = id,
        name = name,
        colorHex = colorHex,
        iconName = iconName,
        sortOrder = sortOrder
    )
}

fun CompletionEntity.toDomain(): HabitCompletion {
    return HabitCompletion(
        id = id,
        habitId = habitId,
        date = date,
        timestamp = timestamp,
        value = value,
        notes = notes
    )
}

fun HabitCompletion.toEntity(): CompletionEntity {
    return CompletionEntity(
        id = id,
        habitId = habitId,
        date = date,
        timestamp = timestamp,
        value = value,
        notes = notes
    )
}

fun JournalEntity.toDomain(): JournalEntry {
    return JournalEntry(
        id = id,
        date = date,
        mood = mood,
        energyLevel = energyLevel,
        title = title,
        reflectionText = reflectionText,
        gratitudeText = gratitudeText,
        linkedHabitIds = linkedHabitIds,
        createdAt = createdAt
    )
}

fun JournalEntry.toEntity(): JournalEntity {
    return JournalEntity(
        id = id,
        date = date,
        mood = mood,
        energyLevel = energyLevel,
        title = title,
        reflectionText = reflectionText,
        gratitudeText = gratitudeText,
        linkedHabitIds = linkedHabitIds,
        createdAt = createdAt
    )
}

fun UserSettingsEntity.toDomain(): UserSettings {
    return UserSettings(
        id = id,
        themeMode = themeMode,
        dynamicColor = dynamicColor,
        primaryAccentHex = primaryAccentHex,
        notificationsEnabled = notificationsEnabled,
        soundEnabled = soundEnabled,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        dailyDigestEnabled = dailyDigestEnabled,
        dailyDigestTimeHour = dailyDigestTimeHour,
        dailyDigestTimeMinute = dailyDigestTimeMinute,
        firstDayOfWeek = firstDayOfWeek,
        userName = userName
    )
}

fun UserSettings.toEntity(): UserSettingsEntity {
    return UserSettingsEntity(
        id = id,
        themeMode = themeMode,
        dynamicColor = dynamicColor,
        primaryAccentHex = primaryAccentHex,
        notificationsEnabled = notificationsEnabled,
        soundEnabled = soundEnabled,
        hapticFeedbackEnabled = hapticFeedbackEnabled,
        dailyDigestEnabled = dailyDigestEnabled,
        dailyDigestTimeHour = dailyDigestTimeHour,
        dailyDigestTimeMinute = dailyDigestTimeMinute,
        firstDayOfWeek = firstDayOfWeek,
        userName = userName
    )
}

fun AchievementEntity.toDomain(): Achievement {
    return Achievement(
        id = id,
        code = code,
        title = title,
        description = description,
        iconName = iconName,
        unlockedAt = unlockedAt,
        currentProgress = currentProgress,
        targetProgress = targetProgress,
        category = category
    )
}

fun Achievement.toEntity(): AchievementEntity {
    return AchievementEntity(
        id = id,
        code = code,
        title = title,
        description = description,
        iconName = iconName,
        unlockedAt = unlockedAt,
        currentProgress = currentProgress,
        targetProgress = targetProgress,
        category = category
    )
}
