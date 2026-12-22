package com.vknxworks.contactctrl

import android.app.Activity
import android.content.ClipData
import android.content.Intent
import android.net.Uri
import android.os.Bundle

/**
 * Opens the .vcf file (or files) another app shares or opens with ContactCtrl. Its only job is to let Android check the link:
 * on Android 15+ the system refuses to start it when the app that sent the link can't read that file itself
 * (`requireContentUriPermissionFromCaller` in the manifest), so no app can make ContactCtrl read a file the app
 * couldn't read on its own. Then it hands the same link to [MainActivity] (as clip data, remembered in
 * [AppContainer.pendingImport]), which shows the import as before.
 */
class ImportActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val links = linksOf(intent)
        if (links.isNotEmpty()) {
            // MainActivity only imports the links it was told about here, never one another app sends it directly.
            container.pendingImport = links
            val open = Intent(Intent.ACTION_MAIN)
                .addCategory(Intent.CATEGORY_LAUNCHER)
                .setClass(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            open.clipData = ClipData.newRawUri("", links.first()).apply { links.drop(1).forEach { addItem(ClipData.Item(it)) } }
            // If the read permission can't be passed on (the sender gave none to pass), open it all the same:
            // MainActivity can read whatever ContactCtrl itself may read, and shows an error for the rest.
            runCatching { startActivity(open) }.onFailure {
                runCatching { startActivity(open.setFlags(0)) }
            }
        }
        finish()
    }

    companion object {
        /** More files than this in one share are not taken: the rest is left out. */
        const val MAX_FILES = 20

        /** The content:// links of an "open with" (one file) or a share (one or several files). */
        fun linksOf(intent: Intent?): List<Uri> {
            intent ?: return emptyList()
            val found: List<Uri?> = when (intent.action) {
                Intent.ACTION_VIEW -> listOf(intent.data)
                Intent.ACTION_SEND -> listOf(runCatching { intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java) }.getOrNull())
                Intent.ACTION_SEND_MULTIPLE -> runCatching { intent.getParcelableArrayListExtra(Intent.EXTRA_STREAM, Uri::class.java) }.getOrNull().orEmpty()
                else -> emptyList()
            }
            return found.filterNotNull().filter { it.scheme.equals("content", ignoreCase = true) }.distinct().take(MAX_FILES)
        }
    }
}
