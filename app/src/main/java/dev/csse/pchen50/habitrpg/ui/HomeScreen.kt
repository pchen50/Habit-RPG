package dev.csse.pchen50.habitrpg.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import dev.csse.pchen50.habitrpg.Habit
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    model: HabitRpgViewModel,
    modifier: Modifier = Modifier
) {
    var showCongrats by remember { mutableStateOf(false) }
    var lastCompletedTitle by remember { mutableStateOf("") }

    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var showEditDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Habit RPG") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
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
                XPProgressBar(
                    xpIntoLevel = model.getXpIntoCurrentLevel(),
                    xpNeededForNextLevel = model.getXpNeededForNextLevel())
            }

            item {
                Text(text = "Daily Habits",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium)

            }

            val dueTodayHabits = model.habits.filter { model.isHabitDueToday(it) }
            val incompleteTodayHabits = dueTodayHabits.filter { !model.isHabitCompletedToday(it.id) }
            val completedTodayHabits = model.getTodayCompletedHabits()

            if (incompleteTodayHabits.isEmpty() && completedTodayHabits.isEmpty()) {
                item {
                    Text(text = "No habits due today")
                }
            } else {
                items(incompleteTodayHabits) { habit ->
                    HabitRow(
                        habit = habit,
                        onComplete = {
                            model.completeHabit(habit)
                            lastCompletedTitle = habit.title
                            showCongrats = true
                        },
                        onDelete = { model.deleteHabit(habit) },
                        onEdit = {
                            editingHabit = habit
                            showEditDialog = true
                        }
                    )
                }

                items(completedTodayHabits) { completion ->
                    CompletedHabitRow(
                        title = completion.habitTitle
                    )
                }
            }

            item {
                Text(text = "Quests",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium)
            }

            item {
                QuestCard(
                    xpReward = 300,
                    title = "Daily Quest",
                    progressText = if (model.hasClaimedDailyQuestToday()) {
                        "Completed for today"
                    } else {
                        "Complete 1 habit today"
                    }
                )
            }

            item {
                QuestCard(
                    xpReward = 700,
                    title = "Weekly Quest",
                    progressText = if (model.hasClaimedWeeklyQuestThisWeek()) {
                        "Completed for this week"
                    } else {
                        "${model.getWeeklyCompletionCount()} / 7 habits completed this week"
                    }
                )
            }

            item {
                Text(text = "Stats",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.titleMedium)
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
                title = { Text("Habit Complete!") },
                text = { Text("Nice work completing: $lastCompletedTitle\n+100 XP") },
                confirmButton = {
                    TextButton(onClick = { showCongrats = false }) {
                        Text("Confirm")
                    }
                }
            )
        }

        if (showEditDialog && editingHabit != null) {
            CreateOrEditHabitDialog(
                mode = HabitDialogMode.EDIT,
                initialHabit = editingHabit,
                onDismiss = {
                    showEditDialog = false
                    editingHabit = null
                },
                onCreateHabit = { _, _, _ -> },
                onSaveEdit = { habitId, title, freq, days ->
                    model.editHabit(habitId, title, freq, days)
                    showEditDialog = false
                    editingHabit = null
                }
            )
        }
    }
}

@Composable
private fun PlayerCard(level: Int, xp: Int) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    "You",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    "Level $level",
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Text(
                "Total XP: $xp",
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun XPProgressBar(
    xpIntoLevel: Int,
    xpNeededForNextLevel: Int
) {
    val targetProgress = xpIntoLevel.toFloat() / xpNeededForNextLevel.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(durationMillis = 700),
        label = "xp_progress"
    )

    Column {
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier.fillMaxWidth(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "XP Progress: $xpIntoLevel / $xpNeededForNextLevel",
            color = MaterialTheme.colorScheme.onBackground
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

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = habit.title,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = frequencyLabel(habit.frequency, habit.customDays),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        Icons.Default.MoreVert,
                        contentDescription = "Menu",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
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

@Composable
private fun QuestCard(
    xpReward: Int,
    title: String,
    progressText: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "+ $xpReward XP",
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    title,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    progressText,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
        }
    }
}

@Composable
private fun StatsRow(
    totalHabits: Int,
    totalCompletions: Int
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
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
private fun StatBox(
    label: String,
    value: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun CompletedHabitRow(title: String) {
    val completedCardColor = Color(0xFFD9F5DF)
    val completedTextColor = Color(0xFF1B5E20)

    AnimatedVisibility(
        visible = true,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically()
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = completedCardColor
            )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = title,
                        color = completedTextColor
                    )
                    Text(
                        text = "Completed",
                        color = completedTextColor
                    )
                }
            }
        }
    }
}