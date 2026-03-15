package dev.csse.pchen50.habitrpg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.csse.pchen50.habitrpg.Frequency
import dev.csse.pchen50.habitrpg.Habit

enum class HabitDialogMode { CREATE, EDIT }
enum class HabitDialogTab { PRESETS, CUSTOM }

@Composable
fun CreateOrEditHabitDialog(
    mode: HabitDialogMode,
    initialHabit: Habit?,
    onDismiss: () -> Unit,
    onCreateHabit: (title: String, freq: Frequency, days: Set<Int>) -> Unit,
    onSaveEdit: (habitId: String, title: String, freq: Frequency, days: Set<Int>) -> Unit
) {
    var selectedTab by remember { mutableStateOf(HabitDialogTab.PRESETS) }

    var title by remember { mutableStateOf(initialHabit?.title ?: "") }
    var frequency by remember { mutableStateOf(initialHabit?.frequency ?: Frequency.EVERYDAY) }
    var selectedDays by remember { mutableStateOf(initialHabit?.customDays ?: emptySet()) }

    val canSave = title.trim().isNotEmpty() &&
            (frequency != Frequency.CUSTOM || selectedDays.isNotEmpty())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (mode == HabitDialogMode.CREATE) "Create Habit" else "Edit Habit")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                if (mode == HabitDialogMode.CREATE) {
                    TabRow(selectedTabIndex = selectedTab.ordinal) {
                        Tab(
                            selected = selectedTab == HabitDialogTab.PRESETS,
                            onClick = { selectedTab = HabitDialogTab.PRESETS },
                            text = { Text("Presets") }
                        )
                        Tab(
                            selected = selectedTab == HabitDialogTab.CUSTOM,
                            onClick = { selectedTab = HabitDialogTab.CUSTOM },
                            text = { Text("Custom") }
                        )
                    }
                } else {
                    selectedTab = HabitDialogTab.CUSTOM
                }

                when (selectedTab) {
                    HabitDialogTab.PRESETS -> {
                        PresetsContent(
                            onPickPreset = { presetTitle, presetFreq ->
                                onCreateHabit(presetTitle, presetFreq, emptySet())
                            }
                        )
                    }
                    HabitDialogTab.CUSTOM -> {
                        CustomHabitForm(
                            title = title,
                            onTitleChange = { title = it },
                            frequency = frequency,
                            onFrequencyChange = {
                                frequency = it
                                if (it != Frequency.CUSTOM) {
                                    selectedDays = emptySet()
                                }
                            },
                            selectedDays = selectedDays,
                            onToggleDay = { day ->
                                selectedDays = if (selectedDays.contains(day)) {
                                    selectedDays - day
                                } else {
                                    selectedDays + day
                                }
                            }
                        )
                    }
                }

                if (frequency == Frequency.CUSTOM && selectedTab == HabitDialogTab.CUSTOM) {
                    Text(
                        text = "Pick at least one day for Custom frequency.",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = (mode == HabitDialogMode.EDIT) || (selectedTab == HabitDialogTab.CUSTOM && canSave),
                onClick = {
                    val cleanedTitle = title.trim()
                    val days = if (frequency == Frequency.CUSTOM) selectedDays else emptySet()

                    if (mode == HabitDialogMode.EDIT) {
                        val id = initialHabit?.id ?: return@TextButton
                        onSaveEdit(id, cleanedTitle, frequency, days)
                    } else {
                        onCreateHabit(cleanedTitle, frequency, days)
                    }
                }
            ) {
                Text(if (mode == HabitDialogMode.CREATE) "Create" else "Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun PresetsContent(
    onPickPreset: (title: String, freq: Frequency) -> Unit
) {
    val presets = listOf(
        "Workout" to Frequency.EVERYDAY,
        "Meditation" to Frequency.EVERYDAY,
        "Daily Steps" to Frequency.EVERYDAY,
        "Reading" to Frequency.EVERYDAY,
        "Hydrate" to Frequency.EVERYDAY,
        "Journaling" to Frequency.EVERYDAY
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            "Tap a preset to add it:",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold
        )

        presets.forEach { (title, freq) ->
            OutlinedButton(
                onClick = { onPickPreset(title, freq) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(title)
                    Text(
                        frequencyLabel(freq, emptySet()),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
    }
}

@Composable
fun CustomHabitForm(
    title: String,
    onTitleChange: (String) -> Unit,
    frequency: Frequency,
    onFrequencyChange: (Frequency) -> Unit,
    selectedDays: Set<Int>,
    onToggleDay: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = onTitleChange,
            label = { Text("Habit title") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        FrequencyDropdown(
            selected = frequency,
            onSelected = onFrequencyChange
        )

        if (frequency == Frequency.CUSTOM) {
            Text(
                "Custom days:",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            DaysOfWeekChips(
                selectedDays = selectedDays,
                onToggleDay = onToggleDay
            )
        }
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun FrequencyDropdown(
    selected: Frequency,
    onSelected: (Frequency) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val options = Frequency.values().toList()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = frequencyLabel(selected, emptySet()),
            onValueChange = {},
            readOnly = true,
            label = { Text("Frequency") },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth()
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { freq ->
                DropdownMenuItem(
                    text = { Text(frequencyLabel(freq, emptySet())) },
                    onClick = {
                        expanded = false
                        onSelected(freq)
                    }
                )
            }
        }
    }
}

@Composable
fun DaysOfWeekChips(
    selectedDays: Set<Int>,
    onToggleDay: (Int) -> Unit
) {
    val days = listOf(
        1 to "Mon",
        2 to "Tue",
        3 to "Wed",
        4 to "Thu",
        5 to "Fri",
        6 to "Sat",
        7 to "Sun"
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        days.forEach { (num, label) ->
            FilterChip(
                selected = selectedDays.contains(num),
                onClick = { onToggleDay(num) },
                label = { Text(label) }
            )
        }
    }
}

fun frequencyLabel(freq: Frequency, customDays: Set<Int> = emptySet()): String {
    return when (freq) {
        Frequency.EVERYDAY -> "Everyday"
        Frequency.WEEKENDS -> "Weekends"
        Frequency.WEEKLY -> "Weekly"
        Frequency.CUSTOM -> {
            if (customDays.isEmpty()) "Custom"
            else "Custom (${customDaysToLabel(customDays)})"
        }
    }
}

fun customDaysToLabel(days: Set<Int>): String {
    val map = mapOf(
        1 to "M",
        2 to "T",
        3 to "W",
        4 to "Th",
        5 to "F",
        6 to "Sa",
        7 to "Su"
    )
    return days.sorted().joinToString(" ") { map[it] ?: "?" }
}