package com.aura.habittracker.domain.repository

import com.aura.habittracker.domain.model.BackupData

interface BackupRepository {
    suspend fun exportDataToJson(): String
    suspend fun importDataFromJson(jsonString: String): Result<Boolean>
    suspend fun populateSampleData()
    suspend fun clearAllData()
}
