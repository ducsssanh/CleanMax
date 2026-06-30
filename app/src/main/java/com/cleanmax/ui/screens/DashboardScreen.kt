package com.cleanmax.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.core.util.FileSizeFormatter
import com.cleanmax.ui.LogRow
import com.cleanmax.ui.Route
import com.cleanmax.ui.ScreenFrame
import com.cleanmax.ui.ToolTile
import com.cleanmax.viewmodel.DashboardViewModel

@Composable
fun DashboardScreen(
    onNavigate: (String) -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ScreenFrame(title = "CleanMax") {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    state.rootPath,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            item {
                ToolTile(
                    label = "Permission Center",
                    value = state.selectedTreeUri ?: "Root path + SAF",
                    icon = Icons.Default.Settings,
                    onClick = { onNavigate(Route.Permissions.route) }
                )
            }
            item {
                ToolTile(
                    label = "Analyzer",
                    value = FileSizeFormatter.format(state.totalBytes),
                    icon = Icons.Default.Search,
                    onClick = { onNavigate(Route.Analyzer.route) }
                )
            }
            item {
                ToolTile(
                    label = "Cleaner",
                    value = FileSizeFormatter.format(state.cleanableBytes),
                    icon = Icons.Default.Delete,
                    onClick = { onNavigate(Route.Cleaner.route) }
                )
            }
            item {
                ToolTile(
                    label = "Duplicate",
                    value = FileSizeFormatter.format(state.duplicateBytes),
                    icon = Icons.Default.Search,
                    onClick = { onNavigate(Route.Duplicate.route) }
                )
            }
            item {
                ToolTile(
                    label = "Squeezer",
                    value = FileSizeFormatter.format(state.squeezedBytes),
                    icon = Icons.Default.Image,
                    onClick = { onNavigate(Route.Squeezer.route) }
                )
            }
            item {
                ToolTile(
                    label = "Scheduler",
                    value = "Scan-only worker",
                    icon = Icons.Default.Schedule,
                    onClick = { onNavigate(Route.Scheduler.route) }
                )
            }
            item {
                ToolTile(
                    label = "AppCleaner / Hibernator",
                    value = "Optional demo",
                    icon = Icons.Default.Settings,
                    onClick = { onNavigate(Route.Extensions.route) }
                )
            }
            item {
                Text(
                    "Recent logs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(state.recentLogs, key = { it.id }) { log ->
                LogRow(log)
            }
        }
    }
}
