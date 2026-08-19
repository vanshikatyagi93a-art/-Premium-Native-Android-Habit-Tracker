package com.aura.habittracker.data.repository

import com.aura.habittracker.data.local.dao.*
import com.aura.habittracker.data.mapper.toDomain
import com.aura.habittracker.data.mapper.toEntity
import com.aura.habittracker.domain.model.*
import com.aura.habittracker.domain.repository.BackupRepository
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupRepositoryImpl @Inject constructor(
    private val habitDao: HabitDao,
    private val categoryDao: CategoryDao,
    private val completionDao: CompletionDao,
    private val journalDao: JournalDao,
    private val settingsDao: SettingsDao,
    private val achievementDao: AchievementDao
) : BackupRepository {

    private val gson: Gson = GsonBuilder().setPrettyPrinting().create()

    override suspend fun exportDataToJson(): String = withContext(Dispatchers.IO) {
        val habits = habitDao.getAllHabitsList().map { it.toDomain() }
        val categories = categoryDao.getAllCategoriesList().map { it.toDomain() }
        val completions = completionDao.getAllCompletionsList().map { it.toDomain() }
        val journals = journalDao.getAllJournalEntriesList().map { it.toDomain() }
        val settings = settingsDao.getUserSettingsDirect()?.toDomain() ?: UserSettings()
        val achievements = achievementDao.getAllAchievementsList().map { it.toDomain() }

        val backup = BackupData(
            version = 1,
            exportedAt = System.currentTimeMillis(),
            appVersion = "1.0.0",
            habits = habits,
            categories = categories,
            completions = completions,
            journalEntries = journals,
            settings = settings,
            achievements = achievements
        )

        gson.toJson(backup)
    }

    override suspend fun importDataFromJson(jsonString: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val backup = gson.fromJson(jsonString, BackupData::class.java)
            if (backup != null) {
                // Clear existing
                clearAllData()

                // Insert Categories
                if (backup.categories.isNotEmpty()) {
                    categoryDao.insertCategories(backup.categories.map { it.toEntity() })
                }
                // Insert Habits
                if (backup.habits.isNotEmpty()) {
                    habitDao.insertHabits(backup.habits.map { it.toEntity() })
                }
                // Insert Completions
                if (backup.completions.isNotEmpty()) {
                    completionDao.insertCompletions(backup.completions.map { it.toEntity() })
                }
                // Insert Journals
                if (backup.journalEntries.isNotEmpty()) {
                    journalDao.insertAll(backup.journalEntries.map { it.toEntity() })
                }
                // Insert Settings
                settingsDao.insertOrUpdate(backup.settings.toEntity())
                // Insert Achievements
                if (backup.achievements.isNotEmpty()) {
                    backup.achievements.forEach {
                        achievementDao.insertAchievement(it.toEntity())
                    }
                }

                Result.success(true)
            } else {
                Result.failure(IllegalArgumentException("Invalid backup format"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun populateSampleData() = withContext(Dispatchers.IO) {
        // Seed standard categories
        categoryDao.insertCategories(DefaultCategories.map { it.toEntity() })

        // Sample Habits
        val sampleHabits = listOf(
            Habit(
                title = "Morning Meditation",
                description = "10 minutes of mindful breathing and stillness",
                categoryId = 1,
                frequencyType = FrequencyType.DAILY,
                targetValue = 10.0,
                unit = "mins",
                reminderHour = 7,
                reminderMinute = 30,
                reminderEnabled = true,
                colorHex = "#8B5CF6",
                iconName = "self_improvement",
                timeOfDay = HabitTimeOfDay.MORNING
            ),
            Habit(
                title = "Hydration Goal",
                description = "Drink at least 2.5L of pure water throughout the day",
                categoryId = 5,
                frequencyType = FrequencyType.DAILY,
                targetValue = 2500.0,
                unit = "ml",
                reminderHour = 10,
                reminderMinute = 0,
                reminderEnabled = true,
                colorHex = "#06B6D4",
                iconName = "water_drop",
                timeOfDay = HabitTimeOfDay.ANYTIME
            ),
            Habit(
                title = "Strength & Movement",
                description = "45 mins resistance workout or HIIT session",
                categoryId = 2,
                frequencyType = FrequencyType.DAILY,
                targetValue = 45.0,
                unit = "mins",
                reminderHour = 17,
                reminderMinute = 30,
                reminderEnabled = true,
                colorHex = "#10B981",
                iconName = "fitness_center",
                timeOfDay = HabitTimeOfDay.AFTERNOON
            ),
            Habit(
                title = "Read 20 Pages",
                description = "Non-fiction, philosophy, or architecture book",
                categoryId = 3,
                frequencyType = FrequencyType.DAILY,
                targetValue = 20.0,
                unit = "pages",
                reminderHour = 21,
                reminderMinute = 0,
                reminderEnabled = true,
                colorHex = "#3B82F6",
                iconName = "menu_book",
                timeOfDay = HabitTimeOfDay.EVENING
            ),
            Habit(
                title = "Nightly Digital Sunset",
                description = "No screens 45 minutes before sleep",
                categoryId = 6,
                frequencyType = FrequencyType.DAILY,
                targetValue = 1.0,
                unit = "session",
                reminderHour = 22,
                reminderMinute = 15,
                reminderEnabled = true,
                colorHex = "#6366F1",
                iconName = "bedtime",
                timeOfDay = HabitTimeOfDay.EVENING
            )
        )

        val insertedIds = mutableListOf<Long>()
        sampleHabits.forEach {
            val id = habitDao.insertHabit(it.toEntity())
            insertedIds.add(id)
        }

        // Seed completions for the past 14 days to generate realistic streaks and heatmaps
        val today = LocalDate.now()
        val completions = mutableListOf<CompletionEntity>()
        for (dayOffset in 0..13) {
            val dateStr = today.minusDays(dayOffset.toLong()).format(DateTimeFormatter.ISO_DATE)
            insertedIds.forEachIndexed { index, habitId ->
                // Simulate reasonable completion pattern
                if ((dayOffset + index) % 4 != 0) {
                    completions.add(
                        CompletionEntity(
                            habitId = habitId,
                            date = dateStr,
                            timestamp = System.currentTimeMillis() - (dayOffset * 86400000L),
                            value = 1.0
                        )
                    )
                }
            }
        }
        completionDao.insertCompletions(completions)

        // Seed sample journal entries
        val sampleJournals = listOf(
            JournalEntry(
                date = today.format(DateTimeFormatter.ISO_DATE),
                mood = Mood.EXCELLENT,
                energyLevel = 5,
                title = "Incredible Clarity & Energy",
                reflectionText = "Focused on deep work for 4 hours without distraction. The morning meditation set the exact tone needed for today.",
                gratitudeText = "Grateful for peaceful morning routines and good coffee.",
                linkedHabitIds = listOf(insertedIds[0], insertedIds[2])
            ),
            JournalEntry(
                date = today.minusDays(1).format(DateTimeFormatter.ISO_DATE),
                mood = Mood.GOOD,
                energyLevel = 4,
                title = "Steady Progress & Reading",
                reflectionText = "Finished a key chapter on reactive state management in Kotlin. Felt energized after the workout.",
                gratitudeText = "Grateful for health, curiosity, and supportive friends.",
                linkedHabitIds = listOf(insertedIds[1], insertedIds[3])
            )
        )
        sampleJournals.forEach {
            journalDao.insertOrUpdate(it.toEntity())
        }

        // Update achievements
        achievementDao.insertInitialAchievements(PredefinedAchievements.map { it.toEntity() })
    }

    override suspend fun clearAllData() = withContext(Dispatchers.IO) {
        completionDao.deleteAllCompletions()
        habitDao.deleteAllHabits()
        journalDao.deleteAll()
        categoryDao.deleteAllCategories()
    }
}
