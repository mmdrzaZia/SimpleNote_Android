package com.example.myapplication.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    sealed class Event {
        object LoggedIn : Event()
        object Registered : Event()
        data class Error(val message: String) : Event()
    }

    private val _events = Channel<Event>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun login(username: String, password: String) = viewModelScope.launch {
        try {
            repo.login(username, password)
            _events.send(Event.LoggedIn)
        } catch (e: Exception) {
            _events.send(Event.Error(e.message ?: "Login failed"))
        }
    }

    fun register(username: String, email: String, password: String, first: String?, last: String?) =
        viewModelScope.launch {
            try {
                repo.register(username, email, password, first, last)
                _events.send(Event.Registered)
            } catch (e: Exception) {
                _events.send(Event.Error(e.message ?: "Registration failed"))
            }
        }

    fun logout(onDone: () -> Unit) = viewModelScope.launch {
        repo.logout()
        onDone()
    }
}
