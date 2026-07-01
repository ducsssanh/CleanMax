package com.cleanmax.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.BuildConfig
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

    ScreenFrame(title = "CleanMax", message = state.actionMessage) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                RootStatusPanel(
                    accessLabel = state.accessLabel,
                    fullScanReady = state.permissionState.canRunFullScan,
                    onClick = { onNavigate(Route.Permissions.route) }
                )
            }
            item {
                MetricRow {
                    MetricTile(
                        label = "Analyzer",
                        value = FileSizeFormatter.format(state.totalBytes),
                        icon = Icons.Default.Search,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigate(Route.Analyzer.route) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Cleaner",
                        value = FileSizeFormatter.format(state.cleanableBytes),
                        icon = Icons.Default.Delete,
                        accent = MaterialTheme.colorScheme.tertiary,
                        onClick = { onNavigate(Route.Cleaner.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                MetricRow {
                    MetricTile(
                        label = "Duplicate",
                        value = FileSizeFormatter.format(state.duplicateBytes),
                        icon = Icons.Default.ContentCopy,
                        accent = MaterialTheme.colorScheme.secondary,
                        onClick = { onNavigate(Route.Duplicate.route) },
                        modifier = Modifier.weight(1f)
                    )
                    MetricTile(
                        label = "Squeezer",
                        value = FileSizeFormatter.format(state.squeezedBytes),
                        icon = Icons.Default.Image,
                        accent = MaterialTheme.colorScheme.primary,
                        onClick = { onNavigate(Route.Squeezer.route) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            item {
                Text(
                    "Tools",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                ToolTile(
                    label = "Permission Center",
                    value = state.accessLabel,
                    icon = Icons.Default.Settings,
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = { onNavigate(Route.Permissions.route) }
                )
            }
            if (BuildConfig.DEBUG) {
                item {
                    DevDataPanel(
                        onSeed = viewModel::seedDemoData,
                        onClear = viewModel::clearDemoData
                    )
                }
            }
            item {
                ToolTile(
                    label = "Scheduler",
                    value = "Scan-only worker",
                    icon = Icons.Default.Schedule,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = { onNavigate(Route.Scheduler.route) }
                )
            }
            item {
                ToolTile(
                    label = "AppCleaner / Hibernator",
                    value = "Optional demo",
                    icon = Icons.Default.Settings,
                    accent = MaterialTheme.colorScheme.tertiary,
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

@Composable
private fun RootStatusPanel(accessLabel: String, fullScanReady: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                ) {
                    Icon(
                        Icons.Default.Settings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(9.dp).size(22.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Storage access", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                    Text(
                        accessLabel,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Text(
                if (fullScanReady) "Ready to scan shared storage" else "Grant access to unlock full scan",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

@Composable
private fun DevDataPanel(onSeed: () -> Unit, onClear: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.62f)),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Developer data", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(onClick = onSeed, modifier = Modifier.weight(1f)) {
                    Text("Feed demo data")
                }
                OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) {
                    Text("Clear demo data")
                }
            }
        }
    }
}

@Composable
private fun MetricRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = accent.copy(alpha = 0.14f)
            ) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.padding(8.dp).size(20.dp)
                )
            }
            Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(value, style = MaterialTheme.typography.titleLarge, color = accent, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
