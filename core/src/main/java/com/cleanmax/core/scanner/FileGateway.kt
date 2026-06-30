package com.cleanmax.core.scanner

import java.io.File

interface FileGateway {
    suspend fun delete(file: File): Boolean
}

class StandardFileGateway : FileGateway {
    override suspend fun delete(file: File): Boolean {
        if (!file.exists()) return true
        return if (file.isDirectory) {
            file.deleteRecursively()
        } else {
            file.delete()
        }
    }
}
