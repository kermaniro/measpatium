package com.measpatium.routineorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medications")
data class Medication(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val dosage: String,
    val morningTime: String = "08:00",
    val eveningTime: String = "20:00",
    val morningEnabled: Boolean = true,
    val eveningEnabled: Boolean = true,
    val enabled: Boolean = true
)
