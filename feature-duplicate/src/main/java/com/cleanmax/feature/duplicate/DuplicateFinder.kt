package com.cleanmax.feature.duplicate

import com.cleanmax.core.data.OperationLogger
import com.cleanmax.core.model.DuplicateFile
import com.cleanmax.core.model.DuplicateGroup
import com.cleanmax.core.model.OperationStatus
import com.cleanmax.core.model.OperationType
import com.cleanmax.core.model.StorageScope
import com.cleanmax.core.scanner.FileGateway
import com.cleanmax.core.util.Hashing
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

class DuplicateFinder(
    private val fileGateway: FileGateway,
    private val operationLogger: OperationLogger
) {
    suspend fun scan(rootPath: String): List<DuplicateGroup> = scan(StorageScope.FullDevice(rootPath))

    suspend fun scan(scope: StorageScope): List<DuplicateGroup> = withContext(Dispatchers.IO) {
        val rootPath = scopeRootPath(scope) ?: return@withContext unsupportedScope()
        val root = File(rootPath)
        if (!root.exists()) return@withContext emptyList()
        val files = collectFiles(root)
        val groups = groupDuplicates(files)
        operationLogger.log(
            type = OperationType.DUPLICATE_SCAN,
            status = OperationStatus.SUCCESS,
            message = "Da tim thay ${groups.sumOf { it.files.size }} file trong nhom trung",
            affectedItems = groups.sumOf { it.files.size },
            affectedBytes = groups.sumOf { it.reclaimableBytes }
        )
        groups
    }

    suspend fun deleteDuplicateCopies(groups: List<DuplicateGroup>): Int = withContext(Dispatchers.IO) {
        var deleted = 0
        var bytes = 0L
        for (group in groups) {
            group.files.filterNot { it.keep }.forEach { duplicate ->
                coroutineContext.ensureActive()
                if (fileGateway.delete(File(duplicate.path))) {
                    deleted++
                    bytes += duplicate.sizeBytes
                }
            }
        }
        operationLogger.log(
            type = OperationType.CLEAN,
            status = OperationStatus.SUCCESS,
            message = "Da xoa $deleted ban sao trung lap",
            affectedItems = deleted,
            affectedBytes = bytes
        )
        deleted
    }

    private suspend fun collectFiles(root: File): List<File> {
        val result = mutableListOf<File>()
        suspend fun visit(file: File) {
            coroutineContext.ensureActive()
            if (file.isFile && file.length() > 0L) {
                result += file
            } else if (file.isDirectory) {
                file.listFiles()?.forEach { visit(it) }
            }
        }
        visit(root)
        return result
    }

    companion object {
        fun groupDuplicates(files: List<File>): List<DuplicateGroup> {
            return files
                .groupBy { it.length() }
                .filterKeys { it > 0L }
                .values
                .filter { it.size > 1 }
                .flatMap { sameSizeFiles ->
                    sameSizeFiles
                        .groupBy { Hashing.sha256(it) }
                        .filterValues { it.size > 1 }
                        .map { (hash, duplicates) ->
                            val sorted = duplicates.sortedByDescending { it.lastModified() }
                            DuplicateGroup(
                                hash = hash,
                                sizeBytes = sorted.first().length(),
                                files = sorted.mapIndexed { index, file ->
                                    DuplicateFile(
                                        path = file.absolutePath,
                                        sizeBytes = file.length(),
                                        lastModified = file.lastModified(),
                                        keep = index == 0
                                    )
                                }
                            )
                        }
                }
                .sortedByDescending { it.reclaimableBytes }
        }
    }

    private suspend fun unsupportedScope(): List<DuplicateGroup> {
        operationLogger.log(
            type = OperationType.DUPLICATE_SCAN,
            status = OperationStatus.FAILED,
            message = "Storage scope nay chua ho tro duplicate scan",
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
