package com.measpatium.routineorganizer.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.measpatium.routineorganizer.RoutineOrganizerApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderBroadcastReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(AlarmScheduler.EXTRA_TYPE) ?: return
        val id = intent.getLongExtra(AlarmScheduler.EXTRA_ID, -1)
        if (id == -1L) return

        when (type) {
            AlarmScheduler.TYPE_MEDICATION_MORNING,
            AlarmScheduler.TYPE_MEDICATION_EVENING -> {
                val name = intent.getStringExtra(AlarmScheduler.EXTRA_NAME) ?: "Medication"
                val dosage = intent.getStringExtra(AlarmScheduler.EXTRA_DOSAGE) ?: ""
                val timeLabel = intent.getStringExtra(AlarmScheduler.EXTRA_TIME_LABEL) ?: ""

                NotificationHelper.showMedicationNotification(
                    context = context,
                    notificationId = id.toInt() + if (type == AlarmScheduler.TYPE_MEDICATION_MORNING) 10000 else 20000,
                    medicationName = name,
                    dosage = dosage,
                    timeLabel = timeLabel
                )

                // Reschedule for the next day
                CoroutineScope(Dispatchers.IO).launch {
                    val app = context.applicationContext as RoutineOrganizerApp
                    val medication = app.medicationRepository.getMedicationById(id)
                    if (medication != null) {
                        AlarmScheduler.scheduleMedicationAlarms(context, medication)
                    }
                }
            }

            AlarmScheduler.TYPE_BREAK -> {
                NotificationHelper.showBreakNotification(
                    context = context,
                    notificationId = 30000 + id.toInt()
                )

                // Reschedule next break
                CoroutineScope(Dispatchers.IO).launch {
                    val app = context.applicationContext as RoutineOrganizerApp
                    val breakReminder = app.breakReminderRepository.getBreakReminderById(id)
                    if (breakReminder != null) {
                        AlarmScheduler.scheduleBreakAlarm(context, breakReminder)
                    }
                }
            }

            AlarmScheduler.TYPE_PERIODIC -> {
                val title = intent.getStringExtra(AlarmScheduler.EXTRA_NAME) ?: "Reminder"
                val description = intent.getStringExtra(AlarmScheduler.EXTRA_DESCRIPTION) ?: ""

                NotificationHelper.showPeriodicNotification(
                    context = context,
                    notificationId = 40000 + id.toInt(),
                    title = title,
                    description = description
                )

                // Update next trigger date and reschedule
                CoroutineScope(Dispatchers.IO).launch {
                    val app = context.applicationContext as RoutineOrganizerApp
                    val reminder = app.periodicReminderRepository.getPeriodicReminderById(id)
                    if (reminder != null) {
                        val nextDate = System.currentTimeMillis() +
                                (reminder.intervalDays * 24L * 60L * 60L * 1000L)
                        val updated = reminder.copy(nextTriggerDate = nextDate)
                        app.periodicReminderRepository.update(updated)
                        AlarmScheduler.schedulePeriodicAlarm(context, updated)
                    }
                }
            }
        }
    }
}
