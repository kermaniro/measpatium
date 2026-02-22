package com.measpatium.routineorganizer.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.measpatium.routineorganizer.data.model.BreakReminder
import com.measpatium.routineorganizer.data.model.Medication
import com.measpatium.routineorganizer.data.model.PeriodicReminder
import java.util.Calendar

object AlarmScheduler {

    private const val MEDICATION_MORNING_BASE = 10000
    private const val MEDICATION_EVENING_BASE = 20000
    private const val BREAK_ALARM_BASE = 30000
    private const val PERIODIC_ALARM_BASE = 40000

    const val EXTRA_TYPE = "reminder_type"
    const val EXTRA_ID = "reminder_id"
    const val EXTRA_NAME = "reminder_name"
    const val EXTRA_DOSAGE = "reminder_dosage"
    const val EXTRA_TIME_LABEL = "reminder_time_label"
    const val EXTRA_DESCRIPTION = "reminder_description"

    const val TYPE_MEDICATION_MORNING = "medication_morning"
    const val TYPE_MEDICATION_EVENING = "medication_evening"
    const val TYPE_BREAK = "break"
    const val TYPE_PERIODIC = "periodic"

    fun scheduleMedicationAlarms(context: Context, medication: Medication) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        if (medication.enabled && medication.morningEnabled) {
            val morningCalendar = parseTimeToNextCalendar(medication.morningTime)
            val pendingIntent = createPendingIntent(
                context,
                requestCode = MEDICATION_MORNING_BASE + medication.id.toInt(),
                type = TYPE_MEDICATION_MORNING,
                id = medication.id,
                extras = mapOf(
                    EXTRA_NAME to medication.name,
                    EXTRA_DOSAGE to medication.dosage,
                    EXTRA_TIME_LABEL to "Morning"
                )
            )
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                morningCalendar.timeInMillis,
                pendingIntent
            )
        }

        if (medication.enabled && medication.eveningEnabled) {
            val eveningCalendar = parseTimeToNextCalendar(medication.eveningTime)
            val pendingIntent = createPendingIntent(
                context,
                requestCode = MEDICATION_EVENING_BASE + medication.id.toInt(),
                type = TYPE_MEDICATION_EVENING,
                id = medication.id,
                extras = mapOf(
                    EXTRA_NAME to medication.name,
                    EXTRA_DOSAGE to medication.dosage,
                    EXTRA_TIME_LABEL to "Evening"
                )
            )
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                eveningCalendar.timeInMillis,
                pendingIntent
            )
        }
    }

    fun cancelMedicationAlarms(context: Context, medicationId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        val morningIntent = createPendingIntent(
            context,
            requestCode = MEDICATION_MORNING_BASE + medicationId.toInt(),
            type = TYPE_MEDICATION_MORNING,
            id = medicationId
        )
        alarmManager.cancel(morningIntent)

        val eveningIntent = createPendingIntent(
            context,
            requestCode = MEDICATION_EVENING_BASE + medicationId.toInt(),
            type = TYPE_MEDICATION_EVENING,
            id = medicationId
        )
        alarmManager.cancel(eveningIntent)
    }

    fun scheduleBreakAlarm(context: Context, breakReminder: BreakReminder) {
        if (!breakReminder.enabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val now = Calendar.getInstance()
        val dayOfWeek = now.get(Calendar.DAY_OF_WEEK)
        val activeDays = breakReminder.daysActive.split(",").mapNotNull { it.trim().toIntOrNull() }

        // Calendar DAY_OF_WEEK: Sunday=1, Monday=2, ..., Saturday=7
        // Our format: Monday=1, ..., Sunday=7
        val todayIndex = if (dayOfWeek == Calendar.SUNDAY) 7 else dayOfWeek - 1
        if (!activeDays.contains(todayIndex)) return

        val startParts = breakReminder.startTime.split(":")
        val endParts = breakReminder.endTime.split(":")
        val startHour = startParts[0].toInt()
        val startMinute = startParts[1].toInt()
        val endHour = endParts[0].toInt()
        val endMinute = endParts[1].toInt()

        val startCalendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, startHour)
            set(Calendar.MINUTE, startMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        val endCalendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, endHour)
            set(Calendar.MINUTE, endMinute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        // Find the next break time
        var nextBreak = if (now.before(startCalendar)) {
            startCalendar
        } else {
            Calendar.getInstance().apply {
                timeInMillis = startCalendar.timeInMillis
                while (before(now)) {
                    add(Calendar.MINUTE, breakReminder.intervalMinutes)
                }
            }
        }

        if (nextBreak.after(endCalendar)) return

        val pendingIntent = createPendingIntent(
            context,
            requestCode = BREAK_ALARM_BASE + breakReminder.id.toInt(),
            type = TYPE_BREAK,
            id = breakReminder.id
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            nextBreak.timeInMillis,
            pendingIntent
        )
    }

    fun cancelBreakAlarm(context: Context, breakReminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = createPendingIntent(
            context,
            requestCode = BREAK_ALARM_BASE + breakReminderId.toInt(),
            type = TYPE_BREAK,
            id = breakReminderId
        )
        alarmManager.cancel(pendingIntent)
    }

    fun schedulePeriodicAlarm(context: Context, periodicReminder: PeriodicReminder) {
        if (!periodicReminder.enabled) return

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        var triggerTime = periodicReminder.nextTriggerDate
        if (triggerTime <= System.currentTimeMillis()) {
            // Set to 9:00 AM today or tomorrow
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 9)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            if (cal.timeInMillis <= System.currentTimeMillis()) {
                cal.add(Calendar.DAY_OF_YEAR, 1)
            }
            triggerTime = cal.timeInMillis
        }

        val pendingIntent = createPendingIntent(
            context,
            requestCode = PERIODIC_ALARM_BASE + periodicReminder.id.toInt(),
            type = TYPE_PERIODIC,
            id = periodicReminder.id,
            extras = mapOf(
                EXTRA_NAME to periodicReminder.title,
                EXTRA_DESCRIPTION to periodicReminder.description
            )
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent
        )
    }

    fun cancelPeriodicAlarm(context: Context, periodicReminderId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = createPendingIntent(
            context,
            requestCode = PERIODIC_ALARM_BASE + periodicReminderId.toInt(),
            type = TYPE_PERIODIC,
            id = periodicReminderId
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun parseTimeToNextCalendar(time: String): Calendar {
        val parts = time.split(":")
        val hour = parts[0].toInt()
        val minute = parts[1].toInt()

        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)

            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
    }

    private fun createPendingIntent(
        context: Context,
        requestCode: Int,
        type: String,
        id: Long,
        extras: Map<String, String> = emptyMap()
    ): PendingIntent {
        val intent = Intent(context, ReminderBroadcastReceiver::class.java).apply {
            putExtra(EXTRA_TYPE, type)
            putExtra(EXTRA_ID, id)
            extras.forEach { (key, value) -> putExtra(key, value) }
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
