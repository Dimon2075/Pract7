package com.example.pract7

import com.example.pract7.HabitUiModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.Calendar
import java.util.TimeZone

class HabitRepository(private val dao: HabitDao) {

    fun observeHabitsWithStats(): Flow<List<HabitUiModel>> {
        return combine(
            dao.observeAllHabits(),
            dao.observeAllCheckIns()
        ) { habits, checkIns ->
            val today = getTodayEpochDay()
            val groupedCheckIns = checkIns.groupBy { it.habitId }

            habits.map { habit ->
                val daysSet = groupedCheckIns[habit.id]?.map { it.dateEpochDay }?.toSet() ?: emptySet()
                val isDoneToday = today in daysSet
                val streak = calculateStreak(daysSet, today)
                HabitUiModel(
                    id = habit.id,
                    name = habit.name,
                    goalType = habit.goalType,
                    isDoneToday = isDoneToday,
                    streak = streak
                )
            }
        }
    }

    fun observeCheckIns(habitId: Long): Flow<List<HabitCheckInEntity>> =
        dao.observeCheckInsForHabit(habitId)

    suspend fun getHabitById(habitId: Long): HabitEntity? =
        dao.getHabitById(habitId)

    suspend fun isNameTaken(name: String): Boolean =
        dao.isHabitNameExists(name)

    suspend fun addHabit(name: String, goalType: String) {
        dao.insertHabit(HabitEntity(name = name.trim(), goalType = goalType))
    }

    suspend fun toggleCheckIn(habitId: Long, epochDay: Long, isCompleted: Boolean) {
        if (isCompleted) {
            dao.insertCheckIn(HabitCheckInEntity(habitId = habitId, dateEpochDay = epochDay))
        } else {
            dao.deleteCheckIn(habitId, epochDay)
        }
    }

    fun getTodayEpochDay(): Long {
        val cal = Calendar.getInstance()
        val offset = TimeZone.getDefault().getOffset(cal.timeInMillis)
        return (cal.timeInMillis + offset) / 86_400_000L
    }

    fun calculateStreak(daysSet: Set<Long>, today: Long): Int {
        if (daysSet.isEmpty()) return 0
        var currentDay = if (today in daysSet) today else today - 1
        var streak = 0
        while (currentDay in daysSet) {
            streak++
            currentDay--
        }
        return streak
    }
    suspend fun deleteHabit(habitId: Long) {
        dao.deleteHabitById(habitId)
    }

}
