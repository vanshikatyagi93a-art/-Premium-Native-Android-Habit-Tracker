package com.aura.habittracker.presentation.screens.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aura.habittracker.domain.model.DailyCompletionStat
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.usecase.GetHabitsForDateUseCase
import com.aura.habittracker.domain.usecase.GetOverallStatsUseCase
import com.aura.habittracker.domain.usecase.ToggleHabitCompletionUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class CalendarUiState(
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_DATE),
    val dailyStats: List<DailyCompletionStat> = emptyList(),
    val habitsForSelectedDate: List<Habit> = emptyList(),
    val completedCount: Int = 0,
    val totalCount: Int = 0,
    val isLoading: Boolean = false
)

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getOverallStatsUseCase: GetOverallStatsUseCase,
    private val getHabitsForDateUseCase: GetHabitsForDateUseCase,
    private val toggleHabitCompletionUseCase: ToggleHabitCompletionUseCase
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_DATE))

    val uiState: StateFlow<CalendarUiState> = combine(
        getOverallStatsUseCase(),
        _selectedDate.flatMapLatest { date -> getHabitsForDateUseCase(date) },
        _selectedDate
    ) { stats, habits, selectedDate ->
        CalendarUiState(
            selectedDate = selectedDate,
            dailyStats = stats.past30DaysStats,
            habitsForSelectedDate = habits,
            completedCount = habits.count { it.isCompletedToday },
            totalCount = habits.size,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState(isLoading = true)
    )

    fun onDateSelected(date: String) {
        _selectedDate.value = date
    }

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch {
            toggleHabitCompletionUseCase(habit.id, _selectedDate.value)
        }
    }
}
