package com.example.pract7

import android.app.Application
import com.example.pract7.AppDatabase
import com.example.pract7.HabitRepository

class HabitsApp : Application() {
    val database by lazy { AppDatabase.get(this) }
    val repository by lazy { HabitRepository(database.habitDao()) }
}
