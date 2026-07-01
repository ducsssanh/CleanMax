package com.cleanmax.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.ui.ScreenFrame
import com.cleanmax.viewmodel.SchedulerViewModel

@Composable
fun SchedulerScreen(viewModel: SchedulerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val config = state.config
    ScreenFrame(title = "Scheduler", message = state.message) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingCard(title = "Enabled", value = if (config.enabled) "On" else "Off") {
                Switch(checked = config.enabled, onCheckedChange = viewModel::setEnabled)
            }
            SettingCard(title = "Interval", value = "${config.intervalHours} hours") {
                Slider(
                    value = config.intervalHours.toFloat(),
                    onValueChange = { viewModel.setInterval(it.toLong()) },
                    valueRange = 1f..72f,
                    steps = 70
                )
            }
            SettingCard(title = "Charging", value = if (config.requiresCharging) "Required" else "Any") {
                Switch(checked = config.requiresCharging, onCheckedChange = viewModel::setRequiresCharging)
            }
            SettingCard(title = "Battery", value = if (config.requiresBatteryNotLow) "Not low" else "Any") {
                Switch(checked = config.requiresBatteryNotLow, onCheckedChange = viewModel::setRequiresBatteryNotLow)
            }
        }
    }
}

@Composable
private fun SettingCard(title: String, value: String, trailing: @Composable () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(value, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            trailing()
        }
    }
}
