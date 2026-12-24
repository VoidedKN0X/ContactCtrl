package com.vknxworks.contactctrl.data

import com.vknxworks.contactctrl.data.contacts.PrivateContact
import com.vknxworks.contactctrl.data.contacts.PrivateContactsStore
import com.vknxworks.contactctrl.data.contacts.PrivateContactsStore.State
import com.vknxworks.contactctrl.data.crypto.DataKeyStore
import com.vknxworks.contactctrl.data.crypto.KeyWrapper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import java.nio.file.Files

class PrivateContactsStoreTest {
    private class Busy : Exception()

    /** Keys as the phone keeps them: each wrap has its own, which can go dead or not answer. */
    private class Phone : KeyWrapper {
        var made = 0
        val dead = HashSet<Int>()
        var busy = false
        override fun wrap(plain: ByteArray): ByteArray {
            if (busy) throw Busy()
            val n = made++
            return byteArrayOf(n.toByte()) + plain.map { (it.toInt() xor (n + 7)).toByte() }
        }
        override fun unwrap(wrapped: ByteArray): ByteArray {
            if (busy) throw Busy()
            val n = wrapped[0].toInt()
            if (n in dead) throw IllegalStateException("gone")
            return wrapped.drop(1).map { (it.toInt() xor (n + 7)).toByte() }.toByteArray()
        }
        override fun isBusy(error: Throwable) = error is Busy
    }

    private lateinit var dir: File
    private val phone = Phone()
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val file get() = File(dir, PrivateContactsStore.FILE)

    @Before fun setUp() { dir = Files.createTempDirectory("cc-private").toFile() }
    @After fun tearDown() { scope.cancel(); dir.deleteRecursively() }

    /** A new start of the app. */
    private fun store(retries: List<Long> = emptyList()) = PrivateContactsStore(dir, scope, DataKeyStore(dir, phone), retries)
    private fun PrivateContactsStore.read(): State = runBlocking { load(); withTimeout(5_000) { state.first { it !is State.Loading } } }
    private fun PrivateContactsStore.ids() = (read() as State.Ready).contacts.map { it.id }
    private fun alice(id: String) = PrivateContact(id, given = "Alice $id")

    @Test fun savedContactsAreThereAfterARestart() = runBlocking {
        assertEquals("1", store().save(alice("1")))
        assertFalse(file.readBytes().decodeToString().contains("Alice"))
        assertEquals(listOf("1"), store().ids())
    }

    @Test fun aLostKeyChangesNothingAndASaveSaysNo() = runBlocking {
        store().save(alice("1"))
        phone.dead += 0 until phone.made
        val before = file.readBytes()
        val s = store()
        assertEquals(State.Unreadable(mayStartEmpty = true), s.read())
        // "Make private" deletes the phone's own copy after a save: it may never look saved.
        assertNull(s.save(alice("2")))
        assertFalse(s.delete("1"))
        assertArrayEquals(before, file.readBytes())
    }

    @Test fun aBusyPhoneOffersStartEmptyOnlyAfterTryingAgain() = runBlocking {
        store().save(alice("1"))
        phone.busy = true
        val s = store()
        assertEquals(State.Unreadable(mayStartEmpty = false), s.read())
        assertNull(s.save(alice("2")))
        s.retry()
        assertEquals(State.Unreadable(mayStartEmpty = true), s.state.value)
        phone.busy = false
        s.retry()
        assertEquals(listOf("1"), s.ids())
    }

    @Test fun itComesBackByItself() = runBlocking {
        store().save(alice("1"))
        phone.busy = true
        val s = store(retries = listOf(100L, 100L, 100L, 100L, 100L, 100L))
        s.read()
        phone.busy = false
        withTimeout(5_000) { s.state.first { it is State.Ready } }
        assertEquals(listOf("1"), s.ids())
    }

    @Test fun startingEmptyKeepsTheOldOnesAndTheyJoinAgain() = runBlocking {
        store().save(alice("1"))
        phone.dead += 0 until phone.made
        val s = store()
        s.read()
        assertTrue(s.startEmpty())
        assertEquals("2", s.save(alice("2")))
        assertTrue(dir.list()!!.any { it.startsWith(PrivateContactsStore.FILE + ".unreadable-") })
        assertEquals(listOf("2"), store().ids())
        phone.dead.clear()
        assertEquals(setOf("1", "2"), store().ids().toSet())
        assertEquals(setOf("1", "2"), store().ids().toSet())
        assertFalse(dir.list()!!.any { it.startsWith(PrivateContactsStore.FILE + ".unreadable") })
    }
}
