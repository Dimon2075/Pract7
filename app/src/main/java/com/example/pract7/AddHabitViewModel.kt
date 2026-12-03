package com.example.pract7

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pract7.HabitsApp
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class AddHabitUiState(
    val charCount: Int = 0,
    val isDuplicate: Boolean = false,
    val isTooLong: Boolean = false,
    val isEmpty: Boolean = true,
    val isSaved: Boolean = false
) {
    val isValid: Boolean
        get() = !isEmpty && !isDuplicate && !isTooLong
}

class AddHabitViewModel(app: Application) : AndroidViewModel(app) {
    private val repository = (app as HabitsApp).repository

    private val _uiState = MutableStateFlow(AddHabitUiState())
    val uiState: StateFlow<AddHabitUiState> = _uiState.asStateFlow()

    private var checkJob: Job? = null

    fun onNameChanged(rawText: String) {
        val trimmed = rawText.trim()
        val length = rawText.length
        val tooLong = length > 30
        val empty = trimmed.isEmpty()

        _uiState.value = _uiState.value.copy(
            charCount = length,
            isTooLong = tooLong,
            isEmpty = empty
        )

        checkJob?.cancel()
        if (!empty && !tooLong) {
            checkJob = viewModelScope.launch {
                val exists = repository.isNameTaken(trimmed)
                _uiState.value = _uiState.value.copy(isDuplicate = exists)
            }
        } else {
            _uiState.value = _uiState.value.copy(isDuplicate = false)
        }
    }

    fun saveHabit(name: String, goalType: String) {
        val current = _uiState.value
        if (!current.isValid) return

        viewModelScope.launch {
            if (repository.isNameTaken(name.trim())) {
                _uiState.value = _uiState.value.copy(isDuplicate = true)
                return@launch
            }
            repository.addHabit(name, goalType)
            _uiState.value = _uiState.value.copy(isSaved = true)
        }
    }
}
