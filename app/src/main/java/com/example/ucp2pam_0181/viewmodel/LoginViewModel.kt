package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0181.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isLoginSuccess: Boolean = false
)

class LoginViewModel(
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val _statusUI = MutableStateFlow(LoginUiState())
    val statusUI: StateFlow<LoginUiState> = _statusUI.asStateFlow()

    fun updateEmail(email: String) {
        _statusUI.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _statusUI.update { it.copy(password = password, errorMessage = null) }
    }

    fun login() {
        val current = _statusUI.value
        if (current.email.isBlank() || current.password.isBlank()) {
            _statusUI.update { it.copy(errorMessage = "Email dan password wajib diisi") }
            return
        }

        viewModelScope.launch {
            _statusUI.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                ternakRepository.login(current.email, current.password)
                _statusUI.update { it.copy(isLoading = false, isLoginSuccess = true) }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Login gagal"
                    )
                }
            }
        }
    }

    fun resetLoginState() {
        _statusUI.update { it.copy(isLoginSuccess = false) }
    }
}