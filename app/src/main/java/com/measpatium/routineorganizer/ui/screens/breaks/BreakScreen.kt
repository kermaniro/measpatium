package com.measpatium.routineorganizer.ui.screens.breaks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.measpatium.routineorganizer.data.model.BreakReminder
import com.measpatium.routineorganizer.ui.theme.BreakColor
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun BreakScreen(
    viewModel: BreakViewModel = viewModel()
) {
    val existingReminder by viewModel.breakReminder.collectAsState(initial = null)

    var intervalMinutes by remember { mutableFloatStateOf(30f) }
    var startTime by remember { mutableStateOf("09:00") }
    var endTime by remember { mutableStateOf("17:00") }
    var selectedDays by remember { mutableStateOf(setOf(1, 2, 3, 4, 5)) }
    var enabled by remember { mutableStateOf(true) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var initialized by remember { mutableStateOf(false) }

    LaunchedEffect(existingReminder) {
        if (!initialized && existingReminder != null) {
            existingReminder?.let { br ->
                intervalMinutes = br.intervalMinutes.toFloat()
                startTime = br.startTime
                endTime = br.endTime
                selectedDays = br.daysActive.split(",")
                    .mapNotNull { it.trim().toIntOrNull() }
                    .toSet()
                enabled = br.enabled
                initialized = true
            }
        }
    }

    val dayNames = listOf(
        1 to "Mon", 2 to "Tue", 3 to "Wed", 4 to "Thu",
        5 to "Fri", 6 to "Sat", 7 to "Sun"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Break Reminders",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Configure regular break reminders during your active hours",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Enable/Disable toggle
        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (enabled) "Break Reminders Active" else "Break Reminders Disabled",
                    style = MaterialTheme.typography.titleMedium
                )
                Switch(
                    checked = enabled,
                    onCheckedChange = {
                        enabled = it
                        existingReminder?.let { br ->
                            viewModel.toggleBreakReminder(br)
                        }
                    }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Interval slider
        Text(
            text = "Break Interval",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "Every ${intervalMinutes.roundToInt()} minutes",
            style = MaterialTheme.typography.headlineSmall,
            color = BreakColor,
            modifier = Modifier.padding(vertical = 8.dp)
        )

        Slider(
            value = intervalMinutes,
            onValueChange = { intervalMinutes = it },
            valueRange = 15f..120f,
            steps = 6,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("15 min", style = MaterialTheme.typography.labelSmall)
            Text("120 min", style = MaterialTheme.typography.labelSmall)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Time window
        Text(
            text = "Active Hours",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Start", style = MaterialTheme.typography.labelMedium)
                TextButton(onClick = { showStartPicker = true }) {
                    Text(
                        text = startTime,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }

            Text(
                text = "to",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("End", style = MaterialTheme.typography.labelMedium)
                TextButton(onClick = { showEndPicker = true }) {
                    Text(
                        text = endTime,
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Day selection
        Text(
            text = "Active Days",
            style = MaterialTheme.typography.titleMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            dayNames.forEach { (dayIndex, dayName) ->
                FilterChip(
                    selected = selectedDays.contains(dayIndex),
                    onClick = {
                        selectedDays = if (selectedDays.contains(dayIndex)) {
                            selectedDays - dayIndex
                        } else {
                            selectedDays + dayIndex
                        }
                    },
                    label = { Text(dayName) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Preview
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = "Break every ${intervalMinutes.roundToInt()} min from $startTime to $endTime",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                val daysStr = selectedDays.sorted().joinToString(",")
                val reminder = BreakReminder(
                    id = existingReminder?.id ?: 0,
                    intervalMinutes = intervalMinutes.roundToInt(),
                    startTime = startTime,
                    endTime = endTime,
                    daysActive = daysStr,
                    enabled = enabled
                )
                viewModel.saveBreakReminder(reminder)
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = selectedDays.isNotEmpty()
        ) {
            Text("Save Break Schedule")
        }
    }

    // Time Picker Dialogs
    if (showStartPicker) {
        val parts = startTime.split(":")
        BreakTimePickerDialog(
            initialHour = parts[0].toInt(),
            initialMinute = parts[1].toInt(),
            onConfirm = { hour, minute ->
                startTime = String.format("%02d:%02d", hour, minute)
                showStartPicker = false
            },
            onDismiss = { showStartPicker = false }
        )
    }

    if (showEndPicker) {
        val parts = endTime.split(":")
        BreakTimePickerDialog(
            initialHour = parts[0].toInt(),
            initialMinute = parts[1].toInt(),
            onConfirm = { hour, minute ->
                endTime = String.format("%02d:%02d", hour, minute)
                showEndPicker = false
            },
            onDismiss = { showEndPicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BreakTimePickerDialog(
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
