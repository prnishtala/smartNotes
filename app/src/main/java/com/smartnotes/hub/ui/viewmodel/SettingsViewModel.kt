package com.smartnotes.hub.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.smartnotes.hub.SessionManager
import com.smartnotes.hub.UserSession
import com.smartnotes.hub.data.repo.BackupRepository
import com.smartnotes.hub.data.repo.RecurrenceRepository
import com.smartnotes.hub.domain.NoteType
import com.smartnotes.hub.domain.RecurrenceUnit
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val sessionManager: SessionManager,
    private val backupRepository: BackupRepository,
    private val recurrenceRepository: RecurrenceRepository
) : ViewModel() {
    val session: StateFlow<UserSession> = sessionManager.session

    var lastBackupMessage by mutableStateOf("No backup action yet")
    var recurrenceTitle by mutableStateOf("")
    var recurrenceDescription by mutableStateOf("")

    fun toggleMode() = sessionManager.toggleMode()

    fun signOut() = sessionManager.signOut()

    fun createBackupStub() {
        viewModelScope.launch {
            val payload = "encrypted-backup-placeholder-for-user:${session.value.userId}"
            val file = backupRepository.createLocalEncryptedBackupStub(payload)
            lastBackupMessage = "Backup written: ${file.name}"
        }
    }

    fun checkBackup() {
        lastBackupMessage = if (backupRepository.hasBackupStub()) "Backup detected" else "No backup found"
    }

    fun addMonthlyRecurringTemplate() {
        if (recurrenceTitle.isBlank()) return
        viewModelScope.launch {
            recurrenceRepository.addTemplate(
                userId = session.value.userId,
                title = recurrenceTitle.trim(),
                description = recurrenceDescription.trim(),
                context = session.value.mode,
                noteType = NoteType.RECURRING,
                recurrenceUnit = RecurrenceUnit.MONTHLY,
                intervalValue = 1,
                firstDueAt = System.currentTimeMillis()
            )
            recurrenceTitle = ""
            recurrenceDescription = ""
        }
    }
}
