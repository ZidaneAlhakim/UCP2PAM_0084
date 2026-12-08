package com.example.ternakku.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HomeUiState
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaViewModel
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    authViewModel: AuthViewModel,
    navigateToItemEntry: () -> Unit,
    navigateToItemDetail: (Int) -> Unit,
    onLogoutSuccess: () -> Unit,
    homeViewModel: HomeViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val username by authViewModel.savedUsername.collectAsState()
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    LaunchedEffect(Unit) {
        homeViewModel.getAllHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Katalog TernakKU", fontWeight = FontWeight.Bold)
                        if (!username.isNullOrBlank()) {
                            Text(
                                text = "Halo, $username",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { homeViewModel.getAllHewan() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                    IconButton(onClick = { authViewModel.logout(onLogoutSuccess) }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Keluar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = navigateToItemEntry) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Ternak")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = homeViewModel.searchQuery,
                onValueChange = { homeViewModel.onSearchQueryChange(it) },
                placeholder = { Text("Cari nama, jenis, atau status...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cari") },
                trailingIcon = {
                    if (homeViewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { homeViewModel.onSearchQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Hapus Pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp)
            )

            when (val state = homeViewModel.homeUiState) {
                is HomeUiState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                is HomeUiState.Error -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.message,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(onClick = { homeViewModel.getAllHewan() }) {
                                Text("Coba Lagi")
                            }
                        }
                    }
                }

                is HomeUiState.Success -> {
                    if (state.listHewan.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (homeViewModel.searchQuery.isBlank())
                                    "Belum ada data hewan ternak"
                                else
                                    "Tidak ditemukan hewan dengan kata kunci tersebut",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(top = 4.dp, bottom = 84.dp)
                        ) {
                            items(state.listHewan, key = { it.id }) { hewan ->
                                HewanCard(
                                    hewan = hewan,
                                    onClick = { navigateToItemDetail(hewan.id) },
                                    onDeleteClick = { hewanToDelete = hewan }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (hewanToDelete != null) {
            AlertDialog(
                onDismissRequest = { hewanToDelete = null },
                title = { Text("Konfirmasi Hapus") },
                text = { Text("Hapus data hewan \"${hewanToDelete?.nama}\"?") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            val id = hewanToDelete!!.id
                            hewanToDelete = null
                            homeViewModel.deleteHewan(id) {}
                        }
                    ) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { hewanToDelete = null }) {
                        Text("Batal")
                    }
                }
            )
        }
    }
}

@Composable
fun HewanCard(
    hewan: Hewan,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val rupiahFormat = NumberFormat.getCurrencyInstance(Locale("id", "ID")).apply {
        maximumFractionDigits = 0
    }
    val isTersedia = hewan.status.equals("tersedia", ignoreCase = true)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                text = hewan.status.uppercase(),
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = if (isTersedia)
                                MaterialTheme.colorScheme.primaryContainer
                            else
                                MaterialTheme.colorScheme.errorContainer
                        )
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Jenis: ${hewan.jenis}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Harga: ${rupiahFormat.format(hewan.harga)}",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Hapus Hewan",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}