package com.cleanmax.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.cleanmax.viewmodel.PermissionViewModel

@Composable
fun PermissionGate(
    viewModel: PermissionViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val permission = state.permissionState

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshPermissions()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(permission.canRunFullScan) {
        if (permission.canRunFullScan) {
            viewModel.completeOnboarding()
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        viewModel.refreshPermissions()
    }

    if (!state.onboardingCompleted) {
        AlertDialog(
            onDismissRequest = {},
            title = { Text("Enable CleanMax scan") },
            text = {
                Text("CleanMax needs storage access to scan and clean shared files. Android will ask you to confirm this in system settings.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!openAllFilesAccessSettings(context)) {
                            permissionLauncher.launch(arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE))
                        }
                    }
                ) {
                    Text("Enable full scan")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_MEDIA_IMAGES,
                                    Manifest.permission.READ_MEDIA_VIDEO,
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                            )
                            viewModel.completeOnboarding()
                        } else {
                            viewModel.completeOnboarding()
                        }
                    }
                ) {
                    Text(if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) "Limited mode" else "Continue")
                }
            }
        )
    }
}
