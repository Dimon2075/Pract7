package com.example.pract7

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pract7.HabitsApp
import com.example.pract7.HabitUiModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as HabitsApp).repository

    val habits: StateFlow<List<HabitUiModel>> = repository.observeHabitsWithStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun toggleToday(habitId: Long, isDone: Boolean) {
        viewModelScope.launch {
            val today = repository.getTodayEpochDay()
            repository.toggleCheckIn(habitId, today, isDone)
        }
    }
    fun deleteHabit(habitId: Long) {
        viewModelScope.launch {
            repository.deleteHabit(habitId)
        }
    }

}
