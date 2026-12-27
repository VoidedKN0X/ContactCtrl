package com.vknxworks.contactctrl.background

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class HalfBackupTest {
    @get:Rule val folder = TemporaryFolder()
    private val asked = mutableListOf<String>()
    private fun mark() = File(folder.root, "mark")
    private fun left(gone: Boolean): Unit = HalfBackup(mark()).remove { asked += it; gone }

    @Test fun aWholeBackupIsLeftAlone() {
        HalfBackup(mark()).run { begin("content://made-up/1"); end() }
        left(true)
        assertEquals(emptyList<String>(), asked)
    }

    @Test fun theHalfOneIsRemovedOnce() {
        HalfBackup(mark()).begin("content://made-up/1")
        left(true)
        left(true)
        assertEquals(listOf("content://made-up/1"), asked)
        assertFalse(mark().exists())
    }

    @Test fun whatCouldNotBeRemovedIsTriedAgain() {
        HalfBackup(mark()).begin("content://made-up/1")
        left(false)
        assertTrue(mark().exists())
        HalfBackup(mark()).remove { throw SecurityException("the folder can't be used") }
        assertTrue(mark().exists())
    }
}
