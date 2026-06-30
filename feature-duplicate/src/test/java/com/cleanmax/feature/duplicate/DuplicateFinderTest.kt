package com.cleanmax.feature.duplicate

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class DuplicateFinderTest {
    @get:Rule
    val temp = TemporaryFolder()

    @Test
    fun groupsFilesByIdenticalHash() {
        val first = temp.newFile("a.txt").apply { writeText("same") }
        val second = temp.newFile("b.txt").apply { writeText("same") }
        val third = temp.newFile("c.txt").apply { writeText("different") }

        val groups = DuplicateFinder.groupDuplicates(listOf(first, second, third))

        assertEquals(1, groups.size)
        assertEquals(2, groups.single().files.size)
        assertEquals(first.length(), groups.single().reclaimableBytes)
    }
}
