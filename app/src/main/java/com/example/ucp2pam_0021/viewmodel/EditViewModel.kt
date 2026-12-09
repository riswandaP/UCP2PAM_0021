package com.example.ucp2pam_0021.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.ApiResult
import com.example.ucp2pam_0021.data.TernakRepository
import com.example.ucp2pam_0021.view.route.DestinasiEdit
import kotlinx.coroutines.launch

data class EditUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoadingData: Boolean = true,
    val loadFailed: Boolean = false,
    val isSaving: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiEdit.ID_ARG])

    var uiState by mutableStateOf(EditUiState())
        private set

    init {
        loadData()
    }

    /** Mengisi form dengan data hewan yang sedang diubah. */
    fun loadData() {
        uiState = uiState.copy(isLoadingData = true, loadFailed = false, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.getHewan(hewanId)) {
                is ApiResult.Success -> {
                    val h = result.data
                    uiState = uiState.copy(
                        nama = h.nama,
                        jenis = h.jenis,
                        tanggalLahir = h.tanggalLahir.orEmpty().take(10),
                        harga = h.harga.toString(),
                        status = h.status,
                        isLoadingData = false
                    )
                }
                is ApiResult.Error -> uiState = uiState.copy(
                    isLoadingData = false,
                    loadFailed = true,
                    errorMessage = result.message
                )
            }
        }
    }

    fun onNamaChange(value: String) {
        uiState = uiState.copy(nama = value, errorMessage = null)
    }

    fun onJenisChange(value: String) {
        uiState = uiState.copy(jenis = value, errorMessage = null)
    }

    fun onTanggalChange(value: String) {
        uiState = uiState.copy(tanggalLahir = value, errorMessage = null)
    }

    fun onHargaChange(value: String) {
        uiState = uiState.copy(harga = value.filter { it.isDigit() }, errorMessage = null)
    }

    fun onStatusChange(value: String) {
        uiState = uiState.copy(status = value, errorMessage = null)
    }

    fun save() {
        val state = uiState
        if (state.isSaving || state.isLoadingData) return

        val request = when (
            val v = validasiHewan(state.nama, state.jenis, state.tanggalLahir, state.harga, state.status)
        ) {
            is HasilValidasi.Invalid -> {
                uiState = state.copy(errorMessage = v.pesan)
                return
            }
            is HasilValidasi.Valid -> v.request
        }

        uiState = state.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.updateHewan(hewanId, request)) {
                is ApiResult.Success -> uiState = uiState.copy(isSaving = false, isSaved = true)
                is ApiResult.Error -> uiState =
                    uiState.copy(isSaving = false, errorMessage = result.message)
            }
        }
    }
}
