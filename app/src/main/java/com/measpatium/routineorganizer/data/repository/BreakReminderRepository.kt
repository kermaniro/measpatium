package com.measpatium.routineorganizer.data.repository

import com.measpatium.routineorganizer.data.dao.BreakReminderDao
import com.measpatium.routineorganizer.data.model.BreakReminder
import kotlinx.coroutines.flow.Flow

class BreakReminderRepository(private val breakReminderDao: BreakReminderDao) {

    val breakReminder: Flow<BreakReminder?> = breakReminderDao.getBreakReminder()

    suspend fun getEnabledBreakRemindersList(): List<BreakReminder> =
        breakReminderDao.getEnabledBreakRemindersList()

    suspend fun getBreakReminderById(id: Long): BreakReminder? =
        breakReminderDao.getBreakReminderById(id)

    suspend fun save(breakReminder: BreakReminder): Long {
        breakReminderDao.deleteAll()
        return breakReminderDao.insert(breakReminder)
    }

    suspend fun update(breakReminder: BreakReminder) =
        breakReminderDao.update(breakReminder)
}
