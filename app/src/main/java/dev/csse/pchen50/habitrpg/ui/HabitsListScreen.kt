package dev.csse.pchen50.habitrpg.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import dev.csse.pchen50.habitrpg.Frequency
import dev.csse.pchen50.habitrpg.Habit
import dev.csse.pchen50.habitrpg.ui.theme.HabitRPGTheme

private enum class HabitDialogMode { CREATE, EDIT }
private enum class HabitDialogTab { PRESETS, CUSTOM }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitsListScreen(
    model: HabitRpgViewModel,
    modifier: Modifier = Modifier
) {
    var showDialog by remember { mutableStateOf(false) }
    var dialogMode by remember { mutableStateOf(HabitDialogMode.CREATE) }

    // When editing, store which habit is being edited
    var editingHabit by remember { mutableStateOf<Habit?>(null) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text("Your Habits") },
                actions = {
                    TextButton(
                        onClick = {
                            dialogMode = HabitDialogMode.CREATE
                            editingHabit = null
                            showDialog = true
                        }
                    ) {
                        Text("Create")
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Create Habit"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        if (model.habits.isEmpty()) {
            EmptyHabitsState(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                onCreate = {
                    dialogMode = HabitDialogMode.CREATE
                    editingHabit = null
                    showDialog = true
                }
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(model.habits) { habit ->
                    HabitManageRow(
                        habit = habit,
                        onEdit = {
                            dialogMode = HabitDialogMode.EDIT
                            editingHabit = habit
                            showDialog = true
                        },
                        onRemove = { model.deleteHabit(habit) }
                    )
                }
            }
        }

        if (showDialog) {
            CreateOrEditHabitDialog(
                mode = dialogMode,
                initialHabit = editingHabit,
                onDismiss = { showDialog = false },
                onCreateHabit = { title, freq, days ->
                    model.addHabit(title, freq, days)
                    showDialog = false
                },
                onSaveEdit = { habitId, title, freq, days ->
                    model.editHabit(habitId, title, freq, days)
                    showDialog = false
                }
            )
        }
    }
}

/**
 * Display when there are no habits on the list.
 */
@Composable
private fun EmptyHabitsState(
    modifier: Modifier = Modifier,
    onCreate: () -> Unit
) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No habits yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Tap + to create your first habit.",
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = onCreate) {
            Text("Create Habit")
        }
    }
}

/**
 * Habit row in the list, with edit and remove button for management.
 */
@Composable
private fun HabitManageRow(
    habit: Habit,
    onEdit: () -> Unit,
    onRemove: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(habit.title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = frequencyLabel(habit.frequency, habit.customDays),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("Edit") },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Remove") },
                        onClick = {
                            menuOpen = false
                            onRemove()
                        }
                    )
                }
            }
        }
    }
}

/**
 * Dialog for creating a new habit or editing an existing one.
 * Includes tabs for presets and adding custom habit.
 */
@Composable
private fun CreateOrEditHabitDialog(
    mode: HabitDialogMode,
    initialHabit: Habit?,
    onDismiss: () -> Unit,
    onCreateHabit: (title: String, freq: Frequency, days: Set<Int>) -> Unit,
    onSaveEdit: (habitId: String, title: String, freq: Frequency, days: Set<Int>) -> Unit
) {
    // tabs, start with preset
    var selectedTab by remember { mutableStateOf(HabitDialogTab.PRESETS) }

    // prefill with existing habit
    var title by remember { mutableStateOf(initialHabit?.title ?: "") }
    var frequency by remember { mutableStateOf(initialHabit?.frequency ?: Frequency.EVERYDAY) }
    var selectedDays by remember { mutableStateOf(initialHabit?.customDays ?: emptySet()) }

    // Basic validation for title
    val canSave = title.trim().isNotEmpty() && (frequency != Frequency.CUSTOM || selectedDays.isNotEmpty())

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (mode == HabitDialogMode.CREATE) "Create Habit" else "Edit Habit")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

                // If click edit, go to CUSTOM tab because editing current habit and theres no need for preset.
                // If click create, allow both.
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
                                // If switching away from CUSTOM, clear selected days
                                if (it != Frequency.CUSTOM) selectedDays = emptySet()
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
            // For CREATE mode, confirm only applies to CUSTOM tab.
            // Presets are added immediately when tapped.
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

/**
 * List of presets for common habits.
 */
@Composable
private fun PresetsContent(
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

        // Simple list of presets inside dialog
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
                    Text(frequencyLabel(freq, emptySet()), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

/**
 * Dialog for creating a custom habit.
 */
@Composable
private fun CustomHabitForm(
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
            Text("Custom days:", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            DaysOfWeekChips(
                selectedDays = selectedDays,
                onToggleDay = onToggleDay
            )
        }
    }
}


/**
 * Dropdown for frequency selection.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FrequencyDropdown(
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
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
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

/**
 * Group of buttons for selecting days of the week for custom frequency.
 */
@Composable
private fun DaysOfWeekChips(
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

/**
 * Helper function for frequency label.
 */
private fun frequencyLabel(freq: Frequency, customDays: Set<Int>): String {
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

/**
 * Convert set of days to short string of day abbreviations.
 */
private fun customDaysToLabel(days: Set<Int>): String {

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


@Preview
@Composable
fun HabitsListScreenPreview() {
    val fakeModel = HabitRpgViewModel()
    HabitRPGTheme {
        HabitsListScreen(model = fakeModel)
    }
}
