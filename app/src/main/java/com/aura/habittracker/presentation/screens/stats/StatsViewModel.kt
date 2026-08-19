package com.aura.habittracker.presentation.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aura.habittracker.domain.model.Achievement
import com.aura.habittracker.domain.model.OverallStats
import com.aura.habittracker.domain.usecase.GetAchievementsUseCase
import com.aura.habittracker.domain.usecase.GetOverallStatsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class StatsUiState(
    val stats: OverallStats = OverallStats(),
    val achievements: List<Achievement> = emptyList(),
    val isLoading: Boolean = false
)

@HiltViewModel
class StatsViewModel @Inject constructor(
    private val getOverallStatsUseCase: GetOverallStatsUseCase,
    private val getAchievementsUseCase: GetAchievementsUseCase
) : ViewModel() {

    val uiState: StateFlow<StatsUiState> = combine(
        getOverallStatsUseCase(),
        getAchievementsUseCase()
    ) { stats, achievements ->
        StatsUiState(
            stats = stats,
            achievements = achievements,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = StatsUiState(isLoading = true)
    )
}
