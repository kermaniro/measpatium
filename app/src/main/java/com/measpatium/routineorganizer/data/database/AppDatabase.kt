package com.measpatium.routineorganizer.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.measpatium.routineorganizer.data.dao.BreakReminderDao
import com.measpatium.routineorganizer.data.dao.MedicationDao
import com.measpatium.routineorganizer.data.dao.PeriodicReminderDao
import com.measpatium.routineorganizer.data.model.BreakReminder
import com.measpatium.routineorganizer.data.model.Medication
import com.measpatium.routineorganizer.data.model.PeriodicReminder

@Database(
    entities = [Medication::class, BreakReminder::class, PeriodicReminder::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun medicationDao(): MedicationDao
    abstract fun breakReminderDao(): BreakReminderDao
    abstract fun periodicReminderDao(): PeriodicReminderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "routine_organizer_db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
