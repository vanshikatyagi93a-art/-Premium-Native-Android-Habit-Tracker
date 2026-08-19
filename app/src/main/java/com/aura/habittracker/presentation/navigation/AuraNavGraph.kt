package com.aura.habittracker.presentation.navigation

import androidx.compose.animation.*
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import com.aura.habittracker.presentation.screens.calendar.CalendarScreen
import com.aura.habittracker.presentation.screens.calendar.CalendarViewModel
import com.aura.habittracker.presentation.screens.dashboard.DashboardScreen
import com.aura.habittracker.presentation.screens.dashboard.DashboardViewModel
import com.aura.habittracker.presentation.screens.habits.HabitsScreen
import com.aura.habittracker.presentation.screens.habits.HabitsViewModel
import com.aura.habittracker.presentation.screens.journal.JournalScreen
import com.aura.habittracker.presentation.screens.journal.JournalViewModel
import com.aura.habittracker.presentation.screens.settings.SettingsScreen
import com.aura.habittracker.presentation.screens.settings.SettingsViewModel
import com.aura.habittracker.presentation.screens.stats.StatsScreen
import com.aura.habittracker.presentation.screens.stats.StatsViewModel

@Composable
fun AuraNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute != Screen.Settings.route

    Scaffold(
        bottomBar = {
            AuraBottomNavigationBar(
                navController = navController,
                visible = showBottomBar
            )
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Dashboard.route,
            modifier = modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            composable(Screen.Dashboard.route) {
                val viewModel: DashboardViewModel = hiltViewModel()
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) }
                )
            }

            composable(Screen.Habits.route) {
                val viewModel: HabitsViewModel = hiltViewModel()
                HabitsScreen(viewModel = viewModel)
            }

            composable(Screen.Calendar.route) {
                val viewModel: CalendarViewModel = hiltViewModel()
                CalendarScreen(viewModel = viewModel)
            }

            composable(Screen.Stats.route) {
                val viewModel: StatsViewModel = hiltViewModel()
                StatsScreen(viewModel = viewModel)
            }

            composable(Screen.Journal.route) {
                val viewModel: JournalViewModel = hiltViewModel()
                JournalScreen(viewModel = viewModel)
            }

            composable(Screen.Settings.route) {
                val viewModel: SettingsViewModel = hiltViewModel()
                SettingsScreen(
                    viewModel = viewModel,
                    onNavigateBack = { navController.popBackStack() }
                )
            }
        }
    }
}
