package dev.csse.pchen50.habitrpg.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun HabitRpgApp(
    model: HabitRpgViewModel = viewModel()
) {
    HomeScreen(model = model)
}