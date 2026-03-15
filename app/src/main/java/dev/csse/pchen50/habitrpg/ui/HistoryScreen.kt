package dev.csse.pchen50.habitrpg.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.csse.pchen50.habitrpg.Completion
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


private enum class HistorySort {
    NEWEST, OLDEST, NAME_AZ, NAME_ZA
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryScreen(
    model: HabitRpgViewModel,
    modifier: Modifier = Modifier
) {
    var sort by remember { mutableStateOf(HistorySort.NEWEST) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    // Sort history based on selected sort option
    val sortedHistory = remember(model.history, sort) {
        when (sort) {
            HistorySort.NEWEST -> model.history.sortedByDescending { it.completedAtMillis }
            HistorySort.OLDEST -> model.history.sortedBy { it.completedAtMillis }
            HistorySort.NAME_AZ -> model.history.sortedBy { it.habitTitle.lowercase() }
            HistorySort.NAME_ZA -> model.history.sortedByDescending { it.habitTitle.lowercase() }
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.surface,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "History",
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer
                ),
                actions = {
                    Box {
                        IconButton(onClick = { sortMenuOpen = true }) {
                            Icon(
                                Icons.Default.Sort,
                                contentDescription = "Sort",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                        DropdownMenu(
                            expanded = sortMenuOpen,
                            onDismissRequest = { sortMenuOpen = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Newest first") },
                                onClick = {
                                    sort = HistorySort.NEWEST
                                    sortMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Oldest first") },
                                onClick = {
                                    sort = HistorySort.OLDEST
                                    sortMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Name A–Z") },
                                onClick = {
                                    sort = HistorySort.NAME_AZ
                                    sortMenuOpen = false
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Name Z–A") },
                                onClick = {
                                    sort = HistorySort.NAME_ZA
                                    sortMenuOpen = false
                                }
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->

        if (model.history.isEmpty()) {
            EmptyHistoryState(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize()
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(innerPadding)
                    .fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sortedHistory) { completion ->
                    CompletionRow(completion = completion)
                }
            }
        }
    }
}

// display if no completions
@Composable
private fun EmptyHistoryState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("No completions yet", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(8.dp))
        Text(
            "Complete a habit from the Home screen to see it here.",
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

// display each completion with date and XP awarded
@Composable
private fun CompletionRow(completion: Completion) {
    val dateText = remember(completion.completedAtMillis) {
        formatDateTime(completion.completedAtMillis)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    completion.habitTitle,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    dateText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text(
                text = "+${completion.xpAwarded} XP",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

// Helper function for formatting date
private fun formatDateTime(millis: Long): String {
    val formatter = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}