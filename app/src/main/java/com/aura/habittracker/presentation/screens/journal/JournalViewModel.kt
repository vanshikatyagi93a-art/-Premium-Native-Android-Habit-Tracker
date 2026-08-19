package com.aura.habittracker.presentation.screens.journal

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aura.habittracker.domain.model.JournalEntry
import com.aura.habittracker.domain.model.Mood
import com.aura.habittracker.domain.usecase.CheckAchievementsUseCase
import com.aura.habittracker.domain.usecase.DeleteJournalEntryUseCase
import com.aura.habittracker.domain.usecase.GetJournalEntriesUseCase
import com.aura.habittracker.domain.usecase.SaveJournalEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

data class JournalUiState(
    val entries: List<JournalEntry> = emptyList(),
    val todayEntry: JournalEntry? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class JournalViewModel @Inject constructor(
    private val getJournalEntriesUseCase: GetJournalEntriesUseCase,
    private val saveJournalEntryUseCase: SaveJournalEntryUseCase,
    private val deleteJournalEntryUseCase: DeleteJournalEntryUseCase,
    private val checkAchievementsUseCase: CheckAchievementsUseCase
) : ViewModel() {

    val uiState: StateFlow<JournalUiState> = getJournalEntriesUseCase().map { entries ->
        val today = LocalDate.now().format(DateTimeFormatter.ISO_DATE)
        val todayEntry = entries.find { it.date == today }
        JournalUiState(
            entries = entries,
            todayEntry = todayEntry,
            isLoading = false
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = JournalUiState(isLoading = true)
    )

    fun saveEntry(entry: JournalEntry) {
        viewModelScope.launch {
            saveJournalEntryUseCase(entry)
            checkAchievementsUseCase()
        }
    }

    fun deleteEntry(id: Long) {
        viewModelScope.launch {
            deleteJournalEntryUseCase(id)
        }
    }
}
