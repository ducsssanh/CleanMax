package com.cleanmax.core.model

data class DuplicateFile(
    val path: String,
    val sizeBytes: Long,
    val lastModified: Long,
    val keep: Boolean
)

data class DuplicateGroup(
    val hash: String,
    val sizeBytes: Long,
    val files: List<DuplicateFile>
) {
    val duplicateCount: Int = files.size
    val reclaimableBytes: Long = (files.size - 1).coerceAtLeast(0) * sizeBytes
}
