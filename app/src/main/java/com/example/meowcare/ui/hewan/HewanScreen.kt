package com.example.meowcare.ui.hewan

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.meowcare.R
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.AddFab
import com.example.meowcare.ui.components.AppCardShape
import com.example.meowcare.ui.components.AppSearchBar
import com.example.meowcare.ui.components.ChipChoice
import com.example.meowcare.ui.components.DropdownField
import com.example.meowcare.ui.components.FormDialog
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.ui.components.ScreenHeader
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState
import kotlinx.coroutines.launch
import java.io.File

// ===== Daftar =====

@Composable
fun HewanScreen(
    viewModel: HewanViewModel,
    onOpenDetail: (Hewan) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val query by viewModel.query.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val pelangganList by viewModel.pelangganList.collectAsState()

    var formOpen by remember { mutableStateOf(false) }
    val jumlah = (listState as? UiState.Success)?.data?.size ?: 0

    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) {
            formOpen = false
            viewModel.resetSave()
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            AddFab(
                onClick = {
                    viewModel.resetSave()
                    viewModel.loadPelanggan()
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
                title = stringResource(R.string.menu_hewan),
                subtitle = stringResource(R.string.header_jumlah, jumlah)
            )
            Spacer(Modifier.height(12.dp))

            AppSearchBar(
                query = query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.hewan_search_hint)
            )
            Spacer(Modifier.height(12.dp))

            when (val state = listState) {
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.hewan_empty))
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(state.data, key = { it.id }) { hewan ->
                                HewanCard(hewan = hewan, onClick = { onOpenDetail(hewan) })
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

    if (formOpen) {
        HewanFormDialog(
            initial = null,
            pelangganList = pelangganList,
            saveState = saveState,
            onPickFoto = viewModel::saveFoto,
            onDiscardFoto = viewModel::discardFoto,
            onSave = { pelangganId, nama, ras, umur, jenisKelamin, warna, kondisi, foto ->
                viewModel.save(
                    id = null,
                    pelangganId = pelangganId,
                    nama = nama,
                    ras = ras,
                    umur = umur,
                    jenisKelamin = jenisKelamin,
                    warna = warna,
                    kondisiKhusus = kondisi,
                    foto = foto,
                    fotoLama = null
                )
            },
            onDismiss = {
                formOpen = false
                viewModel.resetSave()
            }
        )
    }
}

@Composable
private fun HewanThumb(foto: String?, nama: String) {
    val shape = RoundedCornerShape(16.dp)
    if (foto != null) {
        AsyncImage(
            model = File(foto),
            contentDescription = nama,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(64.dp)
                .clip(shape)
        )
    } else {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(shape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nama.take(1).uppercase(),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        }
    }
}

@Composable
private fun HewanCard(hewan: Hewan, onClick: () -> Unit) {
    Card(onClick = onClick, shape = AppCardShape, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HewanThumb(foto = hewan.foto, nama = hewan.nama)
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = hewan.nama,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = stringResource(R.string.hewan_subtitle, hewan.ras, hewan.jenisKelamin),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                hewan.namaPelanggan?.let {
                    Text(
                        text = stringResource(R.string.hewan_pemilik, it),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

// ===== Form (dipakai juga oleh layar Detail Hewan) =====

@Composable
internal fun HewanFormDialog(
    initial: Hewan?,
    pelangganList: List<Pelanggan>,
    saveState: UiState<Unit>,
    onPickFoto: suspend (Uri) -> String?,
    onDiscardFoto: (String?) -> Unit,
    onSave: (
        pelangganId: Int?,
        nama: String,
        ras: String,
        umur: String,
        jenisKelamin: String,
        warna: String,
        kondisi: String,
        foto: String?
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var pelangganId by rememberSaveable { mutableStateOf(initial?.pelangganId) }
    var nama by rememberSaveable { mutableStateOf(initial?.nama.orEmpty()) }
    var ras by rememberSaveable { mutableStateOf(initial?.ras.orEmpty()) }
    var umur by rememberSaveable { mutableStateOf(initial?.umur?.toString().orEmpty()) }
    var jenisKelamin by rememberSaveable {
        mutableStateOf(initial?.jenisKelamin ?: Constants.JENIS_KELAMIN_LIST.first())
    }
    var warna by rememberSaveable { mutableStateOf(initial?.warna.orEmpty()) }
    var kondisi by rememberSaveable { mutableStateOf(initial?.kondisiKhusus.orEmpty()) }
    var foto by rememberSaveable { mutableStateOf(initial?.foto) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) {
            scope.launch {
                val path = onPickFoto(uri)
                if (path != null) {
                    if (foto != initial?.foto) onDiscardFoto(foto)
                    foto = path
                }
            }
        }
    }

    // Foto baru yang belum disimpan dibuang kalau form dibatalkan
    val dismiss: () -> Unit = {
        if (foto != initial?.foto) onDiscardFoto(foto)
        onDismiss()
    }

    FormDialog(
        title = stringResource(
            if (initial == null) R.string.hewan_form_add else R.string.hewan_form_edit
        ),
        saving = saveState is UiState.Loading,
        errorText = (saveState as? UiState.Error)?.asText(),
        onSave = { onSave(pelangganId, nama, ras, umur, jenisKelamin, warna, kondisi, foto) },
        onDismiss = dismiss
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            foto?.let {
                AsyncImage(
                    model = File(it),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(16.dp))
                )
                Spacer(Modifier.width(12.dp))
            }
            OutlinedButton(
                onClick = {
                    picker.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            ) {
                Text(
                    stringResource(
                        if (foto == null) R.string.button_pick_foto else R.string.button_change_foto
                    )
                )
            }
        }
        Spacer(Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.label_pemilik),
            style = MaterialTheme.typography.labelLarge
        )
        DropdownField(
            selectedText = pelangganList.firstOrNull { it.id == pelangganId }?.nama
                ?: initial?.namaPelanggan
                ?: stringResource(R.string.hewan_pilih_pemilik),
            options = pelangganList.map { it.id to it.nama },
            onSelect = { pelangganId = it }
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text(stringResource(R.string.label_nama)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = ras,
            onValueChange = { ras = it },
            label = { Text(stringResource(R.string.label_ras)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = umur,
            onValueChange = { umur = it.filter(Char::isDigit) },
            label = { Text(stringResource(R.string.label_umur)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        ChipChoice(
            label = stringResource(R.string.label_jenis_kelamin),
            options = Constants.JENIS_KELAMIN_LIST,
            selected = jenisKelamin,
            onSelect = { jenisKelamin = it }
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = warna,
            onValueChange = { warna = it },
            label = { Text(stringResource(R.string.label_warna)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            value = kondisi,
            onValueChange = { kondisi = it },
            label = { Text(stringResource(R.string.label_kondisi)) },
            modifier = Modifier.fillMaxWidth()
        )
    }
}