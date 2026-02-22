package com.measpatium.routineorganizer.data.repository

import com.measpatium.routineorganizer.data.dao.MedicationDao
import com.measpatium.routineorganizer.data.model.Medication
import kotlinx.coroutines.flow.Flow

class MedicationRepository(private val medicationDao: MedicationDao) {

    val allMedications: Flow<List<Medication>> = medicationDao.getAllMedications()

    val enabledMedications: Flow<List<Medication>> = medicationDao.getEnabledMedications()

    suspend fun getEnabledMedicationsList(): List<Medication> =
        medicationDao.getEnabledMedicationsList()

    suspend fun getMedicationById(id: Long): Medication? =
        medicationDao.getMedicationById(id)

    suspend fun insert(medication: Medication): Long =
        medicationDao.insert(medication)

    suspend fun update(medication: Medication) =
        medicationDao.update(medication)

    suspend fun delete(medication: Medication) =
        medicationDao.delete(medication)

    suspend fun deleteById(id: Long) =
        medicationDao.deleteById(id)
}
