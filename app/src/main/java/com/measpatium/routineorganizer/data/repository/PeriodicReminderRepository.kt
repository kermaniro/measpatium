package com.measpatium.routineorganizer.data.repository

import com.measpatium.routineorganizer.data.dao.PeriodicReminderDao
import com.measpatium.routineorganizer.data.model.PeriodicReminder
import kotlinx.coroutines.flow.Flow

class PeriodicReminderRepository(private val periodicReminderDao: PeriodicReminderDao) {

    val allPeriodicReminders: Flow<List<PeriodicReminder>> =
        periodicReminderDao.getAllPeriodicReminders()

    suspend fun getEnabledPeriodicRemindersList(): List<PeriodicReminder> =
        periodicReminderDao.getEnabledPeriodicRemindersList()

    suspend fun getPeriodicReminderById(id: Long): PeriodicReminder? =
        periodicReminderDao.getPeriodicReminderById(id)

    suspend fun insert(periodicReminder: PeriodicReminder): Long =
        periodicReminderDao.insert(periodicReminder)

    suspend fun update(periodicReminder: PeriodicReminder) =
        periodicReminderDao.update(periodicReminder)

    suspend fun delete(periodicReminder: PeriodicReminder) =
        periodicReminderDao.delete(periodicReminder)

    suspend fun deleteById(id: Long) =
        periodicReminderDao.deleteById(id)
}
