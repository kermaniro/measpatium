package com.measpatium.routineorganizer.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.measpatium.routineorganizer.data.model.PeriodicReminder
import kotlinx.coroutines.flow.Flow

@Dao
interface PeriodicReminderDao {

    @Query("SELECT * FROM periodic_reminders ORDER BY nextTriggerDate ASC")
    fun getAllPeriodicReminders(): Flow<List<PeriodicReminder>>

    @Query("SELECT * FROM periodic_reminders WHERE enabled = 1")
    suspend fun getEnabledPeriodicRemindersList(): List<PeriodicReminder>

    @Query("SELECT * FROM periodic_reminders WHERE id = :id")
    suspend fun getPeriodicReminderById(id: Long): PeriodicReminder?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(periodicReminder: PeriodicReminder): Long

    @Update
    suspend fun update(periodicReminder: PeriodicReminder)

    @Delete
    suspend fun delete(periodicReminder: PeriodicReminder)

    @Query("DELETE FROM periodic_reminders WHERE id = :id")
    suspend fun deleteById(id: Long)
}
