package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.launch

sealed interface DetailUiState {
    object Loading : DetailUiState
    data class Success(val hewan: Hewan) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle["hewanId"])

    var detailUiState: DetailUiState by mutableStateOf(DetailUiState.Loading)
        private set

    init {
        getSatuHewan()
    }

    fun getSatuHewan() {
        viewModelScope.launch {
            detailUiState = DetailUiState.Loading
            val result = repository.getHewanById(hewanId)
            result.fold(
                onSuccess = { hewan ->
                    detailUiState = DetailUiState.Success(hewan)
                },
                onFailure = {
                    detailUiState = DetailUiState.Error(it.message ?: "Data hewan tidak ditemukan")
                }
            )
        }
    }

    fun hapusSatuHewan(onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteHewan(hewanId)
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { onError(it.message ?: "Gagal menghapus hewan") }
            )
        }
    }
}