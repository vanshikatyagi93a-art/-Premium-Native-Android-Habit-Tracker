package com.aura.habittracker.data.local.dao

import androidx.room.*
import com.aura.habittracker.data.local.entity.StatisticsCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StatisticsDao {
    @Query("SELECT * FROM statistics_cache WHERE habitId = :habitId LIMIT 1")
    fun getStatsForHabit(habitId: Long): Flow<StatisticsCacheEntity?>

    @Query("SELECT * FROM statistics_cache")
    fun getAllCachedStats(): Flow<List<StatisticsCacheEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(stats: StatisticsCacheEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(statsList: List<StatisticsCacheEntity>)

    @Query("DELETE FROM statistics_cache WHERE habitId = :habitId")
    suspend fun deleteForHabit(habitId: Long)

    @Query("DELETE FROM statistics_cache")
    suspend fun deleteAll()
}
