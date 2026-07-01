package com.cleanmax.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.core.util.FileSizeFormatter
import com.cleanmax.ui.AccessStatusPill
import com.cleanmax.ui.ActionRow
import com.cleanmax.ui.ScanItemRow
import com.cleanmax.ui.ScreenFrame
import com.cleanmax.viewmodel.AnalyzerViewModel

@Composable
fun AnalyzerScreen(viewModel: AnalyzerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var confirmDelete by remember { mutableStateOf(false) }
    val selected = state.items.filter { it.id in state.selectedIds }

    ScreenFrame(title = "Analyzer", loading = state.loading, message = state.message) {
        AccessStatusPill(state.accessLabel, state.canScan)
        ActionRow(
            primaryText = "Scan",
            onPrimary = viewModel::analyze,
            secondaryText = if (state.selectedIds.size == state.items.size && state.items.isNotEmpty()) "Clear" else "Select all",
            onSecondary = {
                if (state.selectedIds.size == state.items.size && state.items.isNotEmpty()) {
                    viewModel.clearSelection()
                } else {
                    viewModel.selectAllVisible()
                }
            },
            enabled = !state.loading && state.canScan
        )
        Button(
            onClick = { confirmDelete = true },
            enabled = selected.isNotEmpty() && !state.loading
        ) {
            Text("Delete selected (${selected.size})")
        }
        LazyColumn(
            modifier = androidx.compose.ui.Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.items, key = { it.id }) { item ->
                ScanItemRow(
                    item = item,
                    checked = item.id in state.selectedIds,
                    onCheckedChange = { viewModel.toggle(item.id) }
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Confirm delete") },
            text = {
                Text("${selected.size} muc | ${FileSizeFormatter.format(selected.sumOf { it.sizeBytes })}")
            },
            confirmButton = {
                Button(onClick = {
                    confirmDelete = false
                    viewModel.deleteSelected()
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
