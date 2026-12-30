package com.example.meowcare.ui.layanan

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.meowcare.R
import com.example.meowcare.data.model.Layanan
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.AppSearchBar
import com.example.meowcare.ui.components.CardActions
import com.example.meowcare.ui.components.ConfirmDialog
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState
import com.example.meowcare.util.formatRupiah

@Composable
fun LayananScreen(viewModel: LayananViewModel) {
    val listState by viewModel.listState.collectAsState()
    val query by viewModel.query.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()
    val context = LocalContext.current

    var formOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Layanan?>(null) }
    var toDelete by remember { mutableStateOf<Layanan?>(null) }

    // Simpan berhasil: tutup form
    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) {
            formOpen = false
            editing = null
            viewModel.resetSave()
        }
    }

    // Hapus gagal (misalnya layanan masih dipakai reservasi): tampilkan pesan server
    val deleteError = (deleteState as? UiState.Error)?.asText()
    LaunchedEffect(deleteState) {
        if (deleteError != null) {
            Toast.makeText(context, deleteError, Toast.LENGTH_LONG).show()
        }
        if (deleteState is UiState.Success || deleteState is UiState.Error) {
            viewModel.resetDelete()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    viewModel.resetSave()
                    editing = null
                    formOpen = true
                }
            ) {
                Text(stringResource(R.string.button_add))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Text(
                text = stringResource(R.string.menu_layanan),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            AppSearchBar(
                query = query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.layanan_search_hint)
            )
            Spacer(Modifier.height(12.dp))

            when (val state = listState) {
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.layanan_empty))
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(state.data, key = { it.id }) { layanan ->
                                LayananCard(
                                    layanan = layanan,
                                    onEdit = {
                                        viewModel.resetSave()
                                        editing = layanan
                                        formOpen = true
                                    },
                                    onDelete = { toDelete = layanan }
                                )
                            }
                        }
                    }
                }
                is UiState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.asText(),
                            color = MaterialTheme.colorScheme.error
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = viewModel::refresh) {
                            Text(stringResource(R.string.button_retry))
                        }
                    }
                }
                else -> LoadingView()
            }
        }
    }

    if (formOpen) {
        LayananFormDialog(
            initial = editing,
            saveState = saveState,
            onSave = { nama, deskripsi, harga, satuan ->
                viewModel.save(editing?.id, nama, deskripsi, harga, satuan)
            },
            onDismiss = {
                formOpen = false
                editing = null
                viewModel.resetSave()
            }
        )
    }

    toDelete?.let { item ->
        ConfirmDialog(
            title = stringResource(R.string.layanan_delete_title),
            message = stringResource(R.string.layanan_delete_message, item.namaLayanan),
            onConfirm = {
                viewModel.delete(item.id)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun LayananCard(
    layanan: Layanan,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        ) {
            Text(
                text = layanan.namaLayanan,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            layanan.deskripsi?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(
                    R.string.layanan_price_format,
                    formatRupiah(layanan.harga),
                    layanan.satuan
                ),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(8.dp))
            CardActions(onEdit = onEdit, onDelete = onDelete)
        }
    }
}

@Composable
private fun LayananFormDialog(
    initial: Layanan?,
    saveState: UiState<Unit>,
    onSave: (nama: String, deskripsi: String, harga: String, satuan: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(initial?.namaLayanan.orEmpty()) }
    var deskripsi by rememberSaveable { mutableStateOf(initial?.deskripsi.orEmpty()) }
    var harga by rememberSaveable { mutableStateOf(initial?.harga?.toString().orEmpty()) }
    var satuan by rememberSaveable {
        mutableStateOf(initial?.satuan ?: Constants.SATUAN_LIST.first())
    }
    val isSaving = saveState is UiState.Loading

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.layanan_form_add else R.string.layanan_form_edit
                )
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text(stringResource(R.string.label_nama_layanan)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text(stringResource(R.string.label_deskripsi)) },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = harga,
                    onValueChange = { harga = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_harga)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.label_satuan),
                    style = MaterialTheme.typography.labelLarge
                )
                Constants.SATUAN_LIST.forEach { option ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = satuan == option,
                                onClick = { satuan = option },
                                role = Role.RadioButton
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = satuan == option, onClick = null)
                        Text(
                            text = option,
                            modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
                        )
                    }
                }
                (saveState as? UiState.Error)?.let {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = it.asText(),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(nama, deskripsi, harga, satuan) },
                enabled = !isSaving
            ) {
                Text(stringResource(R.string.button_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.button_cancel))
            }
        }
    )
}