package com.aura.habittracker.di

import android.content.Context
import com.aura.habittracker.data.local.AuraDatabase
import com.aura.habittracker.data.local.dao.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAuraDatabase(@ApplicationContext context: Context): AuraDatabase {
        return AuraDatabase.buildDatabase(context)
    }

    @Provides
    fun provideHabitDao(database: AuraDatabase): HabitDao = database.habitDao()

    @Provides
    fun provideCategoryDao(database: AuraDatabase): CategoryDao = database.categoryDao()

    @Provides
    fun provideCompletionDao(database: AuraDatabase): CompletionDao = database.completionDao()

    @Provides
    fun provideJournalDao(database: AuraDatabase): JournalDao = database.journalDao()

    @Provides
    fun provideAchievementDao(database: AuraDatabase): AchievementDao = database.achievementDao()

    @Provides
    fun provideSettingsDao(database: AuraDatabase): SettingsDao = database.settingsDao()

    @Provides
    fun provideStatisticsDao(database: AuraDatabase): StatisticsDao = database.statisticsDao()
}
