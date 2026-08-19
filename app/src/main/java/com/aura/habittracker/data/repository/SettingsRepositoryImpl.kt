package com.aura.habittracker.data.repository

import com.aura.habittracker.data.local.dao.SettingsDao
import com.aura.habittracker.data.mapper.toDomain
import com.aura.habittracker.data.mapper.toEntity
import com.aura.habittracker.domain.model.UserSettings
import com.aura.habittracker.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val settingsDao: SettingsDao
) : SettingsRepository {

    override fun getUserSettings(): Flow<UserSettings> {
        return settingsDao.getUserSettings().map { entity ->
            entity?.toDomain() ?: UserSettings()
        }
    }

    override suspend fun updateSettings(settings: UserSettings) {
        settingsDao.insertOrUpdate(settings.toEntity())
    }
}
