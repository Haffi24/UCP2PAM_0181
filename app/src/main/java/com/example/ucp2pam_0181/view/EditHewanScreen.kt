package com.example.ucp2pam_0181.view

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0181.R
import com.example.ucp2pam_0181.viewmodel.EditHewanViewModel
import com.example.ucp2pam_0181.viewmodel.PenyediaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHewanScreen(
    onNavigateBack: () -> Unit,
    onUpdateSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditHewanViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.statusUI.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onUpdateSuccess()
        }
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TernakTopAppBar(
                title = stringResource(R.string.edit_hewan_title),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading && uiState.nama.isBlank()) {
            LoadingView(modifier = Modifier.padding(innerPadding))
        } else {
            FormHewanBody(
                uiState = uiState,
                tombolLabel = stringResource(R.string.btn_update),
                onNamaChange = { viewModel.updateForm(nama = it) },
                onJenisChange = { viewModel.updateForm(jenis = it) },
                onTanggalChange = { viewModel.updateForm(tanggalLahir = it) },
                onHargaChange = { viewModel.updateForm(harga = it) },
                onStatusChange = { viewModel.updateForm(status = it) },
                onSubmit = viewModel::updateHewan,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}