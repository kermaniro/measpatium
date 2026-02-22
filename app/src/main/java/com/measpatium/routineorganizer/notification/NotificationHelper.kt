package com.measpatium.routineorganizer.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.measpatium.routineorganizer.MainActivity
import com.measpatium.routineorganizer.R

object NotificationHelper {

    const val CHANNEL_MEDICATION = "medication_channel"
    const val CHANNEL_BREAK = "break_channel"
    const val CHANNEL_PERIODIC = "periodic_channel"

    fun createNotificationChannels(context: Context) {
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val medicationChannel = NotificationChannel(
            CHANNEL_MEDICATION,
            "Medication Reminders",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Reminders to take your medication"
            enableVibration(true)
        }

        val breakChannel = NotificationChannel(
            CHANNEL_BREAK,
            "Break Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders to take a break"
            enableVibration(true)
        }

        val periodicChannel = NotificationChannel(
            CHANNEL_PERIODIC,
            "Periodic Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Recurring periodic reminders"
            enableVibration(true)
        }

        notificationManager.createNotificationChannels(
            listOf(medicationChannel, breakChannel, periodicChannel)
        )
    }

    fun showMedicationNotification(
        context: Context,
        notificationId: Int,
        medicationName: String,
        dosage: String,
        timeLabel: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_MEDICATION)
            .setSmallIcon(R.drawable.ic_medication)
            .setContentTitle("Time for $medicationName")
            .setContentText("$timeLabel - Take $dosage")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }

    fun showBreakNotification(context: Context, notificationId: Int) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_BREAK)
            .setSmallIcon(R.drawable.ic_break)
            .setContentTitle("Time for a Break!")
            .setContentText("Stand up, stretch, and rest your eyes for a moment.")
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }

    fun showPeriodicNotification(
        context: Context,
        notificationId: Int,
        title: String,
        description: String
    ) {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val pendingIntent = PendingIntent.getActivity(
            context, notificationId, intent, PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_PERIODIC)
            .setSmallIcon(R.drawable.ic_reminder)
            .setContentTitle(title)
            .setContentText(description)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(notificationId, notification)
    }
}
