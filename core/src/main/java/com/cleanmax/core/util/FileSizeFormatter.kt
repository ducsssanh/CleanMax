package com.cleanmax.core.util

import java.util.Locale
import kotlin.math.abs

object FileSizeFormatter {
    fun format(bytes: Long): String {
        if (abs(bytes) < 1024) return "$bytes B"
        var value = bytes.toDouble()
        val units = arrayOf("KB", "MB", "GB", "TB")
        var unitIndex = -1
        do {
            value /= 1024.0
            unitIndex++
        } while (abs(value) >= 1024 && unitIndex < units.lastIndex)
        return String.format(Locale.US, "%.1f %s", value, units[unitIndex])
    }
}
