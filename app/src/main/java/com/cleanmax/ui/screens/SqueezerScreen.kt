package com.cleanmax.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.core.util.FileSizeFormatter
import com.cleanmax.ui.AccessStatusPill
import com.cleanmax.ui.ActionRow
import com.cleanmax.ui.ScreenFrame
import com.cleanmax.viewmodel.SqueezerViewModel
import java.io.File

@Composable
fun SqueezerScreen(viewModel: SqueezerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirm by remember { mutableStateOf(false) }
    val selectedCount = state.selectedPaths.size

    ScreenFrame(title = "Squeezer", loading = state.loading, message = state.message) {
        AccessStatusPill(state.accessLabel, state.canScan)
        Text("Quality ${state.quality}")
        Slider(
            value = state.quality.toFloat(),
            onValueChange = { viewModel.updateQuality(it.toInt()) },
            valueRange = 35f..95f,
            steps = 11,
            enabled = !state.loading
        )
        ActionRow(primaryText = "Find images", onPrimary = viewModel::findImages, enabled = !state.loading && state.canScan)
        Button(
            onClick = { confirm = true },
            enabled = selectedCount > 0 && !state.loading
        ) {
            Text("Compress selected ($selectedCount)")
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.images, key = { it.absolutePath }) { image ->
                ImageRow(
                    image = image,
                    checked = image.absolutePath in state.selectedPaths,
                    onToggle = { viewModel.toggle(image.absolutePath) }
                )
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Confirm compression") },
            text = { Text("$selectedCount anh | replace chi khi file moi nho hon") },
            confirmButton = {
                Button(onClick = {
                    confirm = false
                    viewModel.squeezeSelected()
                }) {
                    Text("Compress")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ImageRow(image: File, checked: Boolean, onToggle: () -> Unit) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = checked, onCheckedChange = { onToggle() })
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(image.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${FileSizeFormatter.format(image.length())} | ${image.absolutePath}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
