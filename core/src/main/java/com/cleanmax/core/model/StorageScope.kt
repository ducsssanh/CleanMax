package com.cleanmax.core.model

sealed class StorageScope {
    data class FullDevice(val rootPath: String) : StorageScope()
    data class LimitedMedia(val rootPath: String) : StorageScope()
    data class SafTree(val uri: String) : StorageScope()
}

enum class ScanMode {
    FULL_DEVICE,
    LIMITED_MEDIA,
    SAF_TREE,
    NO_ACCESS
}

data class StoragePermissionState(
    val mediaGranted: Boolean = false,
    val allFilesGranted: Boolean = false,
    val notificationGranted: Boolean = true,
    val safTreeGranted: Boolean = false,
    val scanMode: ScanMode = ScanMode.NO_ACCESS
) {
    val canRunFullScan: Boolean
        get() = allFilesGranted || safTreeGranted

    val canRunMediaScan: Boolean
        get() = allFilesGranted || mediaGranted || safTreeGranted

    val statusLabel: String
        get() = when (scanMode) {
            ScanMode.FULL_DEVICE -> "Full device scan"
            ScanMode.SAF_TREE -> "Folder access ready"
            ScanMode.LIMITED_MEDIA -> "Limited media scan"
            ScanMode.NO_ACCESS -> "Enable full scan"
        }
}
