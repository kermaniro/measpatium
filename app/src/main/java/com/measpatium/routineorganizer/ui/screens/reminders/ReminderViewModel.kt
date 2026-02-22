package com.measpatium.routineorganizer.ui.screens.reminders

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.measpatium.routineorganizer.RoutineOrganizerApp
import com.measpatium.routineorganizer.data.model.PeriodicReminder
import com.measpatium.routineorganizer.notification.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ReminderViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RoutineOrganizerApp
    private val repository = app.periodicReminderRepository

    val allReminders: Flow<List<PeriodicReminder>> = repository.allPeriodicReminders

    suspend fun getReminderById(id: Long): PeriodicReminder? =
        repository.getPeriodicReminderById(id)

    fun saveReminder(reminder: PeriodicReminder) {
        viewModelScope.launch {
            val id = if (reminder.id == 0L) {
                repository.insert(reminder)
            } else {
                repository.update(reminder)
                reminder.id
            }
            val saved = repository.getPeriodicReminderById(id) ?: return@launch
            if (saved.enabled) {
                AlarmScheduler.schedulePeriodicAlarm(getApplication(), saved)
            } else {
                AlarmScheduler.cancelPeriodicAlarm(getApplication(), saved.id)
            }
        }
    }

    fun toggleReminder(reminder: PeriodicReminder) {
        viewModelScope.launch {
            val updated = reminder.copy(enabled = !reminder.enabled)
            repository.update(updated)
            if (updated.enabled) {
                AlarmScheduler.schedulePeriodicAlarm(getApplication(), updated)
            } else {
                AlarmScheduler.cancelPeriodicAlarm(getApplication(), updated.id)
            }
        }
    }

    fun deleteReminder(reminder: PeriodicReminder) {
        viewModelScope.launch {
            AlarmScheduler.cancelPeriodicAlarm(getApplication(), reminder.id)
            repository.delete(reminder)
        }
    }
}
