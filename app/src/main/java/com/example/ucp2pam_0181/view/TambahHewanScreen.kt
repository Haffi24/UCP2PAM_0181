package com.example.ucp2pam_0181.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0181.R
import com.example.ucp2pam_0181.viewmodel.FormHewanUiState
import com.example.ucp2pam_0181.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0181.viewmodel.TambahHewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TambahHewanScreen(
    onNavigateBack: () -> Unit,
    onSimpanSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: TambahHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.statusUI.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSimpanSuccess()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.tambah_hewan_title),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        FormHewanBody(
            uiState = uiState,
            tombolLabel = stringResource(R.string.btn_simpan),
            onNamaChange = { viewModel.updateForm(nama = it) },
            onJenisChange = { viewModel.updateForm(jenis = it) },
            onTanggalChange = { viewModel.updateForm(tanggalLahir = it) },
            onHargaChange = { viewModel.updateForm(harga = it) },
            onStatusChange = { viewModel.updateForm(status = it) },
            onSubmit = viewModel::simpanHewan,
            modifier = Modifier.padding(innerPadding)
        )
    }
}

@Composable
fun FormHewanBody(
    uiState: FormHewanUiState,
    tombolLabel: String,
    onNamaChange: (String) -> Unit,
    onJenisChange: (String) -> Unit,
    onTanggalChange: (String) -> Unit,
    onHargaChange: (String) -> Unit,
    onStatusChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = uiState.nama,
            onValueChange = onNamaChange,
            label = { Text(stringResource(R.string.nama_hewan)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.jenis,
            onValueChange = onJenisChange,
            label = { Text(stringResource(R.string.jenis_hewan)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.tanggalLahir,
            onValueChange = onTanggalChange,
            label = { Text(stringResource(R.string.tanggal_lahir)) },
            placeholder = { Text("2024-05-10") },
            supportingText = { Text("Opsional. Gunakan format YYYY-MM-DD") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.harga,
            onValueChange = onHargaChange,
            label = { Text(stringResource(R.string.harga_hewan)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.status_hewan),
            style = MaterialTheme.typography.labelLarge
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("tersedia" to "Tersedia", "terjual" to "Terjual").forEach { (nilai, label) ->
                FilterChip(
                    selected = uiState.status == nilai,
                    onClick = { onStatusChange(nilai) },
                    label = { Text(label) }
                )
            }
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick = onSubmit,
            enabled = !uiState.isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(text = tombolLabel, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}