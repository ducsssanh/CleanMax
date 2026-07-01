package com.cleanmax

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.cleanmax.ui.CleanMaxTheme
import com.cleanmax.ui.MainRoutes
import com.cleanmax.ui.PermissionGate
import com.cleanmax.ui.Route
import com.cleanmax.ui.screens.AnalyzerScreen
import com.cleanmax.ui.screens.CleanerScreen
import com.cleanmax.ui.screens.DashboardScreen
import com.cleanmax.ui.screens.DuplicateScreen
import com.cleanmax.ui.screens.ExtensionsScreen
import com.cleanmax.ui.screens.PermissionScreen
import com.cleanmax.ui.screens.SchedulerScreen
import com.cleanmax.ui.screens.SqueezerScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CleanMaxTheme {
                CleanMaxApp()
            }
        }
    }
}

@Composable
private fun CleanMaxApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 3.dp
            ) {
                MainRoutes.forEach { route ->
                    val selected = currentDestination?.hierarchy?.any { it.route == route.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigateToMainRoute(route)
                        },
                        icon = { Icon(route.icon, contentDescription = route.label) },
                        label = { Text(route.label) }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Route.Dashboard.route,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Route.Dashboard.route) {
                DashboardScreen(onNavigate = navController::navigate)
            }
            composable(Route.Permissions.route) {
                PermissionScreen()
            }
            composable(Route.Analyzer.route) {
                AnalyzerScreen()
            }
            composable(Route.Cleaner.route) {
                CleanerScreen()
            }
            composable(Route.Duplicate.route) {
                DuplicateScreen()
            }
            composable(Route.Squeezer.route) {
                SqueezerScreen()
            }
            composable(Route.Scheduler.route) {
                SchedulerScreen()
            }
            composable(Route.Extensions.route) {
                ExtensionsScreen()
            }
        }
        PermissionGate()
    }
}

private fun NavHostController.navigateToMainRoute(route: Route) {
    if (route == Route.Dashboard) {
        val popped = popBackStack(Route.Dashboard.route, inclusive = false)
        if (!popped) {
            navigate(Route.Dashboard.route) {
                launchSingleTop = true
            }
        }
        return
    }

    navigate(route.route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
