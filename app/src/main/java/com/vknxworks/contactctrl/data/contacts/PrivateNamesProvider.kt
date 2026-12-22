package com.vknxworks.contactctrl.data.contacts

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.database.Cursor
import android.net.Uri
import android.os.Binder
import android.os.Bundle
import android.os.Process
import com.vknxworks.contactctrl.BuildConfig
import com.vknxworks.contactctrl.ContactCtrlApp
import com.vknxworks.contactctrl.data.duplicates.PhoneNormalizer
import com.vknxworks.contactctrl.data.duplicates.phoneRegion
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Tells CallCtrl who a number belongs to when it is a private contact's. It answers one question ("whose number is
 * this?") with one name: there is no way to ask for a list, or for anything else about the contact. Only CallCtrl,
 * signed with the key its releases are signed with, gets an answer, and only while the setting is on (it is off at first).
 */
class PrivateNamesProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        if (method != METHOD || arg.isNullOrBlank() || arg.length > 40 || !fromCallCtrl()) return null
        val app = context?.applicationContext as? ContactCtrlApp ?: return null
        val id = Binder.clearCallingIdentity()
        try {
            val name = runBlocking {
                withTimeoutOrNull(3_000) {
                    val c = app.awaitContainer()
                    if (!c.settings.current().namesInCallCtrl) null else c.privateContacts.nameFor(arg, phoneRegion(app))
                }
            } ?: return null
            return Bundle().apply { putString(KEY_NAME, name) }
        } finally {
            Binder.restoreCallingIdentity(id)
        }
    }

    private fun fromCallCtrl(): Boolean {
        val asking = callingPackage ?: return false
        val pm = context?.packageManager ?: return false
        // Test builds of both apps share one key.
        if (BuildConfig.DEBUG && asking == "$CALLCTRL.debug") return pm.checkSignatures(Binder.getCallingUid(), Process.myUid()) == PackageManager.SIGNATURE_MATCH
        return asking == CALLCTRL && pm.hasSigningCertificate(asking, CALLCTRL_CERT, PackageManager.CERT_INPUT_SHA256)
    }

    override fun query(uri: Uri, projection: Array<out String>?, selection: String?, selectionArgs: Array<out String>?, sortOrder: String?): Cursor? = null
    override fun getType(uri: Uri): String? = null
    override fun insert(uri: Uri, values: ContentValues?): Uri? = null
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int = 0

    companion object {
        private const val CALLCTRL = "com.vknxworks.callctrl"

        /** SHA-256 of the certificate CallCtrl's releases are signed with (each Ctrl app has its own key). */
        private val CALLCTRL_CERT = "8098044555fd7f3811bb9de739acac33778d22b2dab3c35d9d5e8cb968c51c13".hexToByteArray()
        private const val METHOD = "name"
        private const val KEY_NAME = "name"

        /** Tells CallCtrl to ask again: a private contact or the setting changed. Says nothing about what changed. */
        fun changed(context: Context) {
            runCatching { context.contentResolver.notifyChange(Uri.parse("content://${context.packageName}.names"), null) }
        }

        /** The name of the contact in [contacts] with [number], however either is written. */
        fun match(contacts: List<PrivateContact>, number: String, region: String?): String? {
            val wanted = PhoneNormalizer.normalize(number, region) ?: return null
            return contacts.firstOrNull { c ->
                c.fields.any { it.kind == Kind.PHONE.name && PhoneNormalizer.normalize(it.value, region) == wanted }
            }?.displayName?.takeIf { it.isNotBlank() }
        }
    }
}
