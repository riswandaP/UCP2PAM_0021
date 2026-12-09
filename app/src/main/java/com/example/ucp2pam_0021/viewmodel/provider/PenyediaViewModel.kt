package com.example.ucp2pam_0021.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0021.TernakApp
import com.example.ucp2pam_0021.viewmodel.LoginViewModel
import com.example.ucp2pam_0021.viewmodel.SessionViewModel

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(ternakApp().container.ternakRepository) }
        initializer { LoginViewModel(ternakApp().container.ternakRepository) }
    }
}

fun CreationExtras.ternakApp(): TernakApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApp)