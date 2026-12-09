package com.example.ucp2pam_0021.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ucp2pam_0021.data.TernakRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SessionViewModel(private val repository: TernakRepository) : ViewModel() {

    /** null = masih memuat, true = sudah login, false = belum login */
    val isLoggedIn: StateFlow<Boolean?> = repository.token
        .map { !it.isNullOrBlank() }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}