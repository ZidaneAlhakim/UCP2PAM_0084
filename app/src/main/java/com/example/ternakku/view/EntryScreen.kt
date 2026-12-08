package com.example.ternakku.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.HewanFormState
import com.example.ternakku.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EntryScreen(
    navigateBack: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Tambah Data Ternak") },
                navigationIcon = {
                    IconButton(onClick = navigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { innerPadding ->
        HewanFormBody(
            formState = viewModel.formState,
            onValueChange = viewModel::updateForm,
            errorMessage = viewModel.errorMessage,
            isSubmitting = viewModel.isSubmitting,
            submitButtonLabel = "Simpan Data",
            onSubmit = { viewModel.saveHewan(onSuccess = navigateBack) },
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
        )
    }
}

@Composable
fun HewanFormBody(
    formState: HewanFormState,
    onValueChange: (HewanFormState) -> Unit,
    errorMessage: String?,
    isSubmitting: Boolean,
    submitButtonLabel: String,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = formState.nama,
            onValueChange = { onValueChange(formState.copy(nama = it)) },
            label = { Text("Nama Hewan (contoh: Sapi Limosin 01)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.jenis,
            onValueChange = { onValueChange(formState.copy(jenis = it)) },
            label = { Text("Jenis Hewan (contoh: Sapi, Kambing, Domba)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.tanggalLahir,
            onValueChange = { onValueChange(formState.copy(tanggalLahir = it)) },
            label = { Text("Tanggal Lahir (YYYY-MM-DD)") },
            placeholder = { Text("2025-05-12") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = formState.harga,
            onValueChange = { onValueChange(formState.copy(harga = it)) },
            label = { Text("Harga (Rp)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Status Ketersediaan:",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            listOf("tersedia", "terjual").forEach { opsi ->
                FilterChip(
                    selected = formState.status.equals(opsi, ignoreCase = true),
                    onClick = { onValueChange(formState.copy(status = opsi)) },
                    label = { Text(opsi.uppercase()) }
                )
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSubmit,
            enabled = !isSubmitting,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (isSubmitting) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(submitButtonLabel, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}