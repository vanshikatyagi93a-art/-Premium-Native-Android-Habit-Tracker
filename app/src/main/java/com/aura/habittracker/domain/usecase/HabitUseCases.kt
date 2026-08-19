package com.aura.habittracker.domain.usecase

import com.aura.habittracker.domain.model.Category
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.repository.HabitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GetHabitsForDateUseCase(
    private val habitRepository: HabitRepository
) {
    operator fun invoke(date: String = LocalDate.now().format(DateTimeFormatter.ISO_DATE)): Flow<List<Habit>> {
        return combine(
            habitRepository.getAllHabits(),
            habitRepository.getCompletionsForDate(date),
            habitRepository.getAllCompletions()
        ) { habits, todayCompletions, allCompletions ->
            val completionMap = todayCompletions.associateBy { it.habitId }
            val allCompletionsByHabit = allCompletions.groupBy { it.habitId }

            habits.filter { !it.isArchived }.map { habit ->
                val todayComp = completionMap[habit.id]
                val isCompleted = todayComp != null && todayComp.value >= habit.targetValue
                val currentProg = todayComp?.value ?: 0.0

                // Calculate streaks
                val habitLogs = allCompletionsByHabit[habit.id] ?: emptyList()
                val streaks = calculateStreak(habitLogs.map { it.date })

                habit.copy(
                    isCompletedToday = isCompleted,
                    currentProgress = currentProg,
                    currentStreak = streaks.first,
                    bestStreak = streaks.second
                )
            }
        }
    }

    private fun calculateStreak(dates: List<String>): Pair<Int, Int> {
        if (dates.isEmpty()) return Pair(0, 0)
        val sortedDates = dates.distinct().sortedDescending()
        var currentStreak = 0
        var maxStreak = 0
        var tempStreak = 0

        var checkDate = LocalDate.now()
        val todayStr = checkDate.format(DateTimeFormatter.ISO_DATE)
        val yesterdayStr = checkDate.minusDays(1).format(DateTimeFormatter.ISO_DATE)

        // Check if completed today or yesterday to continue current streak
        val hasToday = sortedDates.contains(todayStr)
        val hasYesterday = sortedDates.contains(yesterdayStr)

        if (hasToday || hasYesterday) {
            var iterDate = if (hasToday) checkDate else checkDate.minusDays(1)
            while (sortedDates.contains(iterDate.format(DateTimeFormatter.ISO_DATE))) {
                currentStreak++
                iterDate = iterDate.minusDays(1)
            }
        }

        // Calculate best all-time streak
        val dateObjects = sortedDates.map { LocalDate.parse(it) }.sorted()
        if (dateObjects.isNotEmpty()) {
            tempStreak = 1
            maxStreak = 1
            for (i in 1 until dateObjects.size) {
                if (dateObjects[i] == dateObjects[i - 1].plusDays(1)) {
                    tempStreak++
                } else if (dateObjects[i] != dateObjects[i - 1]) {
                    tempStreak = 1
                }
                if (tempStreak > maxStreak) {
                    maxStreak = tempStreak
                }
            }
        }

        return Pair(currentStreak, maxOf(currentStreak, maxStreak))
    }
}

class ToggleHabitCompletionUseCase(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habitId: Long, date: String = LocalDate.now().format(DateTimeFormatter.ISO_DATE)): Boolean {
        return habitRepository.toggleHabitCompletion(habitId, date)
    }
}

class SaveHabitUseCase(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habit: Habit): Long {
        return if (habit.id == 0L) {
            habitRepository.insertHabit(habit)
        } else {
            habitRepository.updateHabit(habit)
            habit.id
        }
    }
}

class DeleteHabitUseCase(
    private val habitRepository: HabitRepository
) {
    suspend operator fun invoke(habit: Habit) {
        habitRepository.deleteHabit(habit)
    }
}

class GetCategoriesUseCase(
    private val habitRepository: HabitRepository
) {
    operator fun invoke(): Flow<List<Category>> = habitRepository.getAllCategories()
}
