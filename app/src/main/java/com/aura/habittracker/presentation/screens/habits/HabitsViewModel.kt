package com.aura.habittracker.presentation.screens.habits

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aura.habittracker.domain.model.Category
import com.aura.habittracker.domain.model.Habit
import com.aura.habittracker.domain.usecase.*
import com.aura.habittracker.notification.AlarmScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class HabitsUiState(
    val habits: List<Habit> = emptyList(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedCategoryId: Long? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class HabitsViewModel @Inject constructor(
    private val getHabitsForDateUseCase: GetHabitsForDateUseCase,
    private val saveHabitUseCase: SaveHabitUseCase,
    private val deleteHabitUseCase: DeleteHabitUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedCategoryId = MutableStateFlow<Long?>(null)

    val uiState: StateFlow<HabitsUiState> = combine(
        getHabitsForDateUseCase(),
        getCategoriesUseCase(),
        _searchQuery,
        _selectedCategoryId
    ) { habits, categories, query, categoryId ->
        val filtered = habits.filter { habit ->
            val matchesCategory = categoryId == null || habit.categoryId == categoryId
            val matchesQuery = query.isBlank() || habit.title.contains(query, ignoreCase = true) ||
                    habit.description.contains(query, ignoreCase = true)
            matchesCategory && matchesQuery
        }

        HabitsUiState(
            habits = filtered,
            categories = categories,
            searchQuery = query,
            selectedCategoryId = categoryId,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = HabitsUiState(isLoading = true)
    )

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onCategorySelect(categoryId: Long?) {
        _selectedCategoryId.value = if (_selectedCategoryId.value == categoryId) null else categoryId
    }

    fun saveHabit(habit: Habit) {
        viewModelScope.launch {
            val id = saveHabitUseCase(habit)
            val updated = habit.copy(id = id)
            if (updated.reminderEnabled) {
                alarmScheduler.scheduleHabitReminder(updated)
            } else {
                alarmScheduler.cancelHabitReminder(updated.id)
            }
        }
    }

    fun deleteHabit(habit: Habit) {
        viewModelScope.launch {
            deleteHabitUseCase(habit)
            alarmScheduler.cancelHabitReminder(habit.id)
        }
    }
}
