package com.aura.habittracker.data.local.converter

import androidx.room.TypeConverter
import com.aura.habittracker.domain.model.FrequencyType
import com.aura.habittracker.domain.model.HabitTimeOfDay
import com.aura.habittracker.domain.model.Mood
import com.aura.habittracker.domain.model.ThemeMode
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class Converters {
    private val gson = Gson()

    @TypeConverter
    fun fromIntList(list: List<Int>?): String {
        return gson.toJson(list ?: emptyList<Int>())
    }

    @TypeConverter
    fun toIntList(json: String?): List<Int> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = object : TypeToken<List<Int>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromLongList(list: List<Long>?): String {
        return gson.toJson(list ?: emptyList<Long>())
    }

    @TypeConverter
    fun toLongList(json: String?): List<Long> {
        if (json.isNullOrEmpty()) return emptyList()
        val type = object : TypeToken<List<Long>>() {}.type
        return try {
            gson.fromJson(json, type)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromFrequencyType(type: FrequencyType?): String {
        return type?.name ?: FrequencyType.DAILY.name
    }

    @TypeConverter
    fun toFrequencyType(name: String?): FrequencyType {
        return try {
            if (name.isNullOrEmpty()) FrequencyType.DAILY else FrequencyType.valueOf(name)
        } catch (e: Exception) {
            FrequencyType.DAILY
        }
    }

    @TypeConverter
    fun fromHabitTimeOfDay(time: HabitTimeOfDay?): String {
        return time?.name ?: HabitTimeOfDay.ANYTIME.name
    }

    @TypeConverter
    fun toHabitTimeOfDay(name: String?): HabitTimeOfDay {
        return try {
            if (name.isNullOrEmpty()) HabitTimeOfDay.ANYTIME else HabitTimeOfDay.valueOf(name)
        } catch (e: Exception) {
            HabitTimeOfDay.ANYTIME
        }
    }

    @TypeConverter
    fun fromMood(mood: Mood?): String {
        return mood?.name ?: Mood.GOOD.name
    }

    @TypeConverter
    fun toMood(name: String?): Mood {
        return try {
            if (name.isNullOrEmpty()) Mood.GOOD else Mood.valueOf(name)
        } catch (e: Exception) {
            Mood.GOOD
        }
    }

    @TypeConverter
    fun fromThemeMode(mode: ThemeMode?): String {
        return mode?.name ?: ThemeMode.SYSTEM.name
    }

    @TypeConverter
    fun toThemeMode(name: String?): ThemeMode {
        return try {
            if (name.isNullOrEmpty()) ThemeMode.SYSTEM else ThemeMode.valueOf(name)
        } catch (e: Exception) {
            ThemeMode.SYSTEM
        }
    }
}
