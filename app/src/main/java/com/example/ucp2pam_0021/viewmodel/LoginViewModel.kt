package com.example.ucp2pam_0021.viewmodel

import android.util.Patterns
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.ApiResult
import com.example.ucp2pam_0021.data.TernakRepository
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class LoginViewModel(private val repository: TernakRepository) : ViewModel() {

    var uiState by mutableStateOf(LoginUiState())
        private set

    fun onEmailChange(value: String) {
        uiState = uiState.copy(email = value, errorMessage = null)
    }

    fun onPasswordChange(value: String) {
        uiState = uiState.copy(password = value, errorMessage = null)
    }

    fun login() {
        val state = uiState
        if (state.isLoading) return

        val email = state.email.trim().lowercase()
        if (email.isBlank() || state.password.isBlank()) {
            uiState = state.copy(errorMessage = "Email dan password wajib diisi")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            uiState = state.copy(errorMessage = "Format email tidak valid")
            return
        }

        uiState = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            // Jika sukses, token tersimpan dan SessionViewModel otomatis memicu navigasi ke Home.
            when (val result = repository.login(email, state.password)) {
                is ApiResult.Success -> uiState = uiState.copy(isLoading = false)
                is ApiResult.Error -> uiState =
                    uiState.copy(isLoading = false, errorMessage = result.message)
            }
        }
    }
}