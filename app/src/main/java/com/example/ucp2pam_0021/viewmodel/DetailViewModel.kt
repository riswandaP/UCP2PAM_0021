package com.example.ucp2pam_0021.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.ApiResult
import com.example.ucp2pam_0021.data.TernakRepository
import com.example.ucp2pam_0021.data.model.Hewan
import com.example.ucp2pam_0021.view.route.DestinasiDetail
import kotlinx.coroutines.launch

data class DetailUiState(
    val hewan: Hewan? = null,
    val isLoading: Boolean = true,
    val isDeleting: Boolean = false,
    val isDeleted: Boolean = false,
    val errorMessage: String? = null
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle[DestinasiDetail.ID_ARG])

    var uiState by mutableStateOf(DetailUiState())
        private set

    /** Dipanggil setiap layar tampil (termasuk setelah kembali dari halaman Ubah). */
    fun load() {
        uiState = uiState.copy(isLoading = uiState.hewan == null, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.getHewan(hewanId)) {
                is ApiResult.Success -> uiState =
                    uiState.copy(hewan = result.data, isLoading = false)
                is ApiResult.Error -> uiState =
                    uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun delete() {
        if (uiState.isDeleting) return
        uiState = uiState.copy(isDeleting = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.deleteHewan(hewanId)) {
                is ApiResult.Success -> uiState =
                    uiState.copy(isDeleting = false, isDeleted = true)
                is ApiResult.Error -> uiState =
                    uiState.copy(isDeleting = false, errorMessage = result.message)
            }
        }
    }
}
