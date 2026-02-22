package com.measpatium.routineorganizer.ui.screens.medication

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.measpatium.routineorganizer.data.model.Medication

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMedicationScreen(
    medicationId: Long,
    onNavigateBack: () -> Unit,
    viewModel: MedicationViewModel = viewModel()
) {
    val isEditing = medicationId != -1L

    var name by remember { mutableStateOf("") }
    var dosage by remember { mutableStateOf("") }
    var morningTime by remember { mutableStateOf("08:00") }
    var eveningTime by remember { mutableStateOf("20:00") }
    var morningEnabled by remember { mutableStateOf(true) }
    var eveningEnabled by remember { mutableStateOf(true) }
    var showMorningPicker by remember { mutableStateOf(false) }
    var showEveningPicker by remember { mutableStateOf(false) }

    LaunchedEffect(medicationId) {
        if (isEditing) {
            viewModel.getMedicationById(medicationId)?.let { med ->
                name = med.name
                dosage = med.dosage
                morningTime = med.morningTime
                eveningTime = med.eveningTime
                morningEnabled = med.morningEnabled
                eveningEnabled = med.eveningEnabled
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isEditing) "Edit Medication" else "Add Medication") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Medication Name") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = dosage,
                onValueChange = { dosage = it },
                label = { Text("Dosage (e.g., 1 tablet, 5ml)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Morning Reminder",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = morningEnabled,
                    onCheckedChange = { morningEnabled = it }
                )

                Spacer(modifier = Modifier.width(12.dp))

                TextButton(
                    onClick = { showMorningPicker = true },
                    enabled = morningEnabled
                ) {
                    Text(
                        text = "Time: $morningTime",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Evening Reminder",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Switch(
                    checked = eveningEnabled,
                    onCheckedChange = { eveningEnabled = it }
                )

                Spacer(modifier = Modifier.width(12.dp))

                TextButton(
                    onClick = { showEveningPicker = true },
                    enabled = eveningEnabled
                ) {
                    Text(
                        text = "Time: $eveningTime",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        val medication = Medication(
                            id = if (isEditing) medicationId else 0,
                            name = name.trim(),
                            dosage = dosage.trim(),
                            morningTime = morningTime,
                            eveningTime = eveningTime,
                            morningEnabled = morningEnabled,
                            eveningEnabled = eveningEnabled,
                            enabled = true
                        )
                        viewModel.saveMedication(medication)
                        onNavigateBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank()
            ) {
                Text(if (isEditing) "Update Medication" else "Save Medication")
            }
        }
    }

    // Morning Time Picker Dialog
    if (showMorningPicker) {
        val parts = morningTime.split(":")
        TimePickerDialog(
            initialHour = parts[0].toInt(),
            initialMinute = parts[1].toInt(),
            onConfirm = { hour, minute ->
                morningTime = String.format("%02d:%02d", hour, minute)
                showMorningPicker = false
            },
            onDismiss = { showMorningPicker = false }
        )
    }

    // Evening Time Picker Dialog
    if (showEveningPicker) {
        val parts = eveningTime.split(":")
        TimePickerDialog(
            initialHour = parts[0].toInt(),
            initialMinute = parts[1].toInt(),
            onConfirm = { hour, minute ->
                eveningTime = String.format("%02d:%02d", hour, minute)
                showEveningPicker = false
            },
            onDismiss = { showEveningPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )

    Dialog(onDismissRequest = onDismiss) {
        androidx.compose.material3.Surface(
            shape = MaterialTheme.shapes.extraLarge,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Select Time",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(bottom = 16.dp)
                )

                TimePicker(state = timePickerState)

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Spacer(modifier = Modifier.weight(1f))
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(onClick = {
                        onConfirm(timePickerState.hour, timePickerState.minute)
                    }) {
                        Text("OK")
                    }
                }
            }
        }
    }
}
