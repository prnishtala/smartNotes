package com.smartnotes.hub.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.smartnotes.hub.SessionManager
import com.smartnotes.hub.UserSession
import kotlinx.coroutines.flow.StateFlow

class AuthViewModel(private val sessionManager: SessionManager) : ViewModel() {
    val session: StateFlow<UserSession> = sessionManager.session

    fun signInGoogle(email: String) = sessionManager.signInWithGoogleStub(email)

    fun signInOtp(phone: String, otp: String) = sessionManager.signInWithOtpStub(phone, otp)
}
