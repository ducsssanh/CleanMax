package com.cleanmax.feature.analyzer

import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.ScanCategory
import com.cleanmax.core.model.ScanItem
import com.cleanmax.core.model.StorageScope
import com.cleanmax.core.scanner.FileGateway
import com.cleanmax.core.scanner.FileScanner
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

class StorageAnalyzer(
    private val fileScanner: FileScanner,
    private val fileGateway: FileGateway,
    private val operationLogger: OperationLogger
) {
    suspend fun analyze(rootPath: String): List<ScanItem> =
        analyze(StorageScope.FullDevice(rootPath))

    suspend fun analyze(scope: StorageScope): List<ScanItem> {
        val rootPath = scopeRootPath(scope) ?: return unsupportedScope()
        val items = fileScanner.scan(File(rootPath), ScanCategory.ANALYZER)
        operationLogger.log(
            type = OperationType.ANALYZE,
            status = OperationStatus.SUCCESS,
            message = "Da phan tich ${items.size} file/thu muc",
            affectedItems = items.size,
            affectedBytes = items.firstOrNull()?.sizeBytes ?: items.sumOf { it.sizeBytes }
        )
        return items
    }

    suspend fun delete(items: List<ScanItem>): Int = withContext(Dispatchers.IO) {
        var deleted = 0
        var bytes = 0L
        for (item in items) {
            coroutineContext.ensureActive()
            if (fileGateway.delete(File(item.path))) {
                deleted++
                bytes += item.sizeBytes
            }
        }
        operationLogger.log(
            type = OperationType.CLEAN,
            status = if (deleted == items.size) OperationStatus.SUCCESS else OperationStatus.PARTIAL,
            message = "Da xoa $deleted/${items.size} muc tu Analyzer",
            affectedItems = deleted,
            affectedBytes = bytes
        )
        deleted
    }

    private suspend fun unsupportedScope(): List<ScanItem> {
        operationLogger.log(
            type = OperationType.ANALYZE,
            status = OperationStatus.FAILED,
            message = "Storage scope nay chua ho tro scan truc tiep",
            affectedItems = 0,
            affectedBytes = 0L
        )
        return emptyList()
    }

    private fun scopeRootPath(scope: StorageScope): String? =
        when (scope) {
            is StorageScope.FullDevice -> scope.rootPath
            is StorageScope.LimitedMedia -> scope.rootPath
            is StorageScope.SafTree -> null
        }
}
