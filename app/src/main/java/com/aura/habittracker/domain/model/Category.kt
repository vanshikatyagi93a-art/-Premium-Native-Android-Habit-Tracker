package com.aura.habittracker.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Category(
    val id: Long = 0,
    val name: String,
    val colorHex: String,
    val iconName: String,
    val sortOrder: Int = 0
)

val DefaultCategories = listOf(
    Category(1, "Mindfulness", "#8B5CF6", "self_improvement", 1),
    Category(2, "Fitness & Health", "#10B981", "fitness_center", 2),
    Category(3, "Learning & Growth", "#3B82F6", "menu_book", 3),
    Category(4, "Productivity", "#F59E0B", "bolt", 4),
    Category(5, "Nutrition & Water", "#06B6D4", "water_drop", 5),
    Category(6, "Sleep & Rest", "#6366F1", "bedtime", 6)
)
