package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0181.modeldata.HewanRequest
import com.example.ucp2pam_0181.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class FormHewanUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSuccess: Boolean = false
)

fun isTanggalMelebihiHariIni(tanggalIso: String): Boolean {
    return try {
        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            isLenient = false
        }
        val tanggalInput = formatter.parse(tanggalIso) ?: return true
        val hariIniStr = formatter.format(Date())
        val hariIni = formatter.parse(hariIniStr) ?: return false
        tanggalInput.after(hariIni)
    } catch (_: Exception) {
        true
    }
}

class TambahHewanViewModel(
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val _statusUI = MutableStateFlow(FormHewanUiState())
    val statusUI: StateFlow<FormHewanUiState> = _statusUI.asStateFlow()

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

    fun simpanHewan() {
        val current = _statusUI.value
        val namaTrim = current.nama.trim()
        val jenisTrim = current.jenis.trim()
        val hargaInt = current.harga.trim().toIntOrNull()
        val tanggalTrim = current.tanggalLahir.trim()

        if (namaTrim.isBlank()) {
            _statusUI.update { it.copy(errorMessage = "Nama hewan wajib diisi") }
            return
        }
        if (!Regex("^[a-zA-Z\\s]+$").matches(namaTrim)) {
            _statusUI.update { it.copy(errorMessage = "Nama hewan hanya boleh berisi huruf dan spasi") }
            return
        }
        if (jenisTrim.isBlank()) {
            _statusUI.update { it.copy(errorMessage = "Silakan pilih jenis hewan terlebih dahulu") }
            return
        }
        if (hargaInt == null || hargaInt <= 0) {
            _statusUI.update { it.copy(errorMessage = "Harga harus berupa angka lebih dari 0") }
            return
        }
        if (tanggalTrim.isNotEmpty()) {
            if (!Regex("^\\d{4}-\\d{2}-\\d{2}$").matches(tanggalTrim)) {
                _statusUI.update { it.copy(errorMessage = "Format tanggal lahir harus YYYY-MM-DD") }
                return
            }
            if (isTanggalMelebihiHariIni(tanggalTrim)) {
                _statusUI.update { it.copy(errorMessage = "Tanggal lahir tidak boleh lebih dari hari ini") }
                return
            }
        }

        viewModelScope.launch {
            _statusUI.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val request = HewanRequest(
                    nama = namaTrim,
                    jenis = jenisTrim,
                    tanggalLahir = tanggalTrim.ifEmpty { null },
                    harga = hargaInt,
                    status = current.status
                )
                ternakRepository.createHewan(request)
                _statusUI.update { it.copy(isLoading = false, isSuccess = true) }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = e.message ?: "Gagal menyimpan data hewan"
                    )
                }
            }
        }
    }
}