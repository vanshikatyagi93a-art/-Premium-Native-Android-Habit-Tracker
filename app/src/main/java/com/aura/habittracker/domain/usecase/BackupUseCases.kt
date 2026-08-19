package com.aura.habittracker.domain.usecase

import com.aura.habittracker.domain.repository.BackupRepository

class ExportDataUseCase(
    private val backupRepository: BackupRepository
) {
    suspend operator fun invoke(): String = backupRepository.exportDataToJson()
}

class ImportDataUseCase(
    private val backupRepository: BackupRepository
) {
    suspend operator fun invoke(jsonString: String): Result<Boolean> =
        backupRepository.importDataFromJson(jsonString)
}

class PopulateSampleDataUseCase(
    private val backupRepository: BackupRepository
) {
    suspend operator fun invoke() = backupRepository.populateSampleData()
}

class ClearAllDataUseCase(
    private val backupRepository: BackupRepository
) {
    suspend operator fun invoke() = backupRepository.clearAllData()
}
