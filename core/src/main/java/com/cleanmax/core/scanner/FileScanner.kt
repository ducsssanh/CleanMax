package com.cleanmax.core.scanner

import com.cleanmax.core.model.ScanCategory
import com.cleanmax.core.model.ScanItem
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext

class FileScanner {
    suspend fun scan(root: File, category: ScanCategory = ScanCategory.ANALYZER): List<ScanItem> =
        withContext(Dispatchers.IO) {
            if (!root.exists()) return@withContext emptyList()
            val results = mutableListOf<ScanItem>()
            measure(root, root, category, results)
            results.sortedByDescending { it.sizeBytes }
        }

    private suspend fun measure(
        root: File,
        file: File,
        category: ScanCategory,
        results: MutableList<ScanItem>
    ): Long {
        coroutineContext.ensureActive()
        val size = if (file.isFile) {
            file.length()
        } else {
            file.listFiles()
                ?.sumOf { child -> measure(root, child, category, results) }
                ?: 0L
        }

        if (file != root) {
            results += ScanItem(
                id = file.absolutePath,
                name = file.name.ifBlank { file.absolutePath },
                path = file.absolutePath,
                sizeBytes = size,
                isDirectory = file.isDirectory,
                category = category,
                reason = if (file.isDirectory) "Thu muc trong cay scan" else "File trong cay scan",
                lastModified = file.lastModified()
            )
        }
        return size
    }
}
