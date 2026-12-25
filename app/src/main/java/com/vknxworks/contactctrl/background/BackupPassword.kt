package com.vknxworks.contactctrl.background

import com.vknxworks.contactctrl.data.crypto.DataKeyStore
import com.vknxworks.contactctrl.data.crypto.SealedFile
import com.vknxworks.contactctrl.data.crypto.openSealed
import com.vknxworks.contactctrl.data.crypto.sealNew
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/**
 * The password the scheduled backup protects its files with. The backup runs in the background, without you,
 * so the password has to be kept on the phone: in `backup.pw` in the app's private files, encrypted with the
 * app's data key (which the Android Keystore guards), never in the settings and never in a settings export.
 *
 * A password file that can't be opened, or is gone while protection was switched on ([remembered], kept apart from the
 * file), is never treated as "no password": the backup then fails and says so, instead of quietly writing an
 * unprotected file.
 */
class BackupPassword(dir: File, private val keys: DataKeyStore, private val remembered: Remembered) {
    /** Remembers that protection is on, somewhere else than in the password's file. */
    interface Remembered {
        var on: Boolean
    }

    private val file = File(dir, FILE)
    private val tmp = File(dir, "$FILE.tmp")

    sealed interface State {
        /** No password was set: backups are ordinary .vcf files. */
        data object None : State
        class Set(val password: CharArray) : State
        /** A password was set, but it can't be read right now (the phone's key storage gives no key). */
        data object Unreadable : State
    }

    private val _isSet = MutableStateFlow(isOn())
    /** Whether backups are protected with a password. */
    val isSet: StateFlow<Boolean> = _isSet

    private val _unreadable = MutableStateFlow(false)
    /** The last [read] found a password that can't be opened: backups wait for it, or for a new password. */
    val unreadable: StateFlow<Boolean> = _unreadable

    private fun isOn(): Boolean {
        if (remembered.on) return true
        // From before it was remembered.
        return (file.exists() || tmp.exists()).also { if (it) remembered.on = true }
    }

    /** Puts a password that was written out and never took its place there: it is the only copy. False: that didn't work. */
    private fun finish(): Boolean =
        file.exists() || !tmp.exists() || runCatching { keys.openSealed(tmp.readBytes()) }.getOrNull() == null || tmp.renameTo(file)

    /** Slow the first time (it may ask the phone's secure hardware): call it off the main thread. */
    @Synchronized
    fun read(): State {
        finish()
        if (!file.exists()) return if (isOn()) unreadable() else State.None
        return try {
            val plain = keys.openSealed(file.readBytes()) ?: return unreadable()
            val chars = String(plain, Charsets.UTF_8).toCharArray()
            plain.fill(0)
            if (chars.isEmpty()) return unreadable()
            _unreadable.value = false
            State.Set(chars)
        } catch (e: Throwable) {
            unreadable()
        }
    }

    private fun unreadable(): State {
        _unreadable.value = true
        return State.Unreadable
    }

    /** Saves [password] (sealed, written in one step, read back and compared). False when it wasn't saved. */
    @Synchronized
    fun set(password: CharArray): Boolean {
        val before = isOn()
        if (!finish()) return false
        return try {
            val plain = String(password).toByteArray(Charsets.UTF_8)
            val sealed = keys.sealNew(plain) ?: return false
            SealedFile.writeAtomic(file, tmp, sealed)
            val ok = keys.openSealed(file.readBytes()).contentEquals(plain)
            plain.fill(0)
            // One that doesn't open stays when protection was on already: the backup then says so.
            if (ok) _unreadable.value = false else if (!before) file.delete()
            _isSet.value = isOn()
            ok
        } catch (e: Throwable) {
            runCatching { tmp.delete() }
            _isSet.value = isOn()
            false
        }
    }

    /** Forgets the password: backups made from now on are ordinary .vcf files. False when it is still on the phone, and still counts. */
    @Synchronized
    fun clear(): Boolean {
        runCatching { file.delete() }
        runCatching { tmp.delete() }
        remembered.on = false
        _isSet.value = isOn()
        if (!_isSet.value) _unreadable.value = false
        return !_isSet.value
    }

    private companion object {
        const val FILE = "backup.pw"
    }
}
