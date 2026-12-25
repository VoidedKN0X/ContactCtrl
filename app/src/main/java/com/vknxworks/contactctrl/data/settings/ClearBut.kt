package com.vknxworks.contactctrl.data.settings

import androidx.datastore.preferences.core.Preferences
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Clears the settings in [file] but keeps [keep], in one step: at no moment are those not on the disk. Then deletes what
 * was set aside. Throws an IOException when something couldn't be done; the settings are as they were, or cleared but [keep].
 * When the settings can't be read, there is nothing to keep: [SafePrefs.wipe].
 */
suspend fun SafePrefs.clearBut(file: File, vararg keep: Preferences.Key<String>) {
    if (!tryAgain()) return wipe()
    edit { p ->
        val kept = keep.mapNotNull { k -> p[k]?.let { v -> Pair(k, v) } }
        p.clear()
        kept.forEach { (k, v) -> p[k] = v }
    }
    withContext(Dispatchers.IO) {
        file.parentFile?.listFiles { f -> f.name.startsWith(file.name + ".unreadable-") }.orEmpty().forEach { if (!it.delete()) throw IOException("can't delete ${it.name}") }
    }
}
