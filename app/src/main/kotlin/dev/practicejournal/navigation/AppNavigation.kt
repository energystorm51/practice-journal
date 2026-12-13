package dev.practicejournal.navigation

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.practicejournal.calendar.CalendarScreen
import dev.practicejournal.day.DayScreen
import dev.practicejournal.goals.GoalsScreen
import dev.practicejournal.settings.SettingsScreen
import dev.practicejournal.theme.AppTheme
import dev.practicejournal.weekly.WeeklyListScreen

/** The app's frame: the bottom tabs and the screen above them. 日历 is home. */
@Composable
fun AppNavigation(navController: NavHostController = rememberNavController()) {
    Scaffold(
        containerColor = AppTheme.colors.background,
        bottomBar = { TabBar(navController) },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Tab.Calendar.route,
            modifier = Modifier.padding(innerPadding),
        ) {
            navigation(startDestination = CALENDAR_MONTH_ROUTE, route = Tab.Calendar.route) {
                composable(CALENDAR_MONTH_ROUTE) {
                    CalendarScreen(onOpenDay = { date -> navController.navigate(dayRoute(date)) })
                }
                composable(DAY_ROUTE) {
                    DayScreen(
                        onOpenDay = { date ->
                            // Moving day by day replaces the day screen, so Back returns to the month.
                            navController.navigate(dayRoute(date)) {
                                popUpTo(DAY_ROUTE) { inclusive = true }
                            }
                        },
                        onBackToMonth = { navController.popBackStack(CALENDAR_MONTH_ROUTE, inclusive = false) },
                    )
                }
            }
            composable(Tab.Weekly.route) { WeeklyListScreen() }
            composable(Tab.Goals.route) { GoalsScreen() }
            composable(Tab.Settings.route) { SettingsScreen() }
        }
    }
}

@Composable
private fun TabBar(navController: NavHostController) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination

    Column {
        HorizontalDivider(color = AppTheme.colors.border)
        NavigationBar(containerColor = AppTheme.colors.surface) {
            Tab.entries.forEach { tab ->
                val selected = current?.hierarchy?.any { it.route == tab.route } == true
                NavigationBarItem(
                    selected = selected,
                    onClick = {
                        if (selected) {
                            // Tapping the tab you're on goes back to its first screen:
                            // 日历 from a day returns to the month.
                            if (tab == Tab.Calendar) navController.popBackStack(CALENDAR_MONTH_ROUTE, inclusive = false)
                            return@NavigationBarItem
                        }
                        navController.navigate(tab.route) {
                            // One copy of each tab, each keeping its scroll and state,
                            // and Back from any tab returns to 日历 before leaving the app.
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = { Icon(painterResource(tab.icon), contentDescription = null) },
                    label = { Text(stringResource(tab.label)) },
                )
            }
        }
    }
}
