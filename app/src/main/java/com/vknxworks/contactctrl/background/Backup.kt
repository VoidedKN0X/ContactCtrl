package com.vknxworks.contactctrl.background

import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.Mutex
import java.io.File
import android.Manifest
import android.app.job.JobInfo
import android.app.job.JobParameters
import android.app.job.JobScheduler
import android.app.job.JobService
import android.content.ComponentName
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import com.vknxworks.contactctrl.container
import com.vknxworks.contactctrl.data.crypto.ProtectedFile
import com.vknxworks.contactctrl.data.crypto.ProtectingOutputStream
import com.vknxworks.contactctrl.ui.common.hasPermission
import com.vknxworks.contactctrl.ui.contacts.allContactKeys
import com.vknxworks.contactctrl.ui.contacts.writeVCards
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * The scheduled .vcf backup: every contact in one file in the folder you picked, daily or weekly. Android's job
 * scheduler runs it when the battery isn't low (it may wait a while for that) and keeps it through restarts.
 * Only files this backup made itself (named `contactctrl-backup-….vcf` or `….vcf.enc`) are ever deleted, to keep
 * the number you chose; nothing else in the folder is touched.
 *
 * With a backup password ([BackupPassword]) the file is written password-protected ([ProtectedFile], `.vcf.enc`),
 * and Settings > Import opens it again with that password. Without one it is an ordinary .vcf, as before. A
 * password that is set but can't be read makes the backup fail: it never falls back to an unprotected file.
 */
object BackupScheduler {
    private const val JOB_ID = 4101

    suspend fun schedule(context: Context) {
        // Not known: a job that is there stays, and does nothing until the settings can be read.
        val s = context.container.settings.known() ?: return
        val js = context.getSystemService(JobScheduler::class.java) ?: return
        if (!s.backupOn || s.backupFolder.isEmpty()) {
            js.cancel(JOB_ID)
            return
        }
        val interval = s.backupEvery.days * 24 * 60 * 60_000L
        val existing = js.getPendingJob(JOB_ID)
        if (existing != null && existing.intervalMillis == interval) return
        val info = JobInfo.Builder(JOB_ID, ComponentName(context, BackupJob::class.java))
            .setPeriodic(interval)
            .setRequiresBatteryNotLow(true)
            .setPersisted(true)
            .build()
        runCatching { js.schedule(info) }
    }

    /**
     * Writes one backup now. True when the file was written. Records the result in the settings so the
     * Settings page can show it.
     */
    suspend fun runOnce(context: Context): Boolean {
        val c = context.container
        val s = c.settings.known() ?: return false
        val ok = s.backupFolder.isNotEmpty() && context.hasPermission(Manifest.permission.READ_CONTACTS) &&
            runCatching { write(context, Uri.parse(s.backupFolder), s.backupKeep) }.getOrDefault(false)
        c.settings.update { it.copy(lastBackupAt = if (ok) System.currentTimeMillis() else it.lastBackupAt, lastBackupFailed = !ok) }
        return ok
    }

    /** One at a time: a second one would take the first one's file for a half one. */
    private val one = Mutex()

    private suspend fun write(context: Context, tree: Uri, keep: Int): Boolean = one.withLock {
        val half = HalfBackup(File(context.noBackupFilesDir, "backup-being-written"))
        half.remove { left -> removeHalf(context, Uri.parse(left)) }
        writeNow(context, tree, keep, half)
    }

    /** Deletes what a backup left that Android stopped halfway. True when it's gone. */
    private fun removeHalf(context: Context, file: Uri): Boolean {
        val resolver = context.contentResolver
        // No answer isn't "not there any more": then it is tried again next time.
        val rows = resolver.query(file, arrayOf(DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null) ?: return false
        val name = rows.use { if (it.moveToFirst()) it.getString(0) ?: return false else null }
        // Not there any more, or renamed since: then it isn't this backup's any more.
        if (name == null || !NAME.matches(name)) return true
        return DocumentsContract.deleteDocument(resolver, file)
    }

    private suspend fun writeNow(context: Context, tree: Uri, keep: Int, half: HalfBackup): Boolean {
        val resolver = context.contentResolver
        // Contacts that can't be read now aren't "no contacts": the older backups may be the only copy.
        val keys = allContactKeys(resolver) ?: return false
        val dir = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val password = when (val p = context.container.backupPassword.read()) {
            BackupPassword.State.None -> null
            is BackupPassword.State.Set -> p.password
            BackupPassword.State.Unreadable -> return false
        }
        val stamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd-HHmm"))
        val name = PREFIX + stamp + ".vcf" + if (password != null) ProtectedFile.EXTENSION else ""
        val mime = if (password != null) "application/octet-stream" else "text/x-vcard"
        val file = DocumentsContract.createDocument(resolver, dir, mime, name) ?: return false
        // Without that note a half file could pass for a whole backup later, so then there is none this time.
        if (runCatching { half.begin(file.toString()) }.isFailure) {
            if (runCatching { DocumentsContract.deleteDocument(resolver, file) }.getOrDefault(false)) half.end()
            return false
        }
        val written = runCatching {
            resolver.openOutputStream(file, "wt")?.let { raw ->
                (if (password != null) ProtectingOutputStream(raw, password) else raw).use { writeVCards(context, keys, it) }
            } ?: -1
        }.getOrDefault(-1)
        password?.fill('\u0000')
        if (written < 0 || (written == 0 && keys.isNotEmpty())) {
            // A half-written file of our own from this very run: remove it so it isn't mistaken for a backup.
            if (runCatching { DocumentsContract.deleteDocument(resolver, file) }.getOrDefault(false)) half.end()
            return false
        }
        half.end()
        // An older backup only makes place for one with the contacts in it.
        if (mayPrune(written, keys.size)) prune(context, tree, keep)
        return true
    }

    /** Whether a backup with [written] of [all] contacts may take the place of an older one: not an empty one, and not when more than one in ten is missing. */
    internal fun mayPrune(written: Int, all: Int): Boolean = written > 0 && written.toLong() * 10 >= all.toLong() * 9

    /** Keeps the newest [keep] of ContactCtrl's own backup files in the folder. */
    private fun prune(context: Context, tree: Uri, keep: Int) {
        val resolver = context.contentResolver
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        val ours = ArrayList<Pair<String, String>>()
        resolver.query(children, arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME), null, null, null)?.use { cur ->
            while (cur.moveToNext()) {
                val id = cur.getString(0) ?: continue
                val n = cur.getString(1) ?: continue
                if (NAME.matches(n)) ours += id to n
            }
        }
        // The names sort by date and time; the newest come last.
        ours.sortBy { it.second }
        for ((id, _) in ours.dropLast(keep)) {
            runCatching { DocumentsContract.deleteDocument(resolver, DocumentsContract.buildDocumentUriUsingTree(tree, id)) }
        }
    }

    private const val PREFIX = "contactctrl-backup-"
    internal val NAME = Regex("^contactctrl-backup-\\d{4}-\\d{2}-\\d{2}-\\d{4}( \\(\\d+\\))?\\.vcf(( \\(\\d+\\))?\\.enc)?$")
}

/**
 * Remembers in [mark] which backup is being written. Android can end the app halfway, and such a file looks like a
 * whole backup: it would take the place of one when old ones are cleaned up.
 */
internal class HalfBackup(private val mark: File) {
    fun begin(file: String) = mark.writeText(file)

    /** The backup is whole, or gone. */
    fun end() {
        mark.delete()
    }

    /** Has [delete] remove what is left of an earlier one. It is tried again next time when that fails. */
    fun remove(delete: (String) -> Boolean) {
        if (!mark.isFile) return
        val left = runCatching { mark.readText() }.getOrNull() ?: return
        if (left.isBlank() || runCatching { delete(left) }.getOrDefault(false)) mark.delete()
    }
}

/** Runs the scheduled backup. */
class BackupJob : JobService() {
    private var job: Job? = null

    override fun onStartJob(params: JobParameters): Boolean {
        job = CoroutineScope(Dispatchers.IO).launch {
            val ok = runCatching { BackupScheduler.runOnce(applicationContext) }.getOrDefault(false)
            jobFinished(params, !ok)
        }
        return true
    }

    override fun onStopJob(params: JobParameters): Boolean {
        job?.cancel()
        return true
    }
}
