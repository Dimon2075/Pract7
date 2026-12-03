package com.example.pract7
data class HabitUiModel(
    val id: Long,
    val name: String,
    val goalType: String,
    val isDoneToday: Boolean,
    val streak: Int
)
