package com.cleanmax.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.ui.ActionRow
import com.cleanmax.ui.ScanItemRow
import com.cleanmax.ui.ScreenFrame
import com.cleanmax.viewmodel.AnalyzerViewModel

@Composable
fun AnalyzerScreen(viewModel: AnalyzerViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    ScreenFrame(title = "Analyzer", loading = state.loading, message = state.message) {
        Text(state.rootPath, maxLines = 1, overflow = TextOverflow.Ellipsis)
        ActionRow(primaryText = "Scan", onPrimary = viewModel::analyze, enabled = !state.loading)
        LazyColumn(
            modifier = androidx.compose.ui.Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(state.items, key = { it.id }) { item ->
                ScanItemRow(item)
            }
        }
    }
}
