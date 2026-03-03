package com.smartnotes.hub

import com.smartnotes.hub.domain.NoteContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class UserSession(
    val userId: String = "local-user",
    val isAuthenticated: Boolean = true,
    val mode: NoteContext = NoteContext.PROFESSIONAL
)

class SessionManager {
    private val _session = MutableStateFlow(UserSession())
    val session: StateFlow<UserSession> = _session.asStateFlow()

    fun signInWithGoogleStub(email: String) {
        _session.value = _session.value.copy(userId = email.ifBlank { "google-user" }, isAuthenticated = true)
    }

    fun signInWithOtpStub(phone: String, otp: String) {
        if (otp.length >= 4) {
            _session.value = _session.value.copy(userId = phone.ifBlank { "otp-user" }, isAuthenticated = true)
        }
    }

    fun signOut() {
        _session.value = UserSession()
    }

    fun toggleMode() {
        val next = if (_session.value.mode == NoteContext.PROFESSIONAL) NoteContext.PERSONAL else NoteContext.PROFESSIONAL
        _session.value = _session.value.copy(mode = next)
    }
}
