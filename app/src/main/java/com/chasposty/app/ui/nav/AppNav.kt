package com.chasposty.app.ui.nav

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.chasposty.app.R
import com.chasposty.app.data.MealRepository
import com.chasposty.app.ui.screens.HistoryScreen
import com.chasposty.app.ui.screens.HomeScreen
import com.chasposty.app.ui.screens.SosScreen

private const val ROUTE_HOME = "home"
private const val ROUTE_HISTORY = "history"
private const val ROUTE_SOS = "sos"

@Composable
fun AppNav(repository: MealRepository) {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            val backStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.hierarchy?.firstOrNull()?.route
            NavigationBar {
                NavigationBarItem(
                    selected = currentRoute == ROUTE_HOME,
                    onClick = {
                        navController.navigate(ROUTE_HOME) {
                            popUpTo(navController.graph.findStartDestination().id)
                        }
                    },
                    icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_home)) }
                )
                NavigationBarItem(
                    selected = currentRoute == ROUTE_HISTORY,
                    onClick = {
                        navController.navigate(ROUTE_HISTORY) {
                            popUpTo(navController.graph.findStartDestination().id)
                        }
                    },
                    icon = { Icon(Icons.Filled.History, contentDescription = null) },
                    label = { Text(stringResource(R.string.nav_history)) }
                )
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = ROUTE_HOME,
            modifier = Modifier.padding(padding)
        ) {
            composable(ROUTE_HOME) {
                HomeScreen(repository = repository, onSosClick = { navController.navigate(ROUTE_SOS) })
            }
            composable(ROUTE_HISTORY) {
                HistoryScreen(repository = repository)
            }
            composable(ROUTE_SOS) {
                SosScreen(repository = repository, onDone = { navController.popBackStack() })
            }
        }
    }
}
