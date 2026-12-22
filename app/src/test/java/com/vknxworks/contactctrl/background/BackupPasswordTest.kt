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
        val p = BackupPassword(dir, DataKeyStore(dir, Working))
        assertFalse(p.isSet.value)
        assertTrue(p.read() is BackupPassword.State.None)
        assertTrue(p.set("pässwörd 12".toCharArray()))
        assertTrue(p.isSet.value)
        // Not readable on disk.
        assertFalse(File(dir, "backup.pw").readBytes().toString(Charsets.ISO_8859_1).contains("sswörd"))
        // A new process reads it back.
        val again = BackupPassword(dir, DataKeyStore(dir, Working))
        assertTrue(again.isSet.value)
        assertEquals("pässwörd 12", String((again.read() as BackupPassword.State.Set).password))
        again.clear()
        assertFalse(again.isSet.value)
        assertTrue(again.read() is BackupPassword.State.None)
    }

    @Test fun aPasswordThatCantBeReadIsNeverNoPassword() {
        assertTrue(BackupPassword(dir, DataKeyStore(dir, Working)).set("long enough".toCharArray()))
        // The same files, but the phone's key storage no longer gives the key.
        val p = BackupPassword(dir, DataKeyStore(dir, Broken))
        assertTrue(p.isSet.value)
        assertTrue(p.read() is BackupPassword.State.Unreadable)
    }

    @Test fun withoutAKeyNothingIsSaved() {
        val p = BackupPassword(dir, DataKeyStore(dir, Broken))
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
}
