package com.measpatium.routineorganizer.ui.screens.breaks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.measpatium.routineorganizer.RoutineOrganizerApp
import com.measpatium.routineorganizer.data.model.BreakReminder
import com.measpatium.routineorganizer.notification.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class BreakViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RoutineOrganizerApp
    private val repository = app.breakReminderRepository

    val breakReminder: Flow<BreakReminder?> = repository.breakReminder

    fun saveBreakReminder(breakReminder: BreakReminder) {
        viewModelScope.launch {
            val id = repository.save(breakReminder)
            val saved = repository.getBreakReminderById(id) ?: return@launch
            if (saved.enabled) {
                AlarmScheduler.scheduleBreakAlarm(getApplication(), saved)
            } else {
                AlarmScheduler.cancelBreakAlarm(getApplication(), saved.id)
            }
        }
    }

    fun toggleBreakReminder(breakReminder: BreakReminder) {
        viewModelScope.launch {
            val updated = breakReminder.copy(enabled = !breakReminder.enabled)
            repository.update(updated)
            if (updated.enabled) {
                AlarmScheduler.scheduleBreakAlarm(getApplication(), updated)
            } else {
                AlarmScheduler.cancelBreakAlarm(getApplication(), updated.id)
            }
        }
    }
}
