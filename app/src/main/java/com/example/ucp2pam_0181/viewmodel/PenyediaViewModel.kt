package com.example.ucp2pam_0181.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam_0181.TernakApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            LoginViewModel(
                ternakRepository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            RegisterViewModel(
                ternakRepository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            HomeViewModel(
                sessionManager = aplikasiTernak().container.sessionManager
            )
        }
        initializer {
            KatalogViewModel(
                ternakRepository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            TambahHewanViewModel(
                ternakRepository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            DetailHewanViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                ternakRepository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            EditHewanViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                ternakRepository = aplikasiTernak().container.ternakRepository
            )
        }
    }
}

fun CreationExtras.aplikasiTernak(): TernakApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication)