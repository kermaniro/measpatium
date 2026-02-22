package com.measpatium.routineorganizer.ui.screens.medication

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.measpatium.routineorganizer.RoutineOrganizerApp
import com.measpatium.routineorganizer.data.model.Medication
import com.measpatium.routineorganizer.notification.AlarmScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class MedicationViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as RoutineOrganizerApp
    private val repository = app.medicationRepository

    val allMedications: Flow<List<Medication>> = repository.allMedications

    suspend fun getMedicationById(id: Long): Medication? =
        repository.getMedicationById(id)

    fun saveMedication(medication: Medication) {
        viewModelScope.launch {
            val id = if (medication.id == 0L) {
                repository.insert(medication)
            } else {
                repository.update(medication)
                medication.id
            }
            val saved = repository.getMedicationById(id) ?: return@launch
            if (saved.enabled) {
                AlarmScheduler.scheduleMedicationAlarms(getApplication(), saved)
            } else {
                AlarmScheduler.cancelMedicationAlarms(getApplication(), saved.id)
            }
        }
    }

    fun toggleMedication(medication: Medication) {
        viewModelScope.launch {
            val updated = medication.copy(enabled = !medication.enabled)
            repository.update(updated)
            if (updated.enabled) {
                AlarmScheduler.scheduleMedicationAlarms(getApplication(), updated)
            } else {
                AlarmScheduler.cancelMedicationAlarms(getApplication(), updated.id)
            }
        }
    }

    fun deleteMedication(medication: Medication) {
        viewModelScope.launch {
            AlarmScheduler.cancelMedicationAlarms(getApplication(), medication.id)
            repository.delete(medication)
        }
    }
}
