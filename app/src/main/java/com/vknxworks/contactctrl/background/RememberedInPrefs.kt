package com.vknxworks.contactctrl.background

import android.content.Context

/** Remembers in a small settings file of its own that scheduled backups are protected with a password. */
class RememberedInPrefs(context: Context) : BackupPassword.Remembered {
    private val prefs = context.getSharedPreferences("backup_protection", Context.MODE_PRIVATE)

    override var on: Boolean
        get() = prefs.getBoolean("on", false)
        set(value) {
            prefs.edit().putBoolean("on", value).commit()
        }
}
