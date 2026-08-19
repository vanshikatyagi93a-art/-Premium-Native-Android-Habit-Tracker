package com.aura.habittracker.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.aura.habittracker.domain.model.FrequencyType
import com.aura.habittracker.domain.model.HabitTimeOfDay

@Entity(
    tableName = "habits",
    foreignKeys = [
        ForeignKey(
            entity = CategoryEntity::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_DEFAULT
        )
    ],
    indices = [
        Index(value = ["categoryId"]),
        Index(value = ["isArchived"])
    ]
)
data class HabitEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val categoryId: Long = 1,
    val frequencyType: FrequencyType = FrequencyType.DAILY,
    val targetDays: List<Int> = listOf(1, 2, 3, 4, 5, 6, 7),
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
    val createdAt: Long = System.currentTimeMillis()
)
