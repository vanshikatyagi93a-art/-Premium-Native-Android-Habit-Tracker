package com.aura.habittracker.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "statistics_cache",
    indices = [
        Index(value = ["habitId"], unique = true)
    ]
)
data class StatisticsCacheEntity(
    @PrimaryKey
    val habitId: Long,
    val currentStreak: Int = 0,
    val bestStreak: Int = 0,
    val totalCompletions: Int = 0,
    val completionRate: Float = 0f,
    val lastCalculated: Long = System.currentTimeMillis()
)
