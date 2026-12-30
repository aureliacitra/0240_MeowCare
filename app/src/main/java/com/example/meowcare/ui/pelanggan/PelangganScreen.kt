package com.example.meowcare.ui.pelanggan

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.meowcare.R
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.AddFab
import com.example.meowcare.ui.components.AppCardShape
import com.example.meowcare.ui.components.AppSearchBar
import com.example.meowcare.ui.components.ConfirmDialog
import com.example.meowcare.ui.components.DetailTopBar
import com.example.meowcare.ui.components.FormDialog
import com.example.meowcare.ui.components.InfoRow
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.ui.components.ScreenHeader
import com.example.meowcare.ui.hewan.HewanViewModel
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState

// Jumlah bubble nama hewan yang ditampilkan di card, sisanya jadi "+N"
private const val MAX_BUBBLE = 3

@Composable
fun PelangganScreen(
    viewModel: PelangganViewModel,
    hewanViewModel: HewanViewModel
) {
    val listState by viewModel.listState.collectAsState()
    val query by viewModel.query.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()
    val hewanState by hewanViewModel.listState.collectAsState()
    val context = LocalContext.current

    var detailId by rememberSaveable { mutableStateOf<Int?>(null) }
    var formOpen by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<Pelanggan?>(null) }
    var toDelete by remember { mutableStateOf<Pelanggan?>(null) }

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

    // Muat ulang data hewan saat layar dibuka dan saat detail dibuka
    LaunchedEffect(detailId) {
        hewanViewModel.refresh()
    }

    // Hewan dikelompokkan per pelanggan untuk bubble di card dan daftar di detail
    val hewanPerPelanggan = (hewanState as? UiState.Success)?.data
        ?.groupBy { it.pelangganId }
        .orEmpty()

    val detail = (listState as? UiState.Success)?.data?.firstOrNull { it.id == detailId }
    val jumlah = (listState as? UiState.Success)?.data?.size ?: 0

    // Pelanggan sudah tidak ada (misalnya terhapus): tutup detail
    LaunchedEffect(listState, detail) {
        if (detailId != null && listState is UiState.Success && detail == null) {
            detailId = null
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        floatingActionButton = {
            AddFab(
                onClick = {
                    viewModel.resetSave()
                    editing = null
                    formOpen = true
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(8.dp))
            ScreenHeader(
                title = stringResource(R.string.menu_pelanggan),
                subtitle = stringResource(R.string.header_jumlah, jumlah)
            )
            Spacer(Modifier.height(12.dp))

            AppSearchBar(
                query = query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.pelanggan_search_hint)
            )
            Spacer(Modifier.height(12.dp))

            when (val state = listState) {
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.pelanggan_empty))
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(state.data, key = { it.id }) { pelanggan ->
                                PelangganCard(
                                    pelanggan = pelanggan,
                                    hewanList = hewanPerPelanggan[pelanggan.id].orEmpty(),
                                    onClick = { detailId = pelanggan.id }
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
                        Text(text = state.asText(), color = MaterialTheme.colorScheme.error)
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

    detail?.let { item ->
        PelangganDetailDialog(
            pelanggan = item,
            hewanList = if (hewanState is UiState.Success) {
                hewanPerPelanggan[item.id].orEmpty()
            } else {
                null
            },
            onBack = { detailId = null },
            onEdit = {
                viewModel.resetSave()
                editing = item
                formOpen = true
            },
            onDelete = { toDelete = item }
        )
    }

    if (formOpen) {
        PelangganFormDialog(
            initial = editing,
            saveState = saveState,
            onSave = { nama, noHp, alamat, catatan ->
                viewModel.save(editing?.id, nama, noHp, alamat, catatan)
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
            title = stringResource(R.string.pelanggan_delete_title),
            message = stringResource(R.string.pelanggan_delete_message, item.nama),
            onConfirm = {
                viewModel.delete(item.id)
                toDelete = null
            },
            onDismiss = { toDelete = null }
        )
    }
}

@Composable
private fun HewanBubble(text: String, highlighted: Boolean = false) {
    val colors = MaterialTheme.colorScheme
    Surface(
        shape = RoundedCornerShape(50),
        color = if (highlighted) colors.surfaceVariant else colors.secondaryContainer
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlighted) colors.onSurfaceVariant else colors.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PelangganCard(
    pelanggan: Pelanggan,
    hewanList: List<Hewan>,
    onClick: () -> Unit
) {
    Card(onClick = onClick, shape = AppCardShape, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = pelanggan.nama,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = pelanggan.noHp,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = pelanggan.alamat,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(8.dp))
            if (hewanList.isEmpty()) {
                Text(
                    text = stringResource(R.string.pelanggan_hewan_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    hewanList.take(MAX_BUBBLE).forEach { HewanBubble(text = it.nama) }
                    val sisa = hewanList.size - MAX_BUBBLE
                    if (sisa > 0) HewanBubble(text = "+$sisa", highlighted = true)
                }
            }
        }
    }
}

// Detail pelanggan layar penuh, memuat daftar hewan miliknya (SRS: Detail Pelanggan)
@Composable
private fun PelangganDetailDialog(
    pelanggan: Pelanggan,
    hewanList: List<Hewan>?,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Dialog(
        onDismissRequest = onBack,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize().systemBarsPadding()) {
                DetailTopBar(
                    title = stringResource(R.string.pelanggan_detail_title),
                    onBack = onBack,
                    onEdit = onEdit,
                    onDelete = onDelete
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Card(shape = AppCardShape, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            InfoRow(stringResource(R.string.label_nama), pelanggan.nama)
                            InfoRow(stringResource(R.string.label_no_hp), pelanggan.noHp)
                            InfoRow(stringResource(R.string.label_alamat), pelanggan.alamat)
                            pelanggan.catatan?.takeIf { it.isNotBlank() }?.let {
                                InfoRow(stringResource(R.string.label_catatan), it)
                            }
                        }
                    }

                    Text(
                        text = stringResource(R.string.menu_hewan),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    when {
                        hewanList == null -> LoadingView()
                        hewanList.isEmpty() -> Text(
                            text = stringResource(R.string.pelanggan_hewan_empty),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        else -> hewanList.forEach { hewan ->
                            Card(shape = AppCardShape, modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Text(
                                        text = hewan.nama,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = hewan.ras + " • " + hewan.jenisKelamin,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PelangganFormDialog(
    initial: Pelanggan?,
    saveState: UiState<Unit>,
    onSave: (nama: String, noHp: String, alamat: String, catatan: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf(initial?.nama.orEmpty()) }
    var noHp by rememberSaveable { mutableStateOf(initial?.noHp.orEmpty()) }
    var alamat by rememberSaveable { mutableStateOf(initial?.alamat.orEmpty()) }
    var catatan by rememberSaveable { mutableStateOf(initial?.catatan.orEmpty()) }

    FormDialog(
        title = stringResource(
            if (initial == null) R.string.pelanggan_form_add else R.string.pelanggan_form_edit
        ),
        saving = saveState is UiState.Loading,
        errorText = (saveState as? UiState.Error)?.asText(),
        onSave = { onSave(nama, noHp, alamat, catatan) },
        onDismiss = onDismiss
    ) {
        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text(stringResource(R.string.label_nama)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = noHp,
            onValueChange = { noHp = it.filter(Char::isDigit) },
            label = { Text(stringResource(R.string.label_no_hp)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            supportingText = { Text("${noHp.length}/${Constants.NO_HP_MAX_LENGTH}") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = alamat,
            onValueChange = { alamat = it },
            label = { Text(stringResource(R.string.label_alamat)) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = catatan,
            onValueChange = { catatan = it },
            label = { Text(stringResource(R.string.label_catatan)) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}