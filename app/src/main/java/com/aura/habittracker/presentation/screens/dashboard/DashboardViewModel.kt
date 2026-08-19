package com.aura.habittracker.presentation.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aura.habittracker.domain.model.Category
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.usecase.*
import com.aura.habittracker.notification.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class DashboardUiState(
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_DATE),
    val habits: List<Habit> = emptyList(),
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null,
    val isLoading: Boolean = false,
    val completionProgress: Float = 0f,
    val completedHabitsCount: Int = 0,
    val totalHabitsCount: Int = 0,
    val bestCurrentStreak: Int = 0
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val getHabitsForDateUseCase: GetHabitsForDateUseCase,
    private val toggleHabitCompletionUseCase: ToggleHabitCompletionUseCase,
    private val saveHabitUseCase: SaveHabitUseCase,
    private val deleteHabitUseCase: DeleteHabitUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val checkAchievementsUseCase: CheckAchievementsUseCase,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _selectedDate = MutableStateFlow(LocalDate.now().format(DateTimeFormatter.ISO_DATE))
    private val _selectedCategoryId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<DashboardUiState> = combine(
        _selectedDate.flatMapLatest { date -> getHabitsForDateUseCase(date) },
        getCategoriesUseCase(),
        _selectedDate,
        _selectedCategoryId
    ) { habits, categories, selectedDate, selectedCategoryId ->
        val filtered = if (selectedCategoryId != null) {
            habits.filter { it.categoryId == selectedCategoryId }
        } else {
            habits
        }

        val completedCount = habits.count { it.isCompletedToday }
        val totalCount = habits.size
        val progress = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f
        val maxStreak = habits.maxOfOrNull { it.currentStreak } ?: 0

        DashboardUiState(
            selectedDate = selectedDate,
            habits = filtered,
            categories = categories,
            selectedCategoryId = selectedCategoryId,
            completionProgress = progress,
            completedHabitsCount = completedCount,
            totalHabitsCount = totalCount,
            bestCurrentStreak = maxStreak,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardUiState(isLoading = true)
    )

    fun selectDate(date: String) {
        _selectedDate.value = date
    }

    fun selectCategory(categoryId: Long?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
    }

    fun toggleHabit(habit: Habit) {
        viewModelScope.launch {
            toggleHabitCompletionUseCase(habit.id, _selectedDate.value)
            checkAchievementsUseCase()
        }
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            val habitId = saveHabitUseCase(habit)
            val updatedHabit = habit.copy(id = habitId)
            if (updatedHabit.reminderEnabled) {
                alarmScheduler.scheduleHabitReminder(updatedHabit)
            } else {
                alarmScheduler.cancelHabitReminder(updatedHabit.id)
            }
            checkAchievementsUseCase()
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            deleteHabitUseCase(habit)
            alarmScheduler.cancelHabitReminder(habit.id)
        }
    }
}
