package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0181.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val isRegisterSuccess: Boolean = false
)

class RegisterViewModel(
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val _statusUI = MutableStateFlow(RegisterUiState())
    val statusUI: StateFlow<RegisterUiState> = _statusUI.asStateFlow()

    fun updateUsername(username: String) {
        _statusUI.update { it.copy(username = username, errorMessage = null) }
    }

    fun updateEmail(email: String) {
        _statusUI.update { it.copy(email = email, errorMessage = null) }
    }

    fun updatePassword(password: String) {
        _statusUI.update { it.copy(password = password, errorMessage = null) }
    }

    fun register() {
        val current = _statusUI.value
        if (current.username.isBlank() || current.email.isBlank() || current.password.isBlank()) {
            _statusUI.update { it.copy(errorMessage = "Semua kolom wajib diisi") }
            return
        }
        if (current.username.contains(" ")) {
            _statusUI.update { it.copy(errorMessage = "Username tidak boleh mengandung spasi") }
            return
        }
        if (current.password.length < 8) {
            _statusUI.update { it.copy(errorMessage = "Password minimal 8 karakter") }
            return
        }

        viewModelScope.launch {
            _statusUI.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val response = ternakRepository.register(
                    username = current.username,
                    email = current.email,
                    password = current.password
                )
                _statusUI.update {
                    it.copy(
                        isLoading = false,
                        successMessage = response.message,
                        isRegisterSuccess = true
                    )
                }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Registrasi gagal"
                    )
                }
            }
        }
    }
}