package com.measpatium.routineorganizer.ui.screens.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.measpatium.routineorganizer.RoutineOrganizerApp
import com.measpatium.routineorganizer.data.model.BreakReminder
import com.measpatium.routineorganizer.data.model.Medication
import com.measpatium.routineorganizer.data.model.PeriodicReminder
import kotlinx.coroutines.flow.Flow

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RoutineOrganizerApp

    val medications: Flow<List<Medication>> = app.medicationRepository.allMedications
    val breakReminder: Flow<BreakReminder?> = app.breakReminderRepository.breakReminder
    val periodicReminders: Flow<List<PeriodicReminder>> = app.periodicReminderRepository.allPeriodicReminders
}
