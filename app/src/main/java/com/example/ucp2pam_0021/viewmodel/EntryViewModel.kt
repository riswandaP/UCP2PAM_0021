package com.example.ucp2pam_0021.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.ApiResult
import com.example.ucp2pam_0021.data.TernakRepository
import kotlinx.coroutines.launch

data class EntryUiState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia",
    val isLoading: Boolean = false,
    val isSaved: Boolean = false,
    val errorMessage: String? = null
)

class EntryViewModel(private val repository: TernakRepository) : ViewModel() {

    var uiState by mutableStateOf(EntryUiState())
        private set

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
        if (state.isLoading) return

        val request = when (
            val v = validasiHewan(state.nama, state.jenis, state.tanggalLahir, state.harga, state.status)
        ) {
            is HasilValidasi.Invalid -> {
                uiState = state.copy(errorMessage = v.pesan)
                return
            }
            is HasilValidasi.Valid -> v.request
        }

        uiState = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.createHewan(request)) {
                is ApiResult.Success -> uiState = uiState.copy(isLoading = false, isSaved = true)
                is ApiResult.Error -> uiState =
                    uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }
}
