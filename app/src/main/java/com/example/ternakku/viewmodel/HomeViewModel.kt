package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.launch

sealed interface HomeUiState {
    object Loading : HomeUiState
    data class Success(val listHewan: List<Hewan>) : HomeUiState
    data class Error(val message: String) : HomeUiState
}

class HomeViewModel(private val repository: TernakRepository) : ViewModel() {

    var homeUiState: HomeUiState by mutableStateOf(HomeUiState.Loading)
        private set

    var searchQuery by mutableStateOf("")
        private set

    private var allHewanCache: List<Hewan> = emptyList()

    init {
        getAllHewan()
    }

    fun getAllHewan() {
        viewModelScope.launch {
            homeUiState = HomeUiState.Loading
            val result = repository.getAllHewan()
            result.fold(
                onSuccess = { list ->
                    allHewanCache = list
                    applySearchFilter(searchQuery)
                },
                onFailure = {
                    homeUiState = HomeUiState.Error(it.message ?: "Gagal mengambil data ternak")
                }
            )
        }
    }

    fun onSearchQueryChange(newQuery: String) {
        searchQuery = newQuery
        applySearchFilter(newQuery)
    }

    private fun applySearchFilter(query: String) {
        val filtered = if (query.isBlank()) {
            allHewanCache
        } else {
            allHewanCache.filter { hewan ->
                hewan.nama.contains(query, ignoreCase = true) ||
                        hewan.jenis.contains(query, ignoreCase = true) ||
                        hewan.status.contains(query, ignoreCase = true)
            }
        }
        homeUiState = HomeUiState.Success(filtered)
    }

    fun deleteHewan(id: Int, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteHewan(id)
            result.fold(
                onSuccess = { msg ->
                    onResult(msg)
                    getAllHewan()
                },
                onFailure = {
                    onResult(it.message ?: "Gagal menghapus data")
                }
            )
        }
    }
}