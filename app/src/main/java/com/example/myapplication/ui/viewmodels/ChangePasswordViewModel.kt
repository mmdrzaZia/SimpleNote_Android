package com.example.myapplication.ui.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChangePasswordViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _success = MutableStateFlow(false)
    val success: StateFlow<Boolean> = _success

    fun submit(current: String, newPass: String, confirm: String) {
        if (newPass.isBlank() || confirm.isBlank() || current.isBlank()) {
            _error.value = "Please fill all fields"
            return
        }
        if (newPass != confirm) {
            _error.value = "New passwords do not match"
            return
        }
        _error.value = null
        _loading.value = true
        viewModelScope.launch {
            val result = authRepository.changePassword(current, newPass)
            _loading.value = false
            result.onSuccess {
                _success.value = true
            }.onFailure { ex ->
                _error.value = ex.message ?: "Password change failed"
            }
        }
    }

    fun clearTransient() {
        _error.value = null
        _success.value = false
    }
}
