package com.cleanmax.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.core.model.DuplicateGroup
import com.cleanmax.core.util.FileSizeFormatter
import com.cleanmax.ui.AccessStatusPill
import com.cleanmax.ui.ActionRow
import com.cleanmax.ui.ScreenFrame
import com.cleanmax.viewmodel.DuplicateViewModel

@Composable
fun DuplicateScreen(viewModel: DuplicateViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val reclaimable = state.groups.sumOf { it.reclaimableBytes }

    ScreenFrame(title = "Duplicate", loading = state.loading, message = state.message) {
        AccessStatusPill(state.accessLabel, state.canScan)
        ActionRow(primaryText = "Scan", onPrimary = viewModel::scan, enabled = !state.loading && state.canScan)
        Button(
            onClick = { confirmDelete = true },
            enabled = state.groups.isNotEmpty() && !state.loading
        ) {
            Text("Delete copies (${FileSizeFormatter.format(reclaimable)})")
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.groups, key = { it.hash }) { group ->
                DuplicateGroupCard(group)
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Confirm duplicate cleanup") },
            text = { Text("${state.groups.size} nhom | ${FileSizeFormatter.format(reclaimable)}") },
            confirmButton = {
                Button(onClick = {
                    confirmDelete = false
                    viewModel.deleteCopies()
                }) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { confirmDelete = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun DuplicateGroupCard(group: DuplicateGroup) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                "${group.duplicateCount} files | ${FileSizeFormatter.format(group.reclaimableBytes)} reclaimable",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            group.files.take(4).forEach { file ->
                Text(
                    "${if (file.keep) "KEEP" else "DEL"} ${file.path}",
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = if (file.keep) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
