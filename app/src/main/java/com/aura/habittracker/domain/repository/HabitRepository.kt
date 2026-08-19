package com.aura.habittracker.domain.repository

import com.aura.habittracker.domain.model.Category
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.model.HabitCompletion
import kotlinx.coroutines.flow.Flow

interface HabitRepository {
    fun getAllHabits(): Flow<List<Habit>>
    fun getHabitsForDate(date: String): Flow<List<Habit>>
    fun getHabitById(id: Long): Flow<Habit?>
    fun getHabitsByCategory(categoryId: Long): Flow<List<Habit>>
    suspend fun insertHabit(habit: Habit): Long
    suspend fun updateHabit(habit: Habit)
    suspend fun deleteHabit(habit: Habit)
    suspend fun archiveHabit(habitId: Long, isArchived: Boolean)

    // Categories
    fun getAllCategories(): Flow<List<Category>>
    suspend fun insertCategory(category: Category): Long
    suspend fun deleteCategory(categoryId: Long)

    // Completions / Check-ins
    fun getCompletionsForDate(date: String): Flow<List<HabitCompletion>>
    fun getCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>>
    fun getAllCompletions(): Flow<List<HabitCompletion>>
    suspend fun toggleHabitCompletion(habitId: Long, date: String, value: Double = 1.0): Boolean
    suspend fun setHabitProgress(habitId: Long, date: String, value: Double)
    suspend fun deleteCompletion(habitId: Long, date: String)
}
