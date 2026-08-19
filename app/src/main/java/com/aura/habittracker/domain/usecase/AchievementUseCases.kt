package com.aura.habittracker.domain.usecase

import com.aura.habittracker.domain.model.Achievement
import com.aura.habittracker.domain.repository.AchievementRepository
import kotlinx.coroutines.flow.Flow

class GetAchievementsUseCase(
    private val achievementRepository: AchievementRepository
) {
    operator fun invoke(): Flow<List<Achievement>> = achievementRepository.getAllAchievements()
}

class CheckAchievementsUseCase(
    private val achievementRepository: AchievementRepository
) {
    suspend operator fun invoke() = achievementRepository.checkAndUnlockAchievements()
}
