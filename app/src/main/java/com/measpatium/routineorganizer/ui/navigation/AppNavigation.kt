package com.measpatium.routineorganizer.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.measpatium.routineorganizer.ui.screens.breaks.BreakScreen
import com.measpatium.routineorganizer.ui.screens.home.HomeScreen
import com.measpatium.routineorganizer.ui.screens.medication.AddEditMedicationScreen
import com.measpatium.routineorganizer.ui.screens.medication.MedicationListScreen
import com.measpatium.routineorganizer.ui.screens.reminders.AddEditReminderScreen
import com.measpatium.routineorganizer.ui.screens.reminders.ReminderListScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            // Only show bottom bar on main screens
            val showBottomBar = Screen.bottomNavItems.any { screen ->
                currentDestination?.hierarchy?.any { it.route == screen.route } == true
            }

            if (showBottomBar) {
                NavigationBar {
                    Screen.bottomNavItems.forEach { screen ->
                        NavigationBarItem(
                            icon = {
                                screen.icon?.let { Icon(it, contentDescription = screen.title) }
                            },
                            label = { Text(screen.title) },
                            selected = currentDestination?.hierarchy?.any {
                                it.route == screen.route
                            } == true,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToMedications = {
                        navController.navigate(Screen.Medications.route)
                    },
                    onNavigateToBreaks = {
                        navController.navigate(Screen.Breaks.route)
                    },
                    onNavigateToReminders = {
                        navController.navigate(Screen.Reminders.route)
                    }
                )
            }

            composable(Screen.Medications.route) {
                MedicationListScreen(
                    onAddMedication = {
                        navController.navigate(Screen.AddEditMedication.createRoute())
                    },
                    onEditMedication = { medicationId ->
                        navController.navigate(Screen.AddEditMedication.createRoute(medicationId))
                    }
                )
            }

            composable(
                route = Screen.AddEditMedication.route,
                arguments = listOf(
                    navArgument("medicationId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val medicationId = backStackEntry.arguments?.getLong("medicationId") ?: -1L
                AddEditMedicationScreen(
                    medicationId = medicationId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(Screen.Breaks.route) {
                BreakScreen()
            }

            composable(Screen.Reminders.route) {
                ReminderListScreen(
                    onAddReminder = {
                        navController.navigate(Screen.AddEditReminder.createRoute())
                    },
                    onEditReminder = { reminderId ->
                        navController.navigate(Screen.AddEditReminder.createRoute(reminderId))
                    }
                )
            }

            composable(
                route = Screen.AddEditReminder.route,
                arguments = listOf(
                    navArgument("reminderId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                )
            ) { backStackEntry ->
                val reminderId = backStackEntry.arguments?.getLong("reminderId") ?: -1L
                AddEditReminderScreen(
                    reminderId = reminderId,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
