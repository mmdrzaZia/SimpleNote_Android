package com.example.myapplication.ui.viewmodels

import androidx.lifecycle.ViewModel
import com.example.myapplication.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

data class BootstrapResult(val loggedIn: Boolean, val targetRoute: String)

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val auth: AuthRepository
) : ViewModel() {
    suspend fun bootstrap(): BootstrapResult {
        val ok = auth.ensureSession()
        val last = auth.getLastRoute() ?: "notes"
        return if (ok) BootstrapResult(true, last) else BootstrapResult(false, "login")
    }
}
