package com.aura.habittracker.di

import android.content.Context
import com.aura.habittracker.domain.repository.*
import com.aura.habittracker.domain.usecase.*
import com.aura.habittracker.notification.AlarmScheduler
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideAlarmScheduler(@ApplicationContext context: Context): AlarmScheduler {
        return AlarmScheduler(context)
    }

    // UseCases
    @Provides
    @Singleton
    fun provideGetHabitsForDateUseCase(habitRepository: HabitRepository): GetHabitsForDateUseCase {
        return GetHabitsForDateUseCase(habitRepository)
    }

    @Provides
    @Singleton
    fun provideToggleHabitCompletionUseCase(habitRepository: HabitRepository): ToggleHabitCompletionUseCase {
        return ToggleHabitCompletionUseCase(habitRepository)
    }

    @Provides
    @Singleton
    fun provideSaveHabitUseCase(habitRepository: HabitRepository): SaveHabitUseCase {
        return SaveHabitUseCase(habitRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteHabitUseCase(habitRepository: HabitRepository): DeleteHabitUseCase {
        return DeleteHabitUseCase(habitRepository)
    }

    @Provides
    @Singleton
    fun provideGetCategoriesUseCase(habitRepository: HabitRepository): GetCategoriesUseCase {
        return GetCategoriesUseCase(habitRepository)
    }

    @Provides
    @Singleton
    fun provideGetOverallStatsUseCase(
        habitRepository: HabitRepository,
        journalRepository: JournalRepository
    ): GetOverallStatsUseCase {
        return GetOverallStatsUseCase(habitRepository, journalRepository)
    }

    @Provides
    @Singleton
    fun provideGetJournalEntriesUseCase(journalRepository: JournalRepository): GetJournalEntriesUseCase {
        return GetJournalEntriesUseCase(journalRepository)
    }

    @Provides
    @Singleton
    fun provideGetJournalEntryForDateUseCase(journalRepository: JournalRepository): GetJournalEntryForDateUseCase {
        return GetJournalEntryForDateUseCase(journalRepository)
    }

    @Provides
    @Singleton
    fun provideSaveJournalEntryUseCase(journalRepository: JournalRepository): SaveJournalEntryUseCase {
        return SaveJournalEntryUseCase(journalRepository)
    }

    @Provides
    @Singleton
    fun provideDeleteJournalEntryUseCase(journalRepository: JournalRepository): DeleteJournalEntryUseCase {
        return DeleteJournalEntryUseCase(journalRepository)
    }

    @Provides
    @Singleton
    fun provideExportDataUseCase(backupRepository: BackupRepository): ExportDataUseCase {
        return ExportDataUseCase(backupRepository)
    }

    @Provides
    @Singleton
    fun provideImportDataUseCase(backupRepository: BackupRepository): ImportDataUseCase {
        return ImportDataUseCase(backupRepository)
    }

    @Provides
    @Singleton
    fun providePopulateSampleDataUseCase(backupRepository: BackupRepository): PopulateSampleDataUseCase {
        return PopulateSampleDataUseCase(backupRepository)
    }

    @Provides
    @Singleton
    fun provideClearAllDataUseCase(backupRepository: BackupRepository): ClearAllDataUseCase {
        return ClearAllDataUseCase(backupRepository)
    }

    @Provides
    @Singleton
    fun provideGetAchievementsUseCase(achievementRepository: AchievementRepository): GetAchievementsUseCase {
        return GetAchievementsUseCase(achievementRepository)
    }

    @Provides
    @Singleton
    fun provideCheckAchievementsUseCase(achievementRepository: AchievementRepository): CheckAchievementsUseCase {
        return CheckAchievementsUseCase(achievementRepository)
    }
}
