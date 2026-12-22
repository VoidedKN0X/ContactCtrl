package com.vknxworks.contactctrl.background

import com.vknxworks.contactctrl.data.crypto.DataKeyStore
import com.vknxworks.contactctrl.data.crypto.SealedFile
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.io.File

/**
 * The password the scheduled backup protects its files with. The backup runs in the background, without you,
 * so the password has to be kept on the phone: in `backup.pw` in the app's private files, encrypted with the
 * app's data key (which the Android Keystore guards), never in the settings and never in a settings export.
 *
 * A password file that exists but can't be opened is never treated as "no password": the backup then fails
 * and says so, instead of quietly writing an unprotected file.
 */
class BackupPassword(dir: File, private val keys: DataKeyStore) {
    private val file = File(dir, FILE)
    private val tmp = File(dir, "$FILE.tmp")

    sealed interface State {
        /** No password was set: backups are ordinary .vcf files. */
        data object None : State
        class Set(val password: CharArray) : State
        /** A password was set, but it can't be read right now (the phone's key storage gives no key). */
        data object Unreadable : State
    }

    private val _isSet = MutableStateFlow(file.exists())
    /** Whether backups are protected with a password. */
    val isSet: StateFlow<Boolean> = _isSet

    /** Slow the first time (it may ask the phone's secure hardware): call it off the main thread. */
    @Synchronized
    fun read(): State {
        if (!file.exists()) return State.None
        return try {
            val key = keys.get(create = false) ?: return State.Unreadable
            val plain = SealedFile.open(key, file.readBytes())
            val chars = String(plain, Charsets.UTF_8).toCharArray()
            plain.fill(0)
            if (chars.isEmpty()) State.Unreadable else State.Set(chars)
        } catch (e: Throwable) {
            State.Unreadable
        }
    }

    /** Saves [password] (sealed, written in one step, read back and compared). False when it wasn't saved. */
    @Synchronized
    fun set(password: CharArray): Boolean {
        return try {
            val key = keys.get(create = true) ?: return false
            val plain = String(password).toByteArray(Charsets.UTF_8)
            val sealed = SealedFile.sealChecked(key, plain) ?: return false
            SealedFile.writeAtomic(file, tmp, sealed)
            val ok = SealedFile.open(key, file.readBytes()).contentEquals(plain)
            plain.fill(0)
            if (!ok) file.delete()
            _isSet.value = file.exists()
            ok
        } catch (e: Throwable) {
            runCatching { tmp.delete() }
            _isSet.value = file.exists()
            false
        }
    }

    /** Forgets the password: backups made from now on are ordinary .vcf files. */
    @Synchronized
    fun clear() {
        runCatching { file.delete() }
        runCatching { tmp.delete() }
        _isSet.value = file.exists()
    }

    private companion object {
        const val FILE = "backup.pw"
    }
}
