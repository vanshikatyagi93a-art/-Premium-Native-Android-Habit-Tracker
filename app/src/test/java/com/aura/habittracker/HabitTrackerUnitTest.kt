package com.aura.habittracker

import com.aura.habittracker.domain.model.FrequencyType
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.model.Mood
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitTrackerUnitTest {

    @Test
    fun habitCreation_hasValidDefaults() {
        val habit = Habit(
            id = 1,
            title = "Morning Meditation",
            frequencyType = FrequencyType.DAILY,
            targetValue = 10.0,
            unit = "mins"
        )

        assertEquals("Morning Meditation", habit.title)
        assertEquals(FrequencyType.DAILY, habit.frequencyType)
        assertFalse(habit.isArchived)
        assertEquals(0, habit.currentStreak)
    }

    @Test
    fun moodEnum_hasValidEmojis() {
        assertEquals("😄", Mood.EXCELLENT.emoji)
        assertEquals("😊", Mood.GOOD.emoji)
        assertEquals("😐", Mood.NEUTRAL.emoji)
        assertEquals("😔", Mood.LOW.emoji)
        assertEquals("😫", Mood.EXHAUSTED.emoji)
    }
}
