package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.launch

class EditViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: TernakRepository
) : ViewModel() {

    private val hewanId: Int = checkNotNull(savedStateHandle["hewanId"])

    var formState by mutableStateOf(HewanFormState())
        private set

    var isLoadingData by mutableStateOf(true)
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    init {
        loadHewanData()
    }

    private fun loadHewanData() {
        viewModelScope.launch {
            isLoadingData = true
            val result = repository.getHewanById(hewanId)
            isLoadingData = false
            result.fold(
                onSuccess = { hewan ->
                    formState = HewanFormState(
                        nama = hewan.nama,
                        jenis = hewan.jenis,
                        tanggalLahir = hewan.tanggalLahir ?: "",
                        harga = hewan.harga.toString(),
                        status = hewan.status
                    )
                },
                onFailure = {
                    errorMessage = it.message ?: "Gagal memuat data awal"
                }
            )
        }
    }

    fun updateForm(newState: HewanFormState) {
        formState = newState
        errorMessage = null
    }

    fun updateHewan(onSuccess: () -> Unit) {
        if (formState.nama.isBlank() || formState.jenis.isBlank() ||
            formState.tanggalLahir.isBlank() || formState.harga.isBlank()
        ) {
            errorMessage = "Semua kolom wajib diisi"
            return
        }
        val hargaInt = formState.harga.toIntOrNull()
        if (hargaInt == null || hargaInt <= 0) {
            errorMessage = "Harga harus berupa angka lebih dari 0"
            return
        }
        val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        if (!dateRegex.matches(formState.tanggalLahir.trim())) {
            errorMessage = "Format tanggal lahir wajib YYYY-MM-DD"
            return
        }

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            val request = HewanRequest(
                nama = formState.nama.trim(),
                jenis = formState.jenis.trim(),
                tanggalLahir = formState.tanggalLahir.trim(),
                harga = hargaInt,
                status = formState.status
            )
            val result = repository.updateHewan(hewanId, request)
            isSubmitting = false
            result.fold(
                onSuccess = { onSuccess() },
                onFailure = { errorMessage = it.message ?: "Gagal memperbarui data" }
            )
        }
    }
}