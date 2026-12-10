package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0181.modeldata.Hewan
import com.example.ucp2pam_0181.repositori.TernakRepository
import com.example.ucp2pam_0181.uicontroller.DestinasiDetailHewan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface DetailHewanStatus {
    data object Loading : DetailHewanStatus
    data class Success(val hewan: Hewan) : DetailHewanStatus
    data class Error(val pesan: String) : DetailHewanStatus
}

data class DetailHewanUiState(
    val status: DetailHewanStatus = DetailHewanStatus.Loading,
    val isDeleting: Boolean = false,
    val deleteError: String? = null,
    val isDeleted: Boolean = false
)

class DetailHewanViewModel(
    savedStateHandle: SavedStateHandle,
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetailHewan.ID_HEWAN_ARG])

    private val _statusUI = MutableStateFlow(DetailHewanUiState())
    val statusUI: StateFlow<DetailHewanUiState> = _statusUI.asStateFlow()

    init {
        getDetailHewan()
    }

    fun getDetailHewan() {
        viewModelScope.launch {
            _statusUI.update { it.copy(status = DetailHewanStatus.Loading, deleteError = null) }
            try {
                val hewan = ternakRepository.getHewanById(hewanId)
                _statusUI.update { it.copy(status = DetailHewanStatus.Success(hewan)) }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(status = DetailHewanStatus.Error(e.message ?: "Gagal memuat detail"))
                }
            }
        }
    }

    fun hapusHewan() {
        viewModelScope.launch {
            _statusUI.update { it.copy(isDeleting = true, deleteError = null) }
            try {
                ternakRepository.deleteHewan(hewanId)
                _statusUI.update { it.copy(isDeleting = false, isDeleted = true) }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        isDeleting = false,
                        deleteError = e.message ?: "Gagal menghapus data hewan"
                    )
                }
            }
        }
    }
}