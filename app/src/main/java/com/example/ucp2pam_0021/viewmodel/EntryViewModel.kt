package com.example.ucp2pam_0021.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.ApiResult
import com.example.ucp2pam_0021.data.TernakRepository
import com.example.ucp2pam_0021.data.model.HewanRequest
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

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

/** Mengembalikan Date jika teks berformat YYYY-MM-DD dan tanggalnya benar-benar ada. */
fun parseTanggal(text: String): Date? {
    if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(text)) return null
    return try {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { isLenient = false }.parse(text)
    } catch (e: Exception) {
        null
    }
}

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

        val nama = state.nama.trim()
        val jenis = state.jenis.trim()
        val tanggal = state.tanggalLahir.trim()
        val harga = state.harga.toIntOrNull()

        val error = when {
            nama.isBlank() -> "Nama hewan wajib diisi"
            jenis.isBlank() -> "Jenis hewan wajib diisi"
            state.harga.isBlank() -> "Harga wajib diisi"
            harga == null -> "Harga terlalu besar"
            harga <= 0 -> "Harga harus lebih dari 0"
            tanggal.isNotEmpty() && parseTanggal(tanggal) == null ->
                "Format tanggal harus YYYY-MM-DD, contoh: 2025-03-21"
            tanggal.isNotEmpty() && parseTanggal(tanggal)!!.after(Date()) ->
                "Tanggal lahir tidak boleh di masa depan"
            else -> null
        }
        if (error != null || harga == null) {
            uiState = state.copy(errorMessage = error)
            return
        }

        uiState = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val request = HewanRequest(
                nama = nama,
                jenis = jenis,
                tanggalLahir = tanggal.ifEmpty { null },
                harga = harga,
                status = state.status
            )
            when (val result = repository.createHewan(request)) {
                is ApiResult.Success -> uiState = uiState.copy(isLoading = false, isSaved = true)
                is ApiResult.Error -> uiState =
                    uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }
}