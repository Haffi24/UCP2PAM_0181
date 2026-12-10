package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.ViewModel
import com.example.ucp2pam_0181.repositori.SessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class HomeUiState(
    val username: String = ""
)

class HomeViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _statusUI = MutableStateFlow(
        HomeUiState(username = sessionManager.getUsername())
    )
    val statusUI: StateFlow<HomeUiState> = _statusUI.asStateFlow()

    fun logout() {
        sessionManager.clearSession()
    }
}