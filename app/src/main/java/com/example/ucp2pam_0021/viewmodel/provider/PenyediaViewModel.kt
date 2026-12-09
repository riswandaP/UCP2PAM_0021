package com.example.ucp2pam_0021.viewmodel.provider

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0021.TernakApp
import com.example.ucp2pam_0021.viewmodel.DetailViewModel
import com.example.ucp2pam_0021.viewmodel.EditViewModel
import com.example.ucp2pam_0021.viewmodel.EntryViewModel
import com.example.ucp2pam_0021.viewmodel.HomeViewModel
import com.example.ucp2pam_0021.viewmodel.LoginViewModel
import com.example.ucp2pam_0021.viewmodel.SessionViewModel

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer { SessionViewModel(ternakApp().container.ternakRepository) }
        initializer { LoginViewModel(ternakApp().container.ternakRepository) }
        initializer { HomeViewModel(ternakApp().container.ternakRepository) }
        initializer { EntryViewModel(ternakApp().container.ternakRepository) }
        initializer {
            DetailViewModel(this.createSavedStateHandle(), ternakApp().container.ternakRepository)
        }
        initializer {
            EditViewModel(this.createSavedStateHandle(), ternakApp().container.ternakRepository)
        }
    }
}

fun CreationExtras.ternakApp(): TernakApp =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApp)