package dev.csse.pchen50.habitrpg.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.csse.pchen50.habitrpg.Frequency
import dev.csse.pchen50.habitrpg.Habit
import androidx.compose.ui.tooling.preview.Preview
import dev.csse.pchen50.habitrpg.ui.theme.HabitRPGTheme
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    model: HabitRpgViewModel,
    modifier: Modifier = Modifier
) {
    var showCongrats by remember { mutableStateOf(false) }
    var lastCompletedTitle by remember { mutableStateOf("") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(title = { Text("Habit RPG") })
        }
    ) { innerPadding ->

        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                PlayerCard(
                    level = model.level.value,
                    xp = model.xp.value
                )
            }

            item {
                XPProgressBar(xp = model.xp.value)
            }

            item {
                Text(
                    text = "Daily Habits"
                )
            }

            items(model.habits) { habit ->
                HabitRow(
                    habit = habit,
                    onComplete = {
                        model.completeHabit(habit)
                        lastCompletedTitle = habit.title
                        showCongrats = true
                    },
                    onDelete = { model.deleteHabit(habit) },
                    onEdit = {
                        // will add edit dialog later
                    }
                )
            }

            item {
                Text(
                    text = "Quests"
                )
            }

            item {
                QuestCard(
                    xpReward = 300,
                    title = "Daily Quest",
                    progressText = "Total completions: ${model.history.size}"
                )
            }

            item {
                QuestCard(
                    xpReward = 700,
                    title = "Weekly Quest",
                    progressText = "Total completions: ${model.history.size}"
                )
            }

            item {
                Text(
                    text = "Stats"
                )
            }

            item {
                StatsRow(
                    totalHabits = model.habits.size,
                    totalCompletions = model.history.size
                )
            }
        }

        if (showCongrats) {
            AlertDialog(
                onDismissRequest = { showCongrats = false },
                title = { Text("Quest Complete!") },
                text = { Text("Nice work completing: $lastCompletedTitle\n+100 XP") },
                confirmButton = {
                    TextButton(onClick = { showCongrats = false }) {
                        Text("Confirm")
                    }
                }
            )
        }
    }
}

@Composable
private fun PlayerCard(level: Int, xp: Int) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("User 1")
                Text("Level $level")
            }
            Text("Total XP: $xp")
        }
    }
}

@Composable
private fun XPProgressBar(xp: Int) {
    // show progress toward next 300 XP chunk
    val progress = (xp % 300) / 300f
    Column {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "XP Progress: ${xp % 300} / 300"
        )
    }
}

@Composable
private fun HabitRow(
    habit: Habit,
    onComplete: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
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
                Text(habit.title)
                Text(text = frequencyLabel(habit.frequency)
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
                        text = { Text("Complete") },
                        onClick = {
                            menuOpen = false
                            onComplete()
                        }
                    )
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
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

private fun frequencyLabel(freq: Frequency): String = when (freq) {
    Frequency.EVERYDAY -> "Everyday"
    Frequency.WEEKENDS -> "Weekends"
    Frequency.WEEKLY -> "Weekly"
    Frequency.CUSTOM -> "Custom"
}

@Composable
private fun QuestCard(xpReward: Int, title: String, progressText: String) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("+ $xpReward XP")
            Spacer(Modifier.width(16.dp))
            Column {
                Text(title)
                Text(progressText)
            }
        }
    }
}

@Composable
private fun StatsRow(totalHabits: Int, totalCompletions: Int) {
    Card {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            StatBox(label = "Habits", value = "$totalHabits")
            StatBox(label = "Completed", value = "$totalCompletions")
        }
    }
}

@Composable
private fun StatBox(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label)
        Text(value)
    }
}

@Preview
@Composable
fun HomeScreenPreview() {
    val fakeModel = HabitRpgViewModel()
    HabitRPGTheme {
        HomeScreen(model = fakeModel)

    }
}

