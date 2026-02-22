package com.measpatium.routineorganizer.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "break_reminders")
data class BreakReminder(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val intervalMinutes: Int = 30,
    val startTime: String = "09:00",
    val endTime: String = "17:00",
    val daysActive: String = "1,2,3,4,5",
    val enabled: Boolean = true
)
