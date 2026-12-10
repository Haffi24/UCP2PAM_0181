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
    data class Success(val daftarHewan: List<Hewan>) : KatalogStatus
    data class Error(val pesan: String) : KatalogStatus
}

data class KatalogUiState(
    val status: KatalogStatus = KatalogStatus.Loading,
    val semuaHewan: List<Hewan> = emptyList(),
    val searchQuery: String = "",
    val filterStatus: String = "semua"
)

class KatalogViewModel(
    private val ternakRepository: TernakRepository
) : ViewModel() {

    private val _statusUI = MutableStateFlow(KatalogUiState())
    val statusUI: StateFlow<KatalogUiState> = _statusUI.asStateFlow()

    init {
        getDaftarHewan()
    }

    fun getDaftarHewan() {
        viewModelScope.launch {
            _statusUI.update { it.copy(status = KatalogStatus.Loading) }
            try {
                val list = ternakRepository.getAllHewan()
                _statusUI.update { state ->
                    val filtered = filterList(list, state.searchQuery, state.filterStatus)
                    state.copy(
                        semuaHewan = list,
                        status = KatalogStatus.Success(filtered)
                    )
                }
            } catch (e: Exception) {
                _statusUI.update {
                    it.copy(status = KatalogStatus.Error(e.message ?: "Gagal memuat katalog"))
                }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _statusUI.update { state ->
            val filtered = filterList(state.semuaHewan, query, state.filterStatus)
            state.copy(
                searchQuery = query,
                status = if (state.status is KatalogStatus.Success) {
                    KatalogStatus.Success(filtered)
                } else {
                    state.status
                }
            )
        }
    }

    fun onFilterStatusChange(statusFilter: String) {
        _statusUI.update { state ->
            val filtered = filterList(state.semuaHewan, state.searchQuery, statusFilter)
            state.copy(
                filterStatus = statusFilter,
                status = if (state.status is KatalogStatus.Success) {
                    KatalogStatus.Success(filtered)
                } else {
                    state.status
                }
            )
        }
    }

    private fun filterList(
        source: List<Hewan>,
        query: String,
        statusFilter: String
    ): List<Hewan> {
        return source.filter { hewan ->
            val matchQuery = query.isBlank() ||
                    hewan.nama.contains(query, ignoreCase = true) ||
                    hewan.jenis.contains(query, ignoreCase = true)
            val matchStatus = statusFilter == "semua" ||
                    hewan.status.equals(statusFilter, ignoreCase = true)
            matchQuery && matchStatus
        }
    }
}