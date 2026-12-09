package com.example.ucp2pam_0021.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.ApiResult
import com.example.ucp2pam_0021.data.TernakRepository
import com.example.ucp2pam_0021.data.model.Hewan
import kotlinx.coroutines.launch

data class HomeUiState(
    val listHewan: List<Hewan> = emptyList(),
    val query: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    /** Search dilakukan di sisi aplikasi (backend tidak punya endpoint search). */
    val filtered: List<Hewan>
        get() {
            val q = query.trim()
            if (q.isEmpty()) return listHewan
            return listHewan.filter {
                it.nama.contains(q, ignoreCase = true) ||
                        it.jenis.contains(q, ignoreCase = true)
            }
        }
}

class HomeViewModel(private val repository: TernakRepository) : ViewModel() {

    var uiState by mutableStateOf(HomeUiState())
        private set

    fun loadHewan() {
        if (uiState.isLoading) return
        uiState = uiState.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            when (val result = repository.getHewanList()) {
                is ApiResult.Success -> uiState =
                    uiState.copy(listHewan = result.data, isLoading = false)
                is ApiResult.Error -> uiState =
                    uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }

    fun onQueryChange(value: String) {
        uiState = uiState.copy(query = value)
    }
}