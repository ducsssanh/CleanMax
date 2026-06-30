package com.cleanmax.core

import com.cleanmax.core.util.FileSizeFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class FileSizeFormatterTest {
    @Test
    fun formatsBytesAndKilobytes() {
        assertEquals("512 B", FileSizeFormatter.format(512))
        assertEquals("1.0 KB", FileSizeFormatter.format(1024))
    }
}
