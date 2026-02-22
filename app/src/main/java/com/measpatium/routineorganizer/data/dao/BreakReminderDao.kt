package com.measpatium.routineorganizer.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.measpatium.routineorganizer.data.model.BreakReminder
import kotlinx.coroutines.flow.Flow

@Dao
interface BreakReminderDao {

    @Query("SELECT * FROM break_reminders ORDER BY id ASC")
    fun getAllBreakReminders(): Flow<List<BreakReminder>>

    @Query("SELECT * FROM break_reminders WHERE enabled = 1")
    suspend fun getEnabledBreakRemindersList(): List<BreakReminder>

    @Query("SELECT * FROM break_reminders WHERE id = :id")
    suspend fun getBreakReminderById(id: Long): BreakReminder?

    @Query("SELECT * FROM break_reminders LIMIT 1")
    fun getBreakReminder(): Flow<BreakReminder?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(breakReminder: BreakReminder): Long

    @Update
    suspend fun update(breakReminder: BreakReminder)

    @Query("DELETE FROM break_reminders")
    suspend fun deleteAll()
}
