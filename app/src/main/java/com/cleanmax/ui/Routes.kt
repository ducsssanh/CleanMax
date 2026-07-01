package com.cleanmax.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Route(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Dashboard : Route("dashboard", "Home", Icons.Default.Home)
    data object Permissions : Route("permissions", "Permissions", Icons.Default.Settings)
    data object Analyzer : Route("analyzer", "Analyzer", Icons.Default.Search)
    data object Cleaner : Route("cleaner", "Cleaner", Icons.Default.Delete)
    data object Duplicate : Route("duplicate", "Duplicate", Icons.Default.ContentCopy)
    data object Squeezer : Route("squeezer", "Squeezer", Icons.Default.Image)
    data object Scheduler : Route("scheduler", "Scheduler", Icons.Default.Schedule)
    data object Extensions : Route("extensions", "Extensions", Icons.Default.Settings)
}

val MainRoutes = listOf(
    Route.Dashboard,
    Route.Analyzer,
    Route.Cleaner,
    Route.Duplicate,
    Route.Squeezer
)
