package com.aura.habittracker.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import com.aura.habittracker.data.local.converter.Converters
import com.aura.habittracker.data.local.dao.*
import com.aura.habittracker.data.local.entity.*
import com.aura.habittracker.domain.model.DefaultCategories
import com.aura.habittracker.domain.model.PredefinedAchievements
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        HabitEntity::class,
        CategoryEntity::class,
        CompletionEntity::class,
        JournalEntity::class,
        UserSettingsEntity::class,
        AchievementEntity::class,
        StatisticsCacheEntity::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AuraDatabase : RoomDatabase() {

    abstract fun habitDao(): HabitDao
    abstract fun categoryDao(): CategoryDao
    abstract fun completionDao(): CompletionDao
    abstract fun journalDao(): JournalDao
    abstract fun achievementDao(): AchievementDao
    abstract fun settingsDao(): SettingsDao
    abstract fun statisticsDao(): StatisticsDao

    companion object {
        const val DATABASE_NAME = "aura_habits.db"

        @Volatile
        private var INSTANCE: AuraDatabase? = null

        fun getInstance(context: Context): AuraDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: buildDatabase(context).also { INSTANCE = it }
            }
        }

        fun buildDatabase(context: Context): AuraDatabase {
            return Room.databaseBuilder(
                context.applicationContext,
                AuraDatabase::class.java,
                DATABASE_NAME
            )
            .fallbackToDestructiveMigration()
            .addCallback(object : Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // Pre-populate with default categories & achievements
                    CoroutineScope(Dispatchers.IO).launch {
                        val database = getInstance(context)
                        // Categories
                        database.categoryDao().insertCategories(
                            DefaultCategories.map {
                                CategoryEntity(
                                    id = it.id,
                                    name = it.name,
                                    colorHex = it.colorHex,
                                    iconName = it.iconName,
                                    sortOrder = it.sortOrder
                                )
                            }
                        )
                        // Achievements
                        database.achievementDao().insertInitialAchievements(
                            PredefinedAchievements.map {
                                AchievementEntity(
                                    id = it.id,
                                    code = it.code,
                                    title = it.title,
                                    description = it.description,
                                    iconName = it.iconName,
                                    targetProgress = it.targetProgress,
                                    category = it.category
                                )
                            }
                        )
                        // Default Settings
                        database.settingsDao().insertOrUpdate(UserSettingsEntity())
                    }
                }
            })
            .build()
        }
    }
}
