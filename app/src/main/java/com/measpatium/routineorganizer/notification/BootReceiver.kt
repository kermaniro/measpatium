package com.measpatium.routineorganizer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.measpatium.routineorganizer.RoutineOrganizerApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return

        val app = context.applicationContext as RoutineOrganizerApp

        CoroutineScope(Dispatchers.IO).launch {
            // Reschedule all medication alarms
            val medications = app.medicationRepository.getEnabledMedicationsList()
            for (medication in medications) {
                AlarmScheduler.scheduleMedicationAlarms(context, medication)
            }

            // Reschedule break alarms
            val breakReminders = app.breakReminderRepository.getEnabledBreakRemindersList()
            for (breakReminder in breakReminders) {
                AlarmScheduler.scheduleBreakAlarm(context, breakReminder)
            }

            // Reschedule periodic alarms
            val periodicReminders = app.periodicReminderRepository.getEnabledPeriodicRemindersList()
            for (reminder in periodicReminders) {
                AlarmScheduler.schedulePeriodicAlarm(context, reminder)
            }
        }
    }
}
