package com.example.ucp2pam_0181.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ucp2pam_0181.R
import com.example.ucp2pam_0181.viewmodel.FormHewanUiState
import com.example.ucp2pam_0181.viewmodel.PenyediaViewModel
import com.example.ucp2pam_0181.viewmodel.TambahHewanViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val DAFTAR_JENIS_HEWAN = listOf(
    "Sapi",
    "Kambing",
    "Domba",
    "Kerbau",
    "Ayam",
    "Bebek"
)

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

@OptIn(ExperimentalMaterial3Api::class)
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
    var showDatePicker by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }

    val batasMaksimalHariIni = remember {
        val localCal = Calendar.getInstance()
        val utcCal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                localCal.get(Calendar.YEAR),
                localCal.get(Calendar.MONTH),
                localCal.get(Calendar.DAY_OF_MONTH),
                23,
                59,
                59
            )
        }
        utcCal.timeInMillis
    }

    val tahunSekarang = remember { Calendar.getInstance().get(Calendar.YEAR) }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis <= batasMaksimalHariIni
            }

            override fun isSelectableYear(year: Int): Boolean {
                return year <= tahunSekarang
            }
        }
    )

    val isNamaInvalid = uiState.nama.isNotEmpty() && !Regex("^[a-zA-Z\\s]+$").matches(uiState.nama)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        OutlinedTextField(
            value = uiState.nama,
            onValueChange = { input ->
                val filtered = input.filter { it.isLetter() || it == ' ' }
                onNamaChange(filtered)
            },
            label = { Text(stringResource(R.string.nama_hewan)) },
            supportingText = {
                Text(
                    text = if (isNamaInvalid) "Hanya huruf dan spasi yang diperbolehkan"
                    else "Hanya diperbolehkan huruf (A-Z)"
                )
            },
            isError = isNamaInvalid,
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        ExposedDropdownMenuBox(
            expanded = dropdownExpanded,
            onExpandedChange = { dropdownExpanded = !dropdownExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                value = uiState.jenis,
                onValueChange = {},
                readOnly = true,
                label = { Text("Jenis Hewan") },
                placeholder = { Text("Pilih jenis hewan") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded)
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                singleLine = true,
                modifier = Modifier
                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )

            ExposedDropdownMenu(
                expanded = dropdownExpanded,
                onDismissRequest = { dropdownExpanded = false }
            ) {
                DAFTAR_JENIS_HEWAN.forEach { opsiJenis ->
                    DropdownMenuItem(
                        text = { Text(text = opsiJenis) },
                        onClick = {
                            onJenisChange(opsiJenis)
                            dropdownExpanded = false
                        },
                        contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                    )
                }
            }
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = uiState.tanggalLahir,
                onValueChange = {},
                readOnly = true,
                label = { Text("Tanggal Lahir") },
                placeholder = { Text("Pilih tanggal lahir") },
                supportingText = { Text("Opsional. Maksimal hari ini") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = "Pilih Tanggal"
                    )
                },
                trailingIcon = {
                    if (uiState.tanggalLahir.isNotEmpty()) {
                        IconButton(onClick = { onTanggalChange("") }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Hapus Tanggal"
                            )
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { showDatePicker = true }
            )
        }

        OutlinedTextField(
            value = uiState.harga,
            onValueChange = { input ->
                val digitsOnly = input.filter { it.isDigit() }
                onHargaChange(digitsOnly)
            },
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

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onTanggalChange(formatMillisToIsoDate(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.btn_batal))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun formatMillisToIsoDate(millis: Long): String {
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    formatter.timeZone = TimeZone.getTimeZone("UTC")
    return formatter.format(Date(millis))
}