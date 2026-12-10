package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0181.modeldata.HewanRequest
import com.example.ucp2pam_0181.repositori.TernakRepository
import com.example.ucp2pam_0181.uicontroller.DestinasiEditHewan
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class EditHewanViewModel(
    savedStateHandle: SavedStateHandle,
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiEditHewan.ID_HEWAN_ARG])

    private val _statusUI = MutableStateFlow(FormHewanUiState(isLoading = true))
    val statusUI: StateFlow<FormHewanUiState> = _statusUI.asStateFlow()

    init {
        loadDataAwal()
    }

    fun loadDataAwal() {
        viewModelScope.launch {
            _statusUI.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val hewan = ternakRepository.getHewanById(hewanId)
                _statusUI.update {
                    it.copy(
                        nama = hewan.nama,
                        jenis = hewan.jenis,
                        tanggalLahir = hewan.tanggalLahir ?: "",
                        harga = hewan.harga.toString(),
                        status = hewan.status,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal memuat data hewan"
                    )
                }
            }
        }
    }

    fun updateForm(
        nama: String = _statusUI.value.nama,
        jenis: String = _statusUI.value.jenis,
        tanggalLahir: String = _statusUI.value.tanggalLahir,
        harga: String = _statusUI.value.harga,
        status: String = _statusUI.value.status
    ) {
        _statusUI.update {
            it.copy(
                nama = nama,
                jenis = jenis,
                tanggalLahir = tanggalLahir,
                harga = harga,
                status = status,
                errorMessage = null
            )
        }
    }

    fun updateHewan() {
        val current = _statusUI.value
        if (current.nama.isBlank() || current.jenis.isBlank() || current.harga.isBlank()) {
            _statusUI.update { it.copy(errorMessage = "Nama, jenis, dan harga hewan wajib diisi") }
            return
        }
        val hargaInt = current.harga.toIntOrNull()
        if (hargaInt == null || hargaInt <= 0) {
            _statusUI.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari 0") }
            return
        }
        val tglBersih = current.tanggalLahir.trim().ifBlank { null }
        if (tglBersih != null && !Regex("""^\d{4}-\d{2}-\d{2}$""").matches(tglBersih)) {
            _statusUI.update { it.copy(errorMessage = "Format tanggal lahir harus YYYY-MM-DD") }
            return
        }

        viewModelScope.launch {
            _statusUI.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                ternakRepository.updateHewan(
                    id = hewanId,
                    request = HewanRequest(
                        nama = current.nama.trim(),
                        jenis = current.jenis.trim(),
                        tanggalLahir = tglBersih,
                        harga = hargaInt,
                        status = current.status
                    )
                )
                _statusUI.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal memperbarui data hewan"
                    )
                }
            }
        }
    }
}