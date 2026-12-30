package com.example.meowcare.ui.catatan

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.meowcare.R
import com.example.meowcare.data.model.CatatanPerawatan
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.AppSearchBar
import com.example.meowcare.ui.components.CardActions
import com.example.meowcare.ui.components.ConfirmDialog
import com.example.meowcare.ui.components.DateField
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState
import java.time.LocalDate

@Composable
fun CatatanScreen(
    viewModel: CatatanViewModel,
    namaHewan: String,
    onBack: () -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val query by viewModel.query.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()
    val hewanList by viewModel.hewanList.collectAsState()
    val context = LocalContext.current
    val semua = viewModel.semuaHewan
    val namaById = remember(hewanList) { hewanList.associate { it.id to it.nama } }
    val hewanUnknown = stringResource(R.string.catatan_hewan_unknown)

    var formOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<CatatanPerawatan?>(null) }
    var toDelete by remember { mutableStateOf<CatatanPerawatan?>(null) }

    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) {
            formOpen = false
            editing = null
            viewModel.resetSave()
        }
    }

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
        Column(modifier = Modifier.padding(padding)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 8.dp)
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.detail_back)
                    )
                }
                Text(
                    text = if (semua) {
                        stringResource(R.string.catatan_title_semua)
                    } else {
                        stringResource(R.string.catatan_title, namaHewan)
                    },
                    style = MaterialTheme.typography.headlineSmall
                )
            }

            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                AppSearchBar(
                    query = query,
                    onQueryChange = viewModel::onQueryChange,
                    placeholder = stringResource(R.string.catatan_search_hint)
                )
                Spacer(Modifier.height(12.dp))

                when (val state = listState) {
                    is UiState.Success -> {
                        if (state.data.unreadable) {
                            Text(
                                text = stringResource(R.string.catatan_unreadable),
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(Modifier.height(8.dp))
                        }
                        if (state.data.items.isEmpty()) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(stringResource(R.string.catatan_empty))
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding = PaddingValues(bottom = 88.dp)
                            ) {
                                items(state.data.items, key = { it.id }) { catatan ->
                                    CatatanCard(
                                        catatan = catatan,
                                        namaHewan = if (semua) {
                                            namaById[catatan.hewanId] ?: hewanUnknown
                                        } else {
                                            null
                                        },
                                        onEdit = {
                                            viewModel.resetSave()
                                            editing = catatan
                                            formOpen = true
                                        },
                                        onDelete = { toDelete = catatan }
                                    )
                                }
                            }
                        }
                    }
                    else -> LoadingView()
                }
            }
        }
    }

    if (formOpen) {
        CatatanFormDialog(
            initial = editing,
            semuaHewan = semua,
            hewanList = hewanList,
            saveState = saveState,
            onSave = { hewanId, tanggal, jenis, judul, isi ->
                viewModel.save(editing?.id, hewanId, tanggal, jenis, judul, isi)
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
            title = stringResource(R.string.catatan_delete_title),
            message = stringResource(R.string.catatan_delete_message, item.judul),
            onConfirm = {
                viewModel.delete(item.id)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun CatatanCard(
    catatan: CatatanPerawatan,
    namaHewan: String?,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 4.dp)
        ) {
            if (namaHewan != null) {
                Text(
                    text = namaHewan,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Text(
                text = catatan.judul,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = stringResource(R.string.catatan_meta, catatan.tanggal, catatan.jenisCatatan),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(6.dp))
            Text(text = catatan.isi, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(8.dp))
            CardActions(onEdit = onEdit, onDelete = onDelete)
        }
    }
}

@Composable
private fun CatatanFormDialog(
    initial: CatatanPerawatan?,
    semuaHewan: Boolean,
    hewanList: List<Hewan>,
    saveState: UiState<Unit>,
    onSave: (hewanId: Int?, tanggal: String?, jenis: String, judul: String, isi: String) -> Unit,
    onDismiss: () -> Unit
) {
    var hewanId by rememberSaveable { mutableStateOf(initial?.hewanId) }
    // Tanggal bawaan: hari ini (REQ-CAT-01)
    var tanggal by rememberSaveable {
        mutableStateOf<String?>(initial?.tanggal ?: LocalDate.now().toString())
    }
    var jenis by rememberSaveable {
        mutableStateOf(initial?.jenisCatatan ?: Constants.JENIS_CATATAN_LIST.first())
    }
    // Judul terisi otomatis dari jenis, tetap bisa diubah
    var judul by rememberSaveable {
        mutableStateOf(initial?.judul ?: Constants.JENIS_CATATAN_LIST.first())
    }
    var isi by rememberSaveable { mutableStateOf(initial?.isi.orEmpty()) }
    val isSaving = saveState is UiState.Loading

    val hewanText = hewanList.firstOrNull { it.id == hewanId }?.nama
        ?: stringResource(R.string.hewan_pilih)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (initial == null) R.string.catatan_form_add else R.string.catatan_form_edit
                )
            )
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                if (semuaHewan) {
                    Text(
                        text = stringResource(R.string.menu_hewan),
                        style = MaterialTheme.typography.labelLarge
                    )
                    HewanDropdown(
                        selectedText = hewanText,
                        options = hewanList.map { it.id to it.nama },
                        onSelect = { hewanId = it }
                    )
                    Spacer(Modifier.height(8.dp))
                }

                DateField(
                    label = stringResource(R.string.label_tanggal),
                    value = tanggal,
                    onValueChange = { tanggal = it }
                )
                Spacer(Modifier.height(8.dp))

                Text(
                    text = stringResource(R.string.label_jenis_catatan),
                    style = MaterialTheme.typography.labelLarge
                )
                Constants.JENIS_CATATAN_LIST.forEach { option ->
                    RadioRow(
                        text = option,
                        selected = jenis == option,
                        onClick = {
                            if (judul.isBlank() || judul == jenis) judul = option
                            jenis = option
                        }
                    )
                }
                Spacer(Modifier.height(8.dp))

                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text(stringResource(R.string.label_judul)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = isi,
                    onValueChange = { isi = it },
                    label = { Text(stringResource(R.string.label_isi)) },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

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
                onClick = { onSave(hewanId, tanggal, jenis, judul, isi) },
                enabled = !isSaving
            ) {
                Text(stringResource(R.string.button_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.button_cancel)) }
        }
    )
}

@Composable
private fun HewanDropdown(
    selectedText: String,
    options: List<Pair<Int, String>>,
    onSelect: (Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var widthPx by remember { mutableStateOf(0) }
    val widthDp = with(LocalDensity.current) { widthPx.toDp() }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged { widthPx = it.width }
    ) {
        OutlinedButton(
            onClick = { expanded = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(selectedText)
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.width(widthDp)
        ) {
            options.forEach { (id, text) ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = text,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center
                        )
                    },
                    onClick = {
                        onSelect(id)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun RadioRow(text: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(text = text, modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp))
    }
}