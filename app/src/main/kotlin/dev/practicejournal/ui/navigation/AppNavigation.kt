package dev.practicejournal.ui.navigation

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
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import dev.practicejournal.ui.calendar.CalendarScreen
import dev.practicejournal.ui.goals.GoalsScreen
import dev.practicejournal.ui.settings.SettingsScreen
import dev.practicejournal.ui.theme.AppTheme
import dev.practicejournal.ui.weekly.WeeklyListScreen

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
            composable(Tab.Calendar.route) { CalendarScreen() }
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
                NavigationBarItem(
                    selected = current?.hierarchy?.any { it.route == tab.route } == true,
                    onClick = {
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
