package com.cleanmax.feature.cleaner

import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.db.CleanupRuleDao
import com.cleanmax.core.model.CleanupRule
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.ScanCategory
import com.cleanmax.core.model.ScanItem
import com.cleanmax.core.model.StorageScope
import com.cleanmax.core.scanner.FileGateway
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

class SystemCleaner(
    private val cleanupRuleDao: CleanupRuleDao,
    private val fileGateway: FileGateway,
    private val operationLogger: OperationLogger
) {
    suspend fun scan(rootPath: String): List<ScanItem> = scan(StorageScope.FullDevice(rootPath))

    suspend fun scan(scope: StorageScope): List<ScanItem> = withContext(Dispatchers.IO) {
        val rootPath = scopeRootPath(scope) ?: return@withContext unsupportedScope()
        val root = File(rootPath)
        if (!root.exists()) return@withContext emptyList()
        val rules = cleanupRuleDao.all().map { it.toDomain() }
        val matches = mutableListOf<ScanItem>()
        walk(root, root, rules, matches)
        operationLogger.log(
            type = OperationType.CLEAN,
            status = OperationStatus.SUCCESS,
            message = "Da tim thay ${matches.size} muc co the don",
            affectedItems = matches.size,
            affectedBytes = matches.sumOf { it.sizeBytes }
        )
        matches.sortedByDescending { it.sizeBytes }
    }

    suspend fun delete(items: List<ScanItem>): Int = withContext(Dispatchers.IO) {
        var deleted = 0
        var bytes = 0L
        for (item in items) {
            coroutineContext.ensureActive()
            val file = File(item.path)
            if (fileGateway.delete(file)) {
                deleted++
                bytes += item.sizeBytes
            }
        }
        operationLogger.log(
            type = OperationType.CLEAN,
            status = if (deleted == items.size) OperationStatus.SUCCESS else OperationStatus.PARTIAL,
            message = "Da xoa $deleted/${items.size} muc",
            affectedItems = deleted,
            affectedBytes = bytes
        )
        deleted
    }

    private suspend fun walk(
        root: File,
        file: File,
        rules: List<CleanupRule>,
        matches: MutableList<ScanItem>
    ): Long {
        coroutineContext.ensureActive()
        val children = if (file.isDirectory) file.listFiles().orEmpty() else emptyArray()
        val size = if (file.isFile) file.length() else children.sumOf { walk(root, it, rules, matches) }
        if (file != root) {
            val rule = matchRule(file, rules, size)
            if (rule != null) {
                matches += ScanItem(
                    id = file.absolutePath,
                    name = file.name,
                    path = file.absolutePath,
                    sizeBytes = size,
                    isDirectory = file.isDirectory,
                    category = ScanCategory.SYSTEM_CLEANER,
                    reason = rule.reason,
                    riskLevel = rule.riskLevel,
                    lastModified = file.lastModified()
                )
            }
        }
        return size
    }

    companion object {
        fun matchRule(file: File, rules: List<CleanupRule>, computedSize: Long = file.length()): CleanupRule? {
            if (file.isDirectory && computedSize == 0L) {
                return CleanupRule(
                    id = "empty-dir",
                    name = "Empty folder",
                    pattern = "",
                    reason = "Thu muc rong",
                    riskLevel = com.cleanmax.core.model.RiskLevel.NORMAL
                )
            }
            val normalizedPath = file.absolutePath.replace(File.separatorChar, '/')
            return rules.firstOrNull { rule ->
                Regex(rule.pattern, RegexOption.IGNORE_CASE).matches(normalizedPath)
            }
        }
    }

    private suspend fun unsupportedScope(): List<ScanItem> {
        operationLogger.log(
            type = OperationType.CLEAN,
            status = OperationStatus.FAILED,
            message = "Storage scope nay chua ho tro don truc tiep",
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
