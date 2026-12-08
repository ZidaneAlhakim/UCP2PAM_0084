package com.example.ternakku.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.modeldata.HewanRequest
import com.example.ternakku.repository.TernakRepository
import kotlinx.coroutines.launch

data class HewanFormState(
    val nama: String = "",
    val jenis: String = "",
    val tanggalLahir: String = "",
    val harga: String = "",
    val status: String = "tersedia"
)

class EntryViewModel(private val repository: TernakRepository) : ViewModel() {

    var formState by mutableStateOf(HewanFormState())
        private set

    var isSubmitting by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun updateForm(newState: HewanFormState) {
        formState = newState
        errorMessage = null
    }

    private fun validate(): Boolean {
        if (formState.nama.isBlank() || formState.jenis.isBlank() ||
            formState.tanggalLahir.isBlank() || formState.harga.isBlank()
        ) {
            errorMessage = "Semua kolom wajib diisi"
            return false
        }
        val hargaInt = formState.harga.toIntOrNull()
        if (hargaInt == null || hargaInt <= 0) {
            errorMessage = "Harga harus berupa angka lebih dari 0"
            return false
        }
        val dateRegex = Regex("""^\d{4}-\d{2}-\d{2}$""")
        if (!dateRegex.matches(formState.tanggalLahir.trim())) {
            errorMessage = "Format tanggal lahir wajib YYYY-MM-DD (contoh: 2025-05-12)"
            return false
        }
        return true
    }

    fun saveHewan(onSuccess: () -> Unit) {
        if (!validate()) return

        viewModelScope.launch {
            isSubmitting = true
            errorMessage = null
            val request = HewanRequest(
                nama = formState.nama.trim(),
                jenis = formState.jenis.trim(),
                tanggalLahir = formState.tanggalLahir.trim(),
                harga = formState.harga.trim().toInt(),
                status = formState.status
            )
            val result = repository.createHewan(request)
            isSubmitting = false
            result.fold(
                onSuccess = {
                    formState = HewanFormState()
                    onSuccess()
                },
                onFailure = {
                    errorMessage = it.message ?: "Gagal menyimpan data hewan"
                }
            )
        }
    }
}