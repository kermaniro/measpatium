package com.measpatium.routineorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "periodic_reminders")
data class PeriodicReminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val intervalDays: Int = 3,
    val nextTriggerDate: Long = System.currentTimeMillis(),
    val enabled: Boolean = true
)
