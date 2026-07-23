package com.cleanmax.ui.screens

import android.content.Context
import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.cleanmax.ui.ScreenFrame

@Composable
fun AppCacheScreen() {
    val context = LocalContext.current
    var message by remember { mutableStateOf<String?>(null) }

    ScreenFrame(title = "App cache", message = message) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CacheInfoCard(
                title = "System managed",
                value = "Android keeps each app cache inside its own sandbox."
            )
            CacheInfoCard(
                title = "Manual cleanup",
                value = "CleanMax opens system settings; the user clears cache there."
            )
            Button(
                onClick = {
                    message = openSettings(context, Settings.ACTION_MANAGE_APPLICATIONS_SETTINGS)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open apps settings")
            }
            Button(
                onClick = {
                    message = openSettings(context, Settings.ACTION_INTERNAL_STORAGE_SETTINGS)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Open storage settings")
            }
        }
    }
}

@Composable
private fun CacheInfoCard(title: String, value: String) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                value,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

private fun openSettings(context: Context, action: String): String? =
    runCatching {
        context.startActivity(Intent(action))
        null
    }.getOrElse {
        "Could not open system settings"
    }
