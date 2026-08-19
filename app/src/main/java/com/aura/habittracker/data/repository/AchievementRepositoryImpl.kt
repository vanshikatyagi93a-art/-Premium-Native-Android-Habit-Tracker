package com.aura.habittracker.data.repository

import com.aura.habittracker.data.local.dao.AchievementDao
import com.aura.habittracker.data.local.dao.CompletionDao
import com.aura.habittracker.data.local.dao.HabitDao
import com.aura.habittracker.data.local.dao.JournalDao
import com.aura.habittracker.data.mapper.toDomain
import com.aura.habittracker.domain.model.Achievement
import com.aura.habittracker.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AchievementRepositoryImpl @Inject constructor(
    private val achievementDao: AchievementDao,
    private val habitDao: HabitDao,
    private val completionDao: CompletionDao,
    private val journalDao: JournalDao
) : AchievementRepository {

    override fun getAllAchievements(): Flow<List<Achievement>> {
        return achievementDao.getAllAchievements().map { list ->
            list.map { it.toDomain() }
        }
    }

    override suspend fun updateAchievementProgress(code: String, progress: Int): Boolean {
        val entity = achievementDao.getAchievementByCode(code) ?: return false
        val isNewlyUnlocked = entity.unlockedAt == null && progress >= entity.targetProgress
        val updated = entity.copy(
            currentProgress = minOf(progress, entity.targetProgress),
            unlockedAt = if (isNewlyUnlocked) System.currentTimeMillis() else entity.unlockedAt
        )
        achievementDao.updateAchievement(updated)
        return isNewlyUnlocked
    }

    override suspend fun checkAndUnlockAchievements() {
        val completions = completionDao.getAllCompletionsList()
        val habits = habitDao.getAllHabitsList().filter { !it.isArchived }
        val journals = journalDao.getAllJournalEntriesList()

        // 1. FIRST_STEP
        if (completions.isNotEmpty()) {
            updateAchievementProgress("FIRST_STEP", 1)
        }

        // 2. STREAK_3_DAYS, STREAK_7_DAYS, STREAK_30_DAYS
        val maxStreak = calculateMaxConsecutiveDays(completions.map { it.date })
        updateAchievementProgress("STREAK_3_DAYS", maxStreak)
        updateAchievementProgress("STREAK_7_DAYS", maxStreak)
        updateAchievementProgress("STREAK_30_DAYS", maxStreak)

        // 3. HABIT_CREATOR_5
        updateAchievementProgress("HABIT_CREATOR_5", habits.size)

        // 4. JOURNAL_ENTRIES_7
        updateAchievementProgress("JOURNAL_ENTRIES_7", journals.size)
    }

    private fun calculateMaxConsecutiveDays(dates: List<String>): Int {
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
