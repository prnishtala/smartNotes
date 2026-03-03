package com.smartnotes.hub.data.repo

import android.content.Context
import java.io.File

class BackupRepository(private val context: Context) {

    fun createLocalEncryptedBackupStub(payload: String): File {
        val backupFile = File(context.filesDir, "smart-notes-backup.enc")
        backupFile.writeText(payload)
        return backupFile
    }

    fun hasBackupStub(): Boolean {
        return File(context.filesDir, "smart-notes-backup.enc").exists()
    }
}
