package com.aura.habittracker.domain.usecase

import com.aura.habittracker.domain.model.CategoryStat
import com.aura.habittracker.domain.model.DailyCompletionStat
import com.aura.habittracker.domain.model.OverallStats
import com.aura.habittracker.domain.repository.HabitRepository
import com.aura.habittracker.domain.repository.JournalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import java.time.format.DateTimeFormatter

class GetOverallStatsUseCase(
    private val habitRepository: HabitRepository,
    private val journalRepository: JournalRepository
) {
    operator fun invoke(): Flow<OverallStats> {
        return combine(
            habitRepository.getAllHabits(),
            habitRepository.getAllCompletions(),
            habitRepository.getAllCategories(),
            journalRepository.getAllJournalEntries()
        ) { habits, completions, categories, journals ->
            val activeHabits = habits.filter { !it.isArchived }
            val totalActive = activeHabits.size
            val totalCompletions = completions.size

            // Past 30 days statistics
            val today = LocalDate.now()
            val past30Days = (0..29).map { today.minusDays(it.toLong()) }.reversed()
            val completionsByDate = completions.groupBy { it.date }

            val dailyStats = past30Days.map { date ->
                val dateStr = date.format(DateTimeFormatter.ISO_DATE)
                val compCount = completionsByDate[dateStr]?.size ?: 0
                val dueCount = maxOf(1, totalActive)
                val rate = (compCount.toFloat() / dueCount).coerceIn(0f, 1f)
                DailyCompletionStat(
                    date = dateStr,
                    totalHabitsDue = dueCount,
                    completedHabits = compCount,
                    completionRate = rate
                )
            }

            val past7Days = dailyStats.takeLast(7)
            val weeklyRate = if (past7Days.isNotEmpty()) past7Days.map { it.completionRate }.average().toFloat() else 0f
            val monthlyRate = if (dailyStats.isNotEmpty()) dailyStats.map { it.completionRate }.average().toFloat() else 0f

            // Category breakdown
            val completionsByHabit = completions.groupBy { it.habitId }
            val habitMap = habits.associateBy { it.id }

            val categoryStats = categories.map { category ->
                val catHabits = activeHabits.filter { it.categoryId == category.id }
                val catCompletions = catHabits.sumOf { h -> completionsByHabit[h.id]?.size ?: 0 }
                val expected = maxOf(1, catHabits.size * 30)
                val rate = (catCompletions.toFloat() / expected).coerceIn(0f, 1f)

                CategoryStat(
                    categoryId = category.id,
                    categoryName = category.name,
                    colorHex = category.colorHex,
                    totalHabits = catHabits.size,
                    totalCompletions = catCompletions,
                    completionRate = rate
                )
            }

            OverallStats(
                totalActiveHabits = totalActive,
                totalCompletionsAllTime = totalCompletions,
                currentBestStreak = calculateGlobalBestStreak(completions.map { it.date }),
                overallCompletionRate = monthlyRate,
                weeklyCompletionRate = weeklyRate,
                monthlyCompletionRate = monthlyRate,
                totalJournalEntries = journals.size,
                categoryBreakdown = categoryStats,
                past30DaysStats = dailyStats
            )
        }
    }

    private fun calculateGlobalBestStreak(dates: List<String>): Int {
        if (dates.isEmpty()) return 0
        val uniqueDays = dates.distinct().map { LocalDate.parse(it) }.sorted()
        var maxStreak = 1
        var tempStreak = 1
        for (i in 1 until uniqueDays.size) {
            if (uniqueDays[i] == uniqueDays[i - 1].plusDays(1)) {
                tempStreak++
            } else if (uniqueDays[i] != uniqueDays[i - 1]) {
                tempStreak = 1
            }
            if (tempStreak > maxStreak) {
                maxStreak = tempStreak
            }
        }
        return maxStreak
    }
}
