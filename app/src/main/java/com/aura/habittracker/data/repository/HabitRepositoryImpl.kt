package com.aura.habittracker.data.repository

import com.aura.habittracker.data.local.dao.CategoryDao
import com.aura.habittracker.data.local.dao.CompletionDao
import com.aura.habittracker.data.local.dao.HabitDao
import com.aura.habittracker.data.local.entity.CompletionEntity
import com.aura.habittracker.data.mapper.toDomain
import com.aura.habittracker.data.mapper.toEntity
import com.aura.habittracker.domain.model.Category
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.model.HabitCompletion
import com.aura.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HabitRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val categoryDao: CategoryDao,
    private val completionDao: CompletionDao
) : HabitRepository {

    override fun getAllHabits(): Flow<List<Habit>> {
        return combine(
            habitDao.getAllHabits(),
            categoryDao.getAllCategories()
        ) { habitEntities, categoryEntities ->
            val categoryMap = categoryEntities.associateBy { it.id }
            habitEntities.map { entity ->
                val category = categoryMap[entity.categoryId]
                entity.toDomain(
                    categoryName = category?.name ?: "General",
                    categoryColor = category?.colorHex ?: "#6366F1"
                )
            }
        }
    }

    override fun getHabitsForDate(date: String): Flow<List<Habit>> {
        return combine(
            habitDao.getAllActiveHabits(),
            categoryDao.getAllCategories(),
            completionDao.getCompletionsForDate(date)
        ) { habitEntities, categoryEntities, completions ->
            val categoryMap = categoryEntities.associateBy { it.id }
            val completionMap = completions.associateBy { it.habitId }

            habitEntities.map { entity ->
                val category = categoryMap[entity.categoryId]
                val completion = completionMap[entity.id]
                val isCompleted = completion != null && completion.value >= entity.targetValue
                val progress = completion?.value ?: 0.0

                entity.toDomain(
                    categoryName = category?.name ?: "General",
                    categoryColor = category?.colorHex ?: "#6366F1",
                    isCompletedToday = isCompleted,
                    currentProgress = progress
                )
            }
        }
    }

    override fun getHabitById(id: Long): Flow<Habit?> {
        return combine(
            habitDao.getHabitById(id),
            categoryDao.getAllCategories()
        ) { entity, categories ->
            entity?.let {
                val cat = categories.find { c -> c.id == it.categoryId }
                it.toDomain(
                    categoryName = cat?.name ?: "General",
                    categoryColor = cat?.colorHex ?: "#6366F1"
                )
            }
        }
    }

    override fun getHabitsByCategory(categoryId: Long): Flow<List<Habit>> {
        return habitDao.getHabitsByCategory(categoryId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun insertHabit(habit: Habit): Long {
        return habitDao.insertHabit(habit.toEntity())
    }

    override suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit.toEntity())
    }

    override suspend fun deleteHabit(habit: Habit) {
        habitDao.deleteHabit(habit.toEntity())
    }

    override suspend fun archiveHabit(habitId: Long, isArchived: Boolean) {
        habitDao.setArchivedStatus(habitId, isArchived)
    }

    override fun getAllCategories(): Flow<List<Category>> {
        return categoryDao.getAllCategories().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun insertCategory(category: Category): Long {
        return categoryDao.insertCategory(category.toEntity())
    }

    override suspend fun deleteCategory(categoryId: Long) {
        categoryDao.deleteCategoryById(categoryId)
    }

    override fun getCompletionsForDate(date: String): Flow<List<HabitCompletion>> {
        return completionDao.getCompletionsForDate(date).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getCompletionsForHabit(habitId: Long): Flow<List<HabitCompletion>> {
        return completionDao.getCompletionsForHabit(habitId).map { list ->
            list.map { it.toDomain() }
        }
    }

    override fun getAllCompletions(): Flow<List<HabitCompletion>> {
        return completionDao.getAllCompletions().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun toggleHabitCompletion(habitId: Long, date: String, value: Double): Boolean {
        val existing = completionDao.getCompletion(habitId, date)
        return if (existing != null) {
            completionDao.deleteCompletion(habitId, date)
            false
        } else {
            completionDao.insertCompletion(
                CompletionEntity(
                    habitId = habitId,
                    date = date,
                    timestamp = System.currentTimeMillis(),
                    value = value
                )
            )
            true
        }
    }

    override suspend fun setHabitProgress(habitId: Long, date: String, value: Double) {
        if (value <= 0.0) {
            completionDao.deleteCompletion(habitId, date)
        } else {
            completionDao.insertCompletion(
                CompletionEntity(
                    habitId = habitId,
                    date = date,
                    timestamp = System.currentTimeMillis(),
                    value = value
                )
            )
        }
    }

    override suspend fun deleteCompletion(habitId: Long, date: String) {
        completionDao.deleteCompletion(habitId, date)
    }
}
