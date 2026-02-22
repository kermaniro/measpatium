package com.measpatium.routineorganizer

import android.app.Application
import com.measpatium.routineorganizer.data.database.AppDatabase
import com.measpatium.routineorganizer.data.repository.BreakReminderRepository
import com.measpatium.routineorganizer.data.repository.MedicationRepository
import com.measpatium.routineorganizer.data.repository.PeriodicReminderRepository
import com.measpatium.routineorganizer.notification.NotificationHelper

class RoutineOrganizerApp : Application() {

    val database by lazy { AppDatabase.getDatabase(this) }
    val medicationRepository by lazy { MedicationRepository(database.medicationDao()) }
    val breakReminderRepository by lazy { BreakReminderRepository(database.breakReminderDao()) }
    val periodicReminderRepository by lazy { PeriodicReminderRepository(database.periodicReminderDao()) }

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createNotificationChannels(this)
    }
}
