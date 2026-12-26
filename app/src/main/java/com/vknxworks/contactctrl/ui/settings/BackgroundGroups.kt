package com.vknxworks.contactctrl.ui.settings

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Cake
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Update
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.vknxworks.contactctrl.R
import com.vknxworks.contactctrl.background.BackupScheduler
import com.vknxworks.contactctrl.background.BirthdayReminders
import com.vknxworks.contactctrl.container
import com.vknxworks.contactctrl.data.settings.AppSettings
import com.vknxworks.contactctrl.data.settings.BackupEvery
import com.vknxworks.contactctrl.ui.common.hasPermission
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LockOpen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vknxworks.contactctrl.ui.components.ConfirmDialog
import com.vknxworks.contactctrl.ui.components.NewPasswordDialog
import com.vknxworks.contactctrl.ui.components.Group
import com.vknxworks.contactctrl.ui.components.GroupChoice
import com.vknxworks.contactctrl.ui.components.GroupRow
import com.vknxworks.contactctrl.ui.components.GroupSwitch
import com.vknxworks.contactctrl.ui.lock.AppLock
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.DateFormat
import java.util.Date

/** Birthday reminders: on/off and the hour. */
@Composable
fun BirthdayGroup(settings: AppSettings) {
    val context = LocalContext.current
    val c = context.container
    fun save(t: (AppSettings) -> AppSettings) {
        c.appScope.launch {
            c.settings.update(t)
            BirthdayReminders.schedule(context)
        }
    }
    val notifPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) save { it.copy(birthdayReminders = true) }
        else Toast.makeText(context, context.getString(R.string.birthday_no_permission), Toast.LENGTH_LONG).show()
    }
    Group(stringResource(R.string.group_birthdays), footer = stringResource(R.string.birthday_footer)) {
        GroupSwitch(stringResource(R.string.birthday_reminders), stringResource(R.string.birthday_reminders_sub), settings.birthdayReminders, Icons.Outlined.Cake) { on ->
            if (!on) save { it.copy(birthdayReminders = false) }
            else if (context.hasPermission(Manifest.permission.POST_NOTIFICATIONS)) save { it.copy(birthdayReminders = true) }
            else {
                AppLock.expectReturn()
                notifPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
        if (settings.birthdayReminders) {
            val hours = listOf(7, 8, 9, 10, 12, 18, 20)
            val fmt = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }
            GroupChoice(
                stringResource(R.string.birthday_time),
                (hours + settings.birthdayHour).distinct().sorted().map { h ->
                    h to fmt.format(Date(java.time.LocalDate.now().atTime(h, 0).atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()))
                },
                settings.birthdayHour,
                icon = Icons.Outlined.Schedule,
            ) { h -> save { it.copy(birthdayHour = h) } }
        }
    }
}

/** What to do about it: without access to the contacts another folder doesn't help. */
private fun lastFailed(context: Context): Int =
    if (context.hasPermission(android.Manifest.permission.READ_CONTACTS)) R.string.backup_last_failed else R.string.backup_last_no_access

/** The scheduled .vcf backup: folder, how often, how many to keep, back up now, last result. */
@Composable
fun BackupGroup(settings: AppSettings) {
    val context = LocalContext.current
    val c = context.container
    var running by remember { mutableStateOf(false) }
    val protected by c.backupPassword.isSet.collectAsStateWithLifecycle()
    val passwordUnreadable by c.backupPassword.unreadable.collectAsStateWithLifecycle()
    androidx.compose.runtime.LaunchedEffect(protected) {
        // Asked now, not only when a backup is due.
        if (protected) withContext(Dispatchers.IO) { (c.backupPassword.read() as? com.vknxworks.contactctrl.background.BackupPassword.State.Set)?.password?.fill('\u0000') }
    }
    // The password dialog: for a first set-up (then the folder is asked next), or from the Password row.
    var askPassword by remember { mutableStateOf<PasswordAsk?>(null) }
    var confirmPlain by remember { mutableStateOf<PasswordAsk?>(null) }
    fun save(t: (AppSettings) -> AppSettings) {
        c.appScope.launch {
            c.settings.update(t)
            BackupScheduler.schedule(context)
        }
    }
    val folderPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        val ok = runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }.isSuccess
        if (!ok) {
            Toast.makeText(context, context.getString(R.string.backup_folder_failed), Toast.LENGTH_LONG).show()
            return@rememberLauncherForActivityResult
        }
        c.appScope.launch {
            var old = ""
            if (c.settings.update { old = it.backupFolder; it.copy(backupFolder = uri.toString(), backupOn = true) }) {
                // Let go of the folder picked before, if it was another one.
                if (old.isNotEmpty() && old != uri.toString()) runCatching { context.contentResolver.releasePersistableUriPermission(Uri.parse(old), flags) }
                BackupScheduler.schedule(context)
            } else {
                withContext(Dispatchers.Main) { Toast.makeText(context, R.string.settings_unreadable_failed, Toast.LENGTH_LONG).show() }
            }
        }
    }
    fun pickFolder() {
        AppLock.expectReturn()
        runCatching { folderPicker.launch(null) }
    }
    val folderName = remember(settings.backupFolder) {
        settings.backupFolder.takeIf { it.isNotEmpty() }?.let { s ->
            runCatching { DocumentsContract.getTreeDocumentId(Uri.parse(s)).substringAfter(':').ifBlank { "/" } }.getOrNull()
        }
    }
    Group(stringResource(R.string.group_backup), footer = stringResource(R.string.backup_footer)) {
        GroupSwitch(stringResource(R.string.backup_scheduled), stringResource(R.string.backup_scheduled_sub), settings.backupOn, Icons.Outlined.Backup) { on ->
            when {
                // A first set-up: the password comes first (protected is the default), then the folder.
                on && settings.backupFolder.isEmpty() && !protected -> askPassword = PasswordAsk.SETUP
                on && settings.backupFolder.isEmpty() -> pickFolder()
                else -> save { it.copy(backupOn = on) }
            }
        }
        if (settings.backupOn) {
            GroupRow(
                stringResource(R.string.backup_password),
                stringResource(if (passwordUnreadable) R.string.backup_password_unreadable else if (protected) R.string.backup_password_on else R.string.backup_password_off),
                icon = if (protected) Icons.Outlined.Lock else Icons.Outlined.LockOpen,
                showChevron = true,
                onClick = { askPassword = PasswordAsk.CHANGE },
            )
            GroupRow(stringResource(R.string.backup_folder), folderName ?: stringResource(R.string.backup_folder_none), icon = Icons.Outlined.Folder, showChevron = true, onClick = ::pickFolder)
            GroupChoice(
                stringResource(R.string.backup_every),
                BackupEvery.entries.map { it to stringResource(it.label) },
                settings.backupEvery,
                icon = Icons.Outlined.Update,
            ) { e -> save { it.copy(backupEvery = e) } }
            GroupChoice(
                stringResource(R.string.backup_keep),
                listOf(1, 3, 5, 10, 20).map { it to context.resources.getQuantityString(R.plurals.backup_keep_n, it, it) },
                settings.backupKeep,
                icon = Icons.Outlined.Inventory2,
            ) { n -> save { it.copy(backupKeep = n) } }
            val last = when {
                running -> stringResource(R.string.backup_running)
                settings.lastBackupFailed -> stringResource(if (passwordUnreadable) R.string.backup_password_unreadable else lastFailed(context))
                settings.lastBackupAt > 0 -> stringResource(R.string.backup_last, DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(Date(settings.lastBackupAt)))
                else -> stringResource(R.string.backup_never)
            }
            GroupRow(
                stringResource(R.string.backup_now),
                last,
                icon = Icons.Outlined.History,
                onClick = if (running || settings.backupFolder.isEmpty()) null else ({
                    running = true
                    c.appScope.launch {
                        val ok = BackupScheduler.runOnce(context)
                        withContext(Dispatchers.Main) {
                            running = false
                            Toast.makeText(context, context.getString(if (ok) R.string.backup_done else lastFailed(context)), Toast.LENGTH_SHORT).show()
                        }
                    }
                }),
            )
        }
    }
    askPassword?.let { ask ->
        NewPasswordDialog(
            title = stringResource(R.string.backup_password_title),
            body = stringResource(if (ask == PasswordAsk.CHANGE && protected) R.string.backup_password_change_body else R.string.backup_password_body),
            confirm = stringResource(R.string.backup_password_save),
            onDismiss = { askPassword = null },
            plainLabel = stringResource(R.string.protect_plain),
            onPlain = { askPassword = null; confirmPlain = ask },
        ) { pw ->
            askPassword = null
            c.appScope.launch {
                val ok = withContext(Dispatchers.IO) { c.backupPassword.set(pw) }
                pw.fill('\u0000')
                withContext(Dispatchers.Main) {
                    if (!ok) Toast.makeText(context, context.getString(R.string.backup_password_failed), Toast.LENGTH_LONG).show()
                    else if (ask == PasswordAsk.SETUP) pickFolder()
                }
            }
        }
    }
    confirmPlain?.let { ask ->
        ConfirmDialog(
            title = stringResource(R.string.protect_plain_title),
            body = stringResource(R.string.backup_plain_body),
            confirm = stringResource(R.string.protect_plain),
            onDismiss = { confirmPlain = null },
        ) {
            confirmPlain = null
            c.appScope.launch {
                val gone = withContext(Dispatchers.IO) { c.backupPassword.clear() }
                withContext(Dispatchers.Main) {
                    if (!gone) android.widget.Toast.makeText(context, R.string.settings_unreadable_failed, android.widget.Toast.LENGTH_LONG).show()
                    else if (ask == PasswordAsk.SETUP) pickFolder()
                }
            }
        }
    }
}

/** Why the backup password is being asked. */
private enum class PasswordAsk { SETUP, CHANGE }
