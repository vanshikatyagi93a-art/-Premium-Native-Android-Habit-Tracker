package com.aura.habittracker.domain.repository

import com.aura.habittracker.domain.model.Achievement
import kotlinx.coroutines.flow.Flow

interface AchievementRepository {
    fun getAllAchievements(): Flow<List<Achievement>>
    suspend fun updateAchievementProgress(code: String, progress: Int): Boolean
    suspend fun checkAndUnlockAchievements()
}
