package dev.csse.pchen50.habitrpg.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.serialization.Serializable

sealed class Routes {
    @Serializable
    data object Home

    @Serializable
    data object HabitsList

    @Serializable
    data object History
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitRpgApp(
    model: HabitRpgViewModel = viewModel()
) {

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<Routes.Home>() == true,
                    onClick = { 
                        navController.navigate(Routes.Home) {
                            popUpTo(Routes.Home) { inclusive = true }
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Home, contentDescription = "Home") },
                    label = { Text("Home") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<Routes.HabitsList>() == true,
                    onClick = { 
                        navController.navigate(Routes.HabitsList) {
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.Checklist, contentDescription = "Habits") },
                    label = { Text("Habits") }
                )
                NavigationBarItem(
                    selected = currentDestination?.hasRoute<Routes.History>() == true,
                    onClick = { 
                        navController.navigate(Routes.History) {
                            launchSingleTop = true
                        }
                    },
                    icon = { Icon(Icons.Default.History, contentDescription = "History") },
                    label = { Text("History") }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.Home,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            composable<Routes.Home> {
                HomeScreen(model = model)
            }
            composable<Routes.HabitsList> {
                HabitsListScreen(model = model)
            }
            composable<Routes.History> {
                HistoryScreen(model = model)
            }
        }
    }
}
