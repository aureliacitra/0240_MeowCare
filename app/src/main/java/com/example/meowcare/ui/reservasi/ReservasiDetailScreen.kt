package com.example.meowcare.ui.reservasi

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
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
import androidx.compose.ui.unit.dp
import com.example.meowcare.R
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.ConfirmDialog
import com.example.meowcare.ui.components.DetailTopBar
import com.example.meowcare.ui.components.InfoRow
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState
import com.example.meowcare.util.formatRupiah

@Composable
fun ReservasiDetailScreen(
    viewModel: ReservasiViewModel,
    reservasiId: Int,
    onBack: () -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val actionState by viewModel.actionState.collectAsState()
    val context = LocalContext.current

    var showPay by remember { mutableStateOf(false) }
    var showWarn by remember { mutableStateOf(false) }
    var showForm by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }

    val reservasi = (listState as? UiState.Success)?.data?.firstOrNull { it.id == reservasiId }

    // Data sudah tidak ada (misalnya terhapus): kembali ke daftar
    LaunchedEffect(listState, reservasi) {
        if (listState is UiState.Success && reservasi == null) onBack()
    }

    val actionError = (actionState as? UiState.Error)?.asText()
    LaunchedEffect(actionState) {
        if (actionError != null) {
            Toast.makeText(context, actionError, Toast.LENGTH_LONG).show()
        }
        if (actionState is UiState.Success || actionState is UiState.Error) {
            viewModel.resetAction()
        }
    }

    fun openForm() {
        viewModel.resetSave()
        viewModel.loadOptions()
        showForm = true
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DetailTopBar(
            title = stringResource(R.string.reservasi_detail_title),
            onBack = onBack,
            onEdit = {
                reservasi?.let {
                    val sudahSelesaiDanDibayar =
                        it.status == Constants.STATUS_SELESAI && it.metodePembayaran != null
                    if (sudahSelesaiDanDibayar || it.status == Constants.STATUS_DIBATALKAN) {
                        showWarn = true
                    } else {
                        openForm()
                    }
                }
            },
            onDelete = { if (reservasi != null) showDelete = true }
        )

        if (reservasi == null) {
            LoadingView()
        } else {
            val dibayar = reservasi.metodePembayaran != null
            val canPay = !dibayar && reservasi.status != Constants.STATUS_DIBATALKAN

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow(stringResource(R.string.label_pemilik), reservasi.namaPelanggan.orEmpty())
                        InfoRow(stringResource(R.string.menu_hewan), reservasi.namaHewan.orEmpty())
                        InfoRow(stringResource(R.string.label_layanan), reservasi.namaLayanan.orEmpty())
                        InfoRow(stringResource(R.string.label_tgl_masuk), reservasi.tglMasuk)
                        InfoRow(stringResource(R.string.label_tgl_keluar), reservasi.tglKeluar)
                        Spacer(Modifier.height(8.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = stringResource(R.string.label_status),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f)
                            )
                            StatusChip(status = reservasi.status)
                        }
                    }
                }

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = stringResource(
                                R.string.reservasi_total,
                                formatRupiah(reservasi.totalBiaya)
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = reservasi.metodePembayaran?.let {
                                stringResource(R.string.reservasi_dibayar, it)
                            } ?: stringResource(R.string.reservasi_belum_dibayar),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (dibayar) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.secondary
                            }
                        )
                        if (canPay) {
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { showPay = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Text(stringResource(R.string.button_pay))
                            }
                        }
                    }
                }
            }

            if (showPay) {
                PayDialog(
                    onConfirm = { metode ->
                        viewModel.pay(reservasi, metode)
                        showPay = false
                    },
                    onDismiss = { showPay = false }
                )
            }

            if (showWarn) {
                val pesan = if (reservasi.status == Constants.STATUS_SELESAI) {
                    R.string.reservasi_warn_selesai_dibayar
                } else {
                    R.string.reservasi_warn_dibatalkan
                }
                AlertDialog(
                    onDismissRequest = { showWarn = false },
                    title = { Text(stringResource(R.string.reservasi_warn_title)) },
                    text = { Text(stringResource(pesan)) },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                showWarn = false
                                openForm()
                            }
                        ) {
                            Text(stringResource(R.string.reservasi_warn_lanjut))
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showWarn = false }) {
                            Text(stringResource(R.string.button_cancel))
                        }
                    }
                )
            }

            if (showDelete) {
                ConfirmDialog(
                    title = stringResource(R.string.reservasi_delete_title),
                    message = stringResource(
                        R.string.reservasi_delete_message,
                        reservasi.namaHewan.orEmpty()
                    ),
                    onConfirm = {
                        viewModel.delete(reservasi.id)
                        showDelete = false
                    },
                    onDismiss = { showDelete = false }
                )
            }

            if (showForm) {
                ReservasiFormDialog(
                    initial = reservasi,
                    viewModel = viewModel,
                    onDismiss = { showForm = false }
                )
            }
        }
    }
}

@Composable
private fun PayDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var metode by rememberSaveable { mutableStateOf(Constants.METODE_PEMBAYARAN_LIST.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.reservasi_pay_title)) },
        text = {
            Column {
                Constants.METODE_PEMBAYARAN_LIST.forEach { option ->
                    PayOptionRow(
                        text = option,
                        selected = metode == option,
                        onClick = { metode = option }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(metode) }) {
                Text(stringResource(R.string.button_pay))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.button_cancel)) }
        }
    )
}

@Composable
private fun PayOptionRow(text: String, selected: Boolean, onClick: () -> Unit) {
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