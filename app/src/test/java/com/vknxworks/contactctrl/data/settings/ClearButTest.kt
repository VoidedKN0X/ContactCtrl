package com.vknxworks.contactctrl.data.settings

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ClearButTest {
    private val dir: File = Files.createTempDirectory(File(System.getProperty("user.dir")!!, "build").toPath(), "clear").toFile()
    private val file = File(dir, "app.preferences_pb")
    private val merges = stringPreferencesKey("merges")
    private val hide = booleanPreferencesKey("hide")

    private fun start(block: suspend (SafePrefs) -> Unit) = runBlocking {
        val job = Job()
        try { block(SafePrefs(PreferenceDataStoreFactory.create(scope = CoroutineScope(Dispatchers.IO + job)) { file }, file) { it[hide] = true }) } finally { job.cancelAndJoin() }
    }

    @Test fun onlyWhatIsKeptStaysAndSetAsideFilesGo() {
        val aside = File(dir, "app.preferences_pb.unreadable-1").apply { writeText("x") }
        start { it.edit { p -> p[merges] = "MINE"; p[hide] = true } }
        start { it.clearBut(file, merges) }
        start { assertEquals("MINE", it.data.first()[merges]); assertNull(it.data.first()[hide]) }
        assertFalse(aside.exists())
        dir.deleteRecursively()
    }

    /** Nothing can be written: all of it is still there. Clearing first and writing back later would lose the merges here. */
    @Test fun aFullStorageChangesNothing() {
        start { it.edit { p -> p[merges] = "MINE"; p[hide] = true } }
        val before = file.readBytes().toList()
        assertTrue(dir.setWritable(false)); assertFalse("the folder can still be written to", runCatching { File(dir, "x").createNewFile() }.getOrDefault(false))
        try {
            start { s -> assertTrue(runCatching { s.clearBut(file, merges) }.exceptionOrNull() is IOException) }
            assertEquals(before, file.readBytes().toList())
        } finally { dir.setWritable(true); dir.deleteRecursively() }
    }

    @Test fun whatCantBeReadIsWiped() {
        file.writeBytes(ByteArray(20) { -1 })
        start { it.clearBut(file, merges) }
        start { assertNull(it.data.first()[merges]) }
        assertEquals(listOf(file.name), dir.list()!!.toList())
        dir.deleteRecursively()
    }
}
