package com.measpatium.routineorganizer.ui.screens.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.measpatium.routineorganizer.ui.theme.BreakColor
import com.measpatium.routineorganizer.ui.theme.MedicationColor
import com.measpatium.routineorganizer.ui.theme.ReminderColor
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    onNavigateToMedications: () -> Unit,
    onNavigateToBreaks: () -> Unit,
    onNavigateToReminders: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val medications by viewModel.medications.collectAsState(initial = emptyList())
    val breakReminder by viewModel.breakReminder.collectAsState(initial = null)
    val periodicReminders by viewModel.periodicReminders.collectAsState(initial = emptyList())

    val greeting = getGreeting()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = greeting,
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Medication Summary Card
        val enabledMeds = medications.filter { it.enabled }
        SummaryCard(
            icon = Icons.Default.MedicalServices,
            iconTint = MedicationColor,
            title = "Medications",
            subtitle = if (enabledMeds.isEmpty()) {
                "No medications set up"
            } else {
                "${enabledMeds.size} active medication${if (enabledMeds.size > 1) "s" else ""}"
            },
            details = enabledMeds.take(3).map { med ->
                buildString {
                    append(med.name)
                    if (med.dosage.isNotBlank()) append(" - ${med.dosage}")
                    val times = mutableListOf<String>()
                    if (med.morningEnabled) times.add(med.morningTime)
                    if (med.eveningEnabled) times.add(med.eveningTime)
                    if (times.isNotEmpty()) append(" (${times.joinToString(", ")})")
                }
            },
            onClick = onNavigateToMedications
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Break Reminder Summary Card
        SummaryCard(
            icon = Icons.Default.Timer,
            iconTint = BreakColor,
            title = "Break Reminders",
            subtitle = if (breakReminder == null || !breakReminder!!.enabled) {
                "No break schedule configured"
            } else {
                "Active"
            },
            details = breakReminder?.let { br ->
                if (br.enabled) {
                    listOf(
                        "Every ${br.intervalMinutes} minutes",
                        "From ${br.startTime} to ${br.endTime}"
                    )
                } else emptyList()
            } ?: emptyList(),
            onClick = onNavigateToBreaks
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Periodic Reminders Summary Card
        val enabledReminders = periodicReminders.filter { it.enabled }
        val dueToday = enabledReminders.filter { reminder ->
            val today = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis
            reminder.nextTriggerDate <= today
        }
        SummaryCard(
            icon = Icons.Default.Notifications,
            iconTint = ReminderColor,
            title = "Periodic Reminders",
            subtitle = when {
                enabledReminders.isEmpty() -> "No reminders set up"
                dueToday.isNotEmpty() -> "${dueToday.size} due today"
                else -> "${enabledReminders.size} active reminder${if (enabledReminders.size > 1) "s" else ""}"
            },
            details = enabledReminders.take(3).map { reminder ->
                val dateStr = SimpleDateFormat("MMM d", Locale.getDefault())
                    .format(Date(reminder.nextTriggerDate))
                "${reminder.title} - Every ${reminder.intervalDays} days (next: $dateStr)"
            },
            onClick = onNavigateToReminders
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Today's schedule section
        if (enabledMeds.isNotEmpty() || (breakReminder?.enabled == true) || dueToday.isNotEmpty()) {
            Text(
                text = "Today's Schedule",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            enabledMeds.forEach { med ->
                if (med.morningEnabled) {
                    ScheduleItem("${med.morningTime} - ${med.name} (${med.dosage})")
                }
                if (med.eveningEnabled) {
                    ScheduleItem("${med.eveningTime} - ${med.name} (${med.dosage})")
                }
            }

            breakReminder?.let { br ->
                if (br.enabled) {
                    ScheduleItem("${br.startTime}-${br.endTime} - Break every ${br.intervalMinutes}min")
                }
            }

            dueToday.forEach { reminder ->
                ScheduleItem("Due today - ${reminder.title}")
            }
        }
    }
}

@Composable
private fun SummaryCard(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    details: List<String>,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                details.forEach { detail ->
                    Text(
                        text = detail,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Navigate",
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ScheduleItem(text: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(12.dp)
        )
    }
}

private fun getGreeting(): String {
    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    return when {
        hour < 12 -> "Good Morning"
        hour < 17 -> "Good Afternoon"
        else -> "Good Evening"
    }
}
