package com.example.pract7

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pract7.HabitsApp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CalendarUiState(
    val habitName: String = "",
    val completedEpochDays: Set<Long> = emptySet(),
    val streak: Int = 0
)

class CalendarViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as HabitsApp).repository

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    fun loadHabit(habitId: Long) {
        viewModelScope.launch {
            val habit = repository.getHabitById(habitId)
            _uiState.value = _uiState.value.copy(habitName = habit?.name.orEmpty())

            repository.observeCheckIns(habitId).collect { list ->
                val days = list.map { it.dateEpochDay }.toSet()
                val streak = repository.calculateStreak(days, repository.getTodayEpochDay())
                _uiState.value = _uiState.value.copy(
                    completedEpochDays = days,
                    streak = streak
                )
            }
        }
    }

    fun toggleDate(habitId: Long, epochDay: Long) {
        viewModelScope.launch {
            val currentlyDone = epochDay in _uiState.value.completedEpochDays
            repository.toggleCheckIn(habitId, epochDay, !currentlyDone)
        }
    }
}
