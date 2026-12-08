package com.example.ternakku.viewmodel

import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ternakku.TernakApplication

object PenyediaViewModel {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(
                repository = aplikasiTernak().container.ternakRepository,
                tokenManager = aplikasiTernak().container.tokenManager
            )
        }
        initializer {
            HomeViewModel(
                repository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            EntryViewModel(
                repository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            DetailViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = aplikasiTernak().container.ternakRepository
            )
        }
        initializer {
            EditViewModel(
                savedStateHandle = this.createSavedStateHandle(),
                repository = aplikasiTernak().container.ternakRepository
            )
        }
    }
}

fun CreationExtras.aplikasiTernak(): TernakApplication =
    (this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as TernakApplication)