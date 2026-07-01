package com.cleanmax.core.settings

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Environment
import androidx.core.content.ContextCompat
import com.cleanmax.core.model.ScanMode
import com.cleanmax.core.model.StoragePermissionState
import com.cleanmax.core.model.StorageScope
import com.cleanmax.core.scanner.DefaultRoots
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

class StorageAccessRepository(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val refreshSignal = MutableStateFlow(0)

    val permissionState: Flow<StoragePermissionState> =
        combine(settingsRepository.selectedTreeUri, refreshSignal) { treeUri, _ ->
            buildState(treeUri)
        }

    fun refresh() {
        refreshSignal.value += 1
    }

    fun defaultScope(): StorageScope {
        val treeUri = settingsRepository.currentSelectedTreeUri
        return when {
            hasAllFilesAccess() -> StorageScope.FullDevice(DefaultRoots.storageRoot().absolutePath)
            treeUri != null -> StorageScope.SafTree(treeUri)
            hasMediaReadAccess() -> StorageScope.LimitedMedia(DefaultRoots.storageRoot().absolutePath)
            else -> StorageScope.LimitedMedia(DefaultRoots.storageRoot().absolutePath)
        }
    }

    fun canRunFullScan(): Boolean = hasAllFilesAccess() || settingsRepository.currentSelectedTreeUri != null

    private fun buildState(treeUri: String?): StoragePermissionState {
        val allFiles = hasAllFilesAccess()
        val media = hasMediaReadAccess()
        val scanMode = when {
            allFiles -> ScanMode.FULL_DEVICE
            treeUri != null -> ScanMode.SAF_TREE
            media -> ScanMode.LIMITED_MEDIA
            else -> ScanMode.NO_ACCESS
        }
        return StoragePermissionState(
            mediaGranted = media,
            allFilesGranted = allFiles,
            notificationGranted = hasNotificationAccess(),
            safTreeGranted = treeUri != null,
            scanMode = scanMode
        )
    }

    private fun hasAllFilesAccess(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.R || Environment.isExternalStorageManager()

    private fun hasMediaReadAccess(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_IMAGES) == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.READ_MEDIA_VIDEO) == PackageManager.PERMISSION_GRANTED
        } else {
            ContextCompat.checkSelfPermission(context, Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED ||
                hasAllFilesAccess()
        }
    }

    private fun hasNotificationAccess(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
    }
}
