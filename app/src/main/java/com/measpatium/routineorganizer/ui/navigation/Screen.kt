package com.measpatium.routineorganizer.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Timer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    data object Home : Screen("home", "Home", Icons.Default.Home)
    data object Medications : Screen("medications", "Medications", Icons.Default.MedicalServices)
    data object Breaks : Screen("breaks", "Breaks", Icons.Default.Timer)
    data object Reminders : Screen("reminders", "Reminders", Icons.Default.Notifications)

    data object AddEditMedication : Screen("medication/{medicationId}", "Medication") {
        fun createRoute(medicationId: Long = -1L) = "medication/$medicationId"
    }

    data object AddEditReminder : Screen("reminder/{reminderId}", "Reminder") {
        fun createRoute(reminderId: Long = -1L) = "reminder/$reminderId"
    }

    companion object {
        val bottomNavItems = listOf(Home, Medications, Breaks, Reminders)
    }
}
