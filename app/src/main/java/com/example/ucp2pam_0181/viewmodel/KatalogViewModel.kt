package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0181.modeldata.Hewan
import com.example.ucp2pam_0181.repositori.TernakRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface KatalogStatus {
    data object Loading : KatalogStatus
    data class Success(val daftarHewan: List<Hewan>, val totalSemua: Int) : KatalogStatus
    data class Error(val pesan: String) : KatalogStatus
}

data class KatalogUiState(
    val status: KatalogStatus = KatalogStatus.Loading,
    val searchQuery: String = "",
    val filterStatus: String = "semua",
    val filterJenis: String = "Semua"
)

class KatalogViewModel(
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val _statusUI = MutableStateFlow(KatalogUiState())
    val statusUI: StateFlow<KatalogUiState> = _statusUI.asStateFlow()

    private var semuaDataHewan: List<Hewan> = emptyList()

    init {
        getDaftarHewan()
    }

    fun getDaftarHewan() {
        viewModelScope.launch {
            _statusUI.update { it.copy(status = KatalogStatus.Loading) }
            try {
                val data = ternakRepository.getAllHewan()
                semuaDataHewan = data
                terapkanFilter()
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(
                        status = KatalogStatus.Error(
                            e.message ?: "Gagal memuat katalog hewan"
                        )
                    )
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _statusUI.update { it.copy(searchQuery = query) }
        terapkanFilter()
    }

    fun onFilterStatusChange(statusBaru: String) {
        _statusUI.update { it.copy(filterStatus = statusBaru) }
        terapkanFilter()
    }

    fun onFilterJenisChange(jenisBaru: String) {
        _statusUI.update { it.copy(filterJenis = jenisBaru) }
        terapkanFilter()
    }

    fun resetFilter() {
        _statusUI.update {
            it.copy(
                searchQuery = "",
                filterStatus = "semua",
                filterJenis = "Semua"
            )
        }
        terapkanFilter()
    }

    private fun terapkanFilter() {
        val current = _statusUI.value
        val query = current.searchQuery.trim().lowercase()
        val filterStatus = current.filterStatus
        val filterJenis = current.filterJenis

        val hasilFilter = semuaDataHewan.filter { hewan ->
            val cocokQuery = query.isEmpty() ||
                    hewan.nama.lowercase().contains(query) ||
                    hewan.jenis.lowercase().contains(query)

            val cocokStatus = filterStatus == "semua" ||
                    hewan.status.equals(filterStatus, ignoreCase = true)

            val cocokJenis = filterJenis == "Semua" ||
                    hewan.jenis.equals(filterJenis, ignoreCase = true)

            cocokQuery && cocokStatus && cocokJenis
        }

        _statusUI.update {
            it.copy(
                status = KatalogStatus.Success(
                    daftarHewan = hasilFilter,
                    totalSemua = semuaDataHewan.size
                )
            )
        }
    }
}