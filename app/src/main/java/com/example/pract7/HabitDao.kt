package com.example.pract7
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("DELETE FROM habits WHERE id = :habitId")
    suspend fun deleteHabitById(habitId: Long)
    @Query("SELECT * FROM habits ORDER BY id DESC")
    fun observeAllHabits(): Flow<List<HabitEntity>>

    @Query("SELECT * FROM habit_checkins")
    fun observeAllCheckIns(): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habit_checkins WHERE habitId = :habitId ORDER BY dateEpochDay DESC")
    fun observeCheckInsForHabit(habitId: Long): Flow<List<HabitCheckInEntity>>

    @Query("SELECT * FROM habits WHERE id = :habitId LIMIT 1")
    suspend fun getHabitById(habitId: Long): HabitEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM habits WHERE LOWER(TRIM(name)) = LOWER(TRIM(:name)))")
    suspend fun isHabitNameExists(name: String): Boolean

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertHabit(habit: HabitEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCheckIn(checkIn: HabitCheckInEntity)

    @Query("DELETE FROM habit_checkins WHERE habitId = :habitId AND dateEpochDay = :epochDay")
    suspend fun deleteCheckIn(habitId: Long, epochDay: Long)
}
