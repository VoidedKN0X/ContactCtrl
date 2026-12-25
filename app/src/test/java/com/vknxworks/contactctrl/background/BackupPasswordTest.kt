package com.vknxworks.contactctrl.background

import com.vknxworks.contactctrl.data.crypto.DataKeyStore
import com.vknxworks.contactctrl.data.crypto.KeyWrapper
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class BackupPasswordTest {
    private lateinit var dir: File

    private object Working : KeyWrapper {
        override fun wrap(plain: ByteArray): ByteArray = plain.map { (it.toInt() xor 0x5A).toByte() }.toByteArray()
        override fun unwrap(wrapped: ByteArray): ByteArray = wrap(wrapped)
    }

    private object Broken : KeyWrapper {
        override fun wrap(plain: ByteArray): ByteArray = throw IllegalStateException("no keystore")
        override fun unwrap(wrapped: ByteArray): ByteArray = throw IllegalStateException("no keystore")
    }

    @Before fun setUp() { dir = Files.createTempDirectory("cc-bpw").toFile() }
    @After fun tearDown() { dir.deleteRecursively() }

    @Test fun setReadClear() {
        val p = BackupPassword(dir, DataKeyStore(dir, Working), remembered)
        assertFalse(p.isSet.value)
        assertTrue(p.read() is BackupPassword.State.None)
        assertTrue(p.set("pässwörd 12".toCharArray()))
        assertTrue(p.isSet.value)
        // Not readable on disk.
        assertFalse(File(dir, "backup.pw").readBytes().toString(Charsets.ISO_8859_1).contains("sswörd"))
        // A new process reads it back.
        val again = BackupPassword(dir, DataKeyStore(dir, Working), remembered)
        assertTrue(again.isSet.value)
        assertEquals("pässwörd 12", String((again.read() as BackupPassword.State.Set).password))
        again.clear()
        assertFalse(again.isSet.value)
        assertTrue(again.read() is BackupPassword.State.None)
    }

    @Test fun aPasswordThatCantBeReadIsNeverNoPassword() {
        assertTrue(BackupPassword(dir, DataKeyStore(dir, Working), remembered).set("long enough".toCharArray()))
        // The same files, but the phone's key storage no longer gives the key.
        val p = BackupPassword(dir, DataKeyStore(dir, Broken), remembered)
        assertTrue(p.isSet.value)
        assertTrue(p.read() is BackupPassword.State.Unreadable)
    }

    @Test fun aNewPasswordCanBeSetAfterTheKeyIsLost() {
        assertTrue(BackupPassword(dir, DataKeyStore(dir, Working), remembered).set("long enough".toCharArray()))
        val lost = object : KeyWrapper {
            var dead = File(dir, "data.key").readBytes().toList()
            override fun wrap(plain: ByteArray) = plain.map { (it.toInt() xor 0x33).toByte() }.toByteArray()
            override fun unwrap(wrapped: ByteArray): ByteArray = if (wrapped.toList() == dead) throw IllegalStateException("gone") else wrap(wrapped)
        }
        val p = BackupPassword(dir, DataKeyStore(dir, lost), remembered)
        assertTrue(p.read() is BackupPassword.State.Unreadable)
        assertTrue(p.unreadable.value)
        assertTrue(p.set("another one".toCharArray()))
        assertFalse(p.unreadable.value)
        assertEquals("another one", String((BackupPassword(dir, DataKeyStore(dir, lost), remembered).read() as BackupPassword.State.Set).password))
        // The lost key is kept: other files may still need it.
        assertTrue(dir.list()!!.any { it.startsWith("data.key.unreadable") })
    }

    @Test fun withoutAKeyNothingIsSaved() {
        val p = BackupPassword(dir, DataKeyStore(dir, Broken), remembered)
        assertFalse(p.set("long enough".toCharArray()))
        assertFalse(p.isSet.value)
        assertFalse(File(dir, "backup.pw").exists())
    }

    @Test fun pruningKnowsBothKindsOfBackupFile() {
        val ours = listOf(
            "contactctrl-backup-2026-12-16-0930.vcf",
            "contactctrl-backup-2026-12-16-0930 (1).vcf",
            "contactctrl-backup-2026-12-16-0930.vcf.enc",
            "contactctrl-backup-2026-12-16-0930.vcf (1).enc",
        )
        for (n in ours) assertTrue(n, BackupScheduler.NAME.matches(n))
        for (n in listOf("contacts.vcf", "contactctrl-backup-2026-12-16-0930.vcf.bak", "my contactctrl-backup-2026-12-16-0930.vcf.enc", "contactctrl-backup-.vcf.enc"))
            assertFalse(n, BackupScheduler.NAME.matches(n))
    }

    private val remembered = object : BackupPassword.Remembered { override var on = false }

    @Test fun aLostPasswordFileNeverMeansUnprotected() {
        val none = BackupPassword(dir, DataKeyStore(dir, Working), remembered)
        assertTrue(none.read() is BackupPassword.State.None && !none.isSet.value && !remembered.on)
        // An update with protection on: only the file says so.
        assertTrue(none.set("long enough".toCharArray()))
        remembered.on = false
        assertTrue(BackupPassword(dir, DataKeyStore(dir, Working), remembered).isSet.value && remembered.on)
        // The file is lost.
        val file = File(dir, "backup.pw")
        val bytes = file.readBytes()
        assertTrue(file.delete())
        val p = BackupPassword(dir, DataKeyStore(dir, Working), remembered)
        assertTrue(p.isSet.value)
        assertTrue(p.read() is BackupPassword.State.Unreadable && p.unreadable.value)
        // Only the copy that was being written is there: it takes its place.
        File(dir, "backup.pw.tmp").writeBytes(bytes)
        assertEquals("long enough", String((p.read() as BackupPassword.State.Set).password))
        assertTrue(file.exists() && !p.unreadable.value)
        // Your own choice to switch it off.
        p.clear()
        assertTrue(p.read() is BackupPassword.State.None && !p.isSet.value && !remembered.on)
    }

    @Test fun aNewPasswordThatCantBeSavedLeavesTheOneFromBefore() {
        val p = BackupPassword(dir, DataKeyStore(dir, Working), remembered)
        assertTrue(p.set("long enough".toCharArray()))
        assertTrue(dir.setWritable(false))
        try { assertTrue(!p.set("another one".toCharArray())) } finally { dir.setWritable(true) }
        assertEquals("long enough", String((p.read() as BackupPassword.State.Set).password))
    }

    @Test fun aPasswordThatCantBeDeletedStillCounts() {
        val p = BackupPassword(dir, DataKeyStore(dir, Working), remembered)
        assertTrue(p.set("long enough".toCharArray()))
        dir.setWritable(false)
        try {
            assertTrue("this folder can still be written to", runCatching { File(dir, "try").writeText("x") }.isFailure)
            assertFalse(p.clear())
            assertTrue(p.isSet.value)
        } finally {
            dir.setWritable(true)
        }
        assertEquals("long enough", String((p.read() as BackupPassword.State.Set).password))
        assertTrue(p.clear())
        assertFalse(p.isSet.value)
    }
}
