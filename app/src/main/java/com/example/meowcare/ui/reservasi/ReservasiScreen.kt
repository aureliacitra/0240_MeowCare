package com.example.meowcare.ui.reservasi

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.meowcare.R
import com.example.meowcare.data.model.Reservasi
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.AddFab
import com.example.meowcare.ui.components.AppCardShape
import com.example.meowcare.ui.components.AppSearchBar
import com.example.meowcare.ui.components.ChipChoice
import com.example.meowcare.ui.components.DateField
import com.example.meowcare.ui.components.DropdownField
import com.example.meowcare.ui.components.FormDialog
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.ui.components.ScreenHeader
import com.example.meowcare.util.BiayaCalculator
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState
import com.example.meowcare.util.formatRupiah
import java.time.LocalDate

@Composable
fun ReservasiScreen(
    viewModel: ReservasiViewModel,
    onOpenDetail: (Reservasi) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val query by viewModel.query.collectAsState()
    var formOpen by remember { mutableStateOf(false) }
    val jumlah = (listState as? UiState.Success)?.data?.size ?: 0

    Scaffold(
        contentWindowInsets = WindowInsets(0.dp, 0.dp, 0.dp, 0.dp),
        floatingActionButton = {
            AddFab(
                onClick = {
                    viewModel.resetSave()
                    viewModel.loadOptions()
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
                title = stringResource(R.string.menu_reservasi),
                subtitle = stringResource(R.string.header_jumlah, jumlah)
            )
            Spacer(Modifier.height(12.dp))

            AppSearchBar(
                query = query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = stringResource(R.string.reservasi_search_hint)
            )
            Spacer(Modifier.height(12.dp))

            when (val state = listState) {
                is UiState.Success -> {
                    if (state.data.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(stringResource(R.string.reservasi_empty))
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(bottom = 88.dp)
                        ) {
                            items(state.data, key = { it.id }) { reservasi ->
                                ReservasiCard(
                                    reservasi = reservasi,
                                    onClick = { onOpenDetail(reservasi) }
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

    if (formOpen) {
        ReservasiFormDialog(
            initial = null,
            viewModel = viewModel,
            onDismiss = { formOpen = false }
        )
    }
}

@Composable
internal fun StatusChip(status: String) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (status) {
        Constants.STATUS_DITITIPKAN -> colors.primaryContainer to colors.onPrimaryContainer
        Constants.STATUS_SELESAI -> colors.surfaceVariant to colors.onSurfaceVariant
        Constants.STATUS_DIBATALKAN -> colors.errorContainer to colors.onErrorContainer
        else -> colors.secondaryContainer to colors.onSecondaryContainer
    }
    Surface(shape = RoundedCornerShape(50), color = container) {
        Text(
            text = status,
            style = MaterialTheme.typography.labelMedium,
            color = content,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ReservasiCard(reservasi: Reservasi, onClick: () -> Unit) {
    val dibayar = reservasi.metodePembayaran != null

    Card(onClick = onClick, shape = AppCardShape, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = reservasi.namaHewan.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = reservasi.namaPelanggan.orEmpty() + " • " +
                                reservasi.namaLayanan.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusChip(status = reservasi.status)
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.reservasi_tanggal, reservasi.tglMasuk, reservasi.tglKeluar),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.reservasi_total, formatRupiah(reservasi.totalBiaya)),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = reservasi.metodePembayaran?.let {
                        stringResource(R.string.reservasi_dibayar, it)
                    } ?: stringResource(R.string.reservasi_belum_dibayar),
                    style = MaterialTheme.typography.bodySmall,
                    color = if (dibayar) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.secondary
                    }
                )
            }
        }
    }
}

// Form tambah dan ubah reservasi. Dipakai oleh daftar (tambah) dan detail (ubah).
@Composable
internal fun ReservasiFormDialog(
    initial: Reservasi?,
    viewModel: ReservasiViewModel,
    onDismiss: () -> Unit
) {
    val saveState by viewModel.saveState.collectAsState()
    val quickState by viewModel.quickState.collectAsState()
    val pelangganList by viewModel.pelangganList.collectAsState()
    val hewanList by viewModel.hewanList.collectAsState()
    val layananList by viewModel.layananList.collectAsState()

    var pelangganId by rememberSaveable { mutableStateOf(initial?.pelangganId) }
    var hewanId by rememberSaveable { mutableStateOf(initial?.hewanId) }
    var layananId by rememberSaveable { mutableStateOf(initial?.layananId) }
    var tglMasuk by rememberSaveable {
        mutableStateOf<String?>(initial?.tglMasuk ?: LocalDate.now().toString())
    }
    var tglKeluar by rememberSaveable {
        mutableStateOf<String?>(initial?.tglKeluar ?: LocalDate.now().plusDays(1).toString())
    }
    // Selama tanggal keluar belum diubah manual, ia ikut tanggal masuk + 1 hari
    var keluarManual by rememberSaveable { mutableStateOf(initial != null) }
    var status by rememberSaveable { mutableStateOf(initial?.status ?: Constants.STATUS_DEFAULT) }
    var metode by rememberSaveable { mutableStateOf(initial?.metodePembayaran) }
    var showAddPelanggan by remember { mutableStateOf(false) }
    var showAddHewan by remember { mutableStateOf(false) }

    fun close() {
        viewModel.resetSave()
        viewModel.resetQuick()
        onDismiss()
    }

    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) close()
    }

    val hewanMilikPelanggan = hewanList.filter { it.pelangganId == pelangganId }
    val layananTerpilih = layananList.firstOrNull { it.id == layananId }
    val estimasi = layananTerpilih?.let {
        runCatching { BiayaCalculator.estimasi(it.harga, it.satuan, tglMasuk, tglKeluar) }.getOrNull()
    }

    val pelangganText = pelangganList.firstOrNull { it.id == pelangganId }?.nama
        ?: initial?.namaPelanggan?.takeIf { pelangganId == initial.pelangganId }
        ?: stringResource(R.string.hewan_pilih_pemilik)
    val hewanText = hewanList.firstOrNull { it.id == hewanId }?.nama
        ?: initial?.namaHewan?.takeIf { hewanId == initial.hewanId }
        ?: stringResource(R.string.hewan_pilih)
    val layananText = layananTerpilih?.namaLayanan
        ?: initial?.namaLayanan?.takeIf { layananId == initial.layananId }
        ?: ""
    val belumDibayar = stringResource(R.string.reservasi_belum_dibayar)

    FormDialog(
        title = stringResource(
            if (initial == null) R.string.reservasi_form_add else R.string.reservasi_form_edit
        ),
        saving = saveState is UiState.Loading,
        errorText = (saveState as? UiState.Error)?.asText(),
        onSave = {
            viewModel.save(
                id = initial?.id,
                pelangganId = pelangganId,
                hewanId = hewanId,
                layananId = layananId,
                tglMasuk = tglMasuk,
                tglKeluar = tglKeluar,
                status = status,
                metode = metode
            )
        },
        onDismiss = { close() }
    ) {
        Text(stringResource(R.string.label_pemilik), style = MaterialTheme.typography.labelLarge)
        DropdownField(
            selectedText = pelangganText,
            options = pelangganList.map { it.id to it.nama },
            onSelect = {
                if (it != pelangganId) {
                    pelangganId = it
                    hewanId = null // hewan harus milik pelanggan yang dipilih
                }
            }
        )
        TextButton(
            onClick = {
                viewModel.resetQuick()
                showAddPelanggan = true
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.reservasi_add_pelanggan))
        }

        Text(stringResource(R.string.menu_hewan), style = MaterialTheme.typography.labelLarge)
        DropdownField(
            selectedText = hewanText,
            enabled = pelangganId != null,
            options = hewanMilikPelanggan.map { it.id to it.nama },
            onSelect = { hewanId = it }
        )
        TextButton(
            onClick = {
                viewModel.resetQuick()
                showAddHewan = true
            },
            enabled = pelangganId != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.reservasi_add_hewan))
        }

        ChipChoice(
            label = stringResource(R.string.label_layanan),
            options = layananList.map { it.namaLayanan },
            selected = layananText,
            onSelect = { nama -> layananId = layananList.firstOrNull { it.namaLayanan == nama }?.id }
        )
        Spacer(Modifier.height(8.dp))

        DateField(
            label = stringResource(R.string.label_tgl_masuk),
            value = tglMasuk,
            onValueChange = { baru ->
                tglMasuk = baru
                if (!keluarManual && baru != null) {
                    runCatching { LocalDate.parse(baru).plusDays(1).toString() }
                        .getOrNull()?.let { tglKeluar = it }
                }
            }
        )
        Spacer(Modifier.height(8.dp))
        DateField(
            label = stringResource(R.string.label_tgl_keluar),
            value = tglKeluar,
            onValueChange = {
                keluarManual = true
                tglKeluar = it
            }
        )

        estimasi?.let {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.reservasi_estimasi, formatRupiah(it)),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(8.dp))

        ChipChoice(
            label = stringResource(R.string.label_status),
            options = Constants.STATUS_LIST,
            selected = status,
            onSelect = {
                status = it
                if (it == Constants.STATUS_DIBATALKAN) metode = null
            }
        )

        if (status != Constants.STATUS_DIBATALKAN) {
            Spacer(Modifier.height(8.dp))
            ChipChoice(
                label = stringResource(R.string.label_metode),
                options = listOf(belumDibayar) + Constants.METODE_PEMBAYARAN_LIST,
                selected = metode ?: belumDibayar,
                onSelect = { metode = if (it == belumDibayar) null else it }
            )
        }
    }

    if (showAddPelanggan) {
        QuickPelangganDialog(
            quickState = quickState,
            onSave = { nama, noHp, alamat ->
                viewModel.addPelanggan(nama, noHp, alamat) { newId ->
                    pelangganId = newId
                    hewanId = null
                    showAddPelanggan = false
                }
            },
            onDismiss = {
                viewModel.resetQuick()
                showAddPelanggan = false
            }
        )
    }

    if (showAddHewan) {
        val ownerId = pelangganId
        if (ownerId != null) {
            QuickHewanDialog(
                quickState = quickState,
                onSave = { nama, ras, umur, jenisKelamin, warna ->
                    viewModel.addHewan(ownerId, nama, ras, umur, jenisKelamin, warna) { newId ->
                        hewanId = newId
                        showAddHewan = false
                    }
                },
                onDismiss = {
                    viewModel.resetQuick()
                    showAddHewan = false
                }
            )
        }
    }
}

@Composable
private fun QuickPelangganDialog(
    quickState: UiState<Unit>,
    onSave: (nama: String, noHp: String, alamat: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var noHp by rememberSaveable { mutableStateOf("") }
    var alamat by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_pelanggan_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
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
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = alamat,
                    onValueChange = { alamat = it },
                    label = { Text(stringResource(R.string.label_alamat)) },
                    modifier = Modifier.fillMaxWidth()
                )
                (quickState as? UiState.Error)?.let {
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
                onClick = { onSave(nama, noHp, alamat) },
                enabled = quickState !is UiState.Loading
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
private fun QuickHewanDialog(
    quickState: UiState<Unit>,
    onSave: (nama: String, ras: String, umur: String, jenisKelamin: String, warna: String) -> Unit,
    onDismiss: () -> Unit
) {
    var nama by rememberSaveable { mutableStateOf("") }
    var ras by rememberSaveable { mutableStateOf("") }
    var umur by rememberSaveable { mutableStateOf("") }
    var jenisKelamin by rememberSaveable { mutableStateOf(Constants.JENIS_KELAMIN_LIST.first()) }
    var warna by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.quick_hewan_title)) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text(stringResource(R.string.label_nama)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = ras,
                    onValueChange = { ras = it },
                    label = { Text(stringResource(R.string.label_ras)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = umur,
                    onValueChange = { umur = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_umur)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                ChipChoice(
                    label = stringResource(R.string.label_jenis_kelamin),
                    options = Constants.JENIS_KELAMIN_LIST,
                    selected = jenisKelamin,
                    onSelect = { jenisKelamin = it }
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = warna,
                    onValueChange = { warna = it },
                    label = { Text(stringResource(R.string.label_warna)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                (quickState as? UiState.Error)?.let {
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
                onClick = { onSave(nama, ras, umur, jenisKelamin, warna) },
                enabled = quickState !is UiState.Loading
            ) {
                Text(stringResource(R.string.button_save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.button_cancel)) }
        }
    )
}