package com.cleanmax.feature.cleaner

import com.cleanmax.core.model.CleanupRule
import com.cleanmax.core.model.RiskLevel
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class SystemCleanerTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun matchesConfiguredLogRule() {
        val file = temp.newFile("demo.log")
        val rule = CleanupRule("log", "Log", ".*\\.log$", "Log file", RiskLevel.NORMAL)

        val match = SystemCleaner.matchRule(file, listOf(rule))

        assertEquals("log", match?.id)
    }

    @Test
    fun marksEmptyDirectoryAsJunk() {
        val dir: File = temp.newFolder("empty")

        val match = SystemCleaner.matchRule(dir, emptyList(), computedSize = 0)

        assertEquals("empty-dir", match?.id)
    }

    @Test
    fun ignoresUnmatchedFile() {
        val file = temp.newFile("keep.txt")

        assertNull(SystemCleaner.matchRule(file, emptyList()))
    }
}
