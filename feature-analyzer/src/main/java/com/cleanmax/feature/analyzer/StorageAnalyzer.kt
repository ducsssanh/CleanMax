package com.cleanmax.feature.analyzer

import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.ScanCategory
import com.cleanmax.core.model.ScanItem
import com.cleanmax.core.scanner.FileScanner
import java.io.File

class StorageAnalyzer(
    private val fileScanner: FileScanner,
    private val operationLogger: OperationLogger
) {
    suspend fun analyze(rootPath: String): List<ScanItem> {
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
}
