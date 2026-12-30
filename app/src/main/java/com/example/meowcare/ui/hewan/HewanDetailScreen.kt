package com.example.meowcare.ui.hewan

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.meowcare.R
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.ui.auth.asText
import com.example.meowcare.ui.components.ConfirmDialog
import com.example.meowcare.ui.components.DetailTopBar
import com.example.meowcare.ui.components.InfoRow
import com.example.meowcare.ui.components.LoadingView
import com.example.meowcare.util.UiState
import java.io.File

@Composable
fun HewanDetailScreen(
    viewModel: HewanViewModel,
    hewanId: Int,
    onBack: () -> Unit,
    onOpenCatatan: (Hewan) -> Unit
) {
    val listState by viewModel.listState.collectAsState()
    val saveState by viewModel.saveState.collectAsState()
    val deleteState by viewModel.deleteState.collectAsState()
    val pelangganList by viewModel.pelangganList.collectAsState()
    val context = LocalContext.current

    var formOpen by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val hewan = (listState as? UiState.Success)?.data?.firstOrNull { it.id == hewanId }

    LaunchedEffect(saveState) {
        if (saveState is UiState.Success) {
            formOpen = false
            viewModel.resetSave()
        }
    }

    // Hapus berhasil: kembali ke daftar. Gagal (misalnya masih punya reservasi): tampilkan pesan.
    val deleteError = (deleteState as? UiState.Error)?.asText()
    LaunchedEffect(deleteState) {
        if (deleteError != null) {
            Toast.makeText(context, deleteError, Toast.LENGTH_LONG).show()
        }
        if (deleteState is UiState.Success) {
            viewModel.resetDelete()
            onBack()
        } else if (deleteState is UiState.Error) {
            viewModel.resetDelete()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        DetailTopBar(
            title = hewan?.nama.orEmpty(),
            onBack = onBack,
            onEdit = {
                viewModel.resetSave()
                viewModel.loadPelanggan()
                formOpen = true
            },
            onDelete = { confirmDelete = true }
        )

        if (hewan == null) {
            LoadingView()
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val shape = RoundedCornerShape(20.dp)
                if (hewan.foto != null) {
                    AsyncImage(
                        model = File(hewan.foto),
                        contentDescription = hewan.nama,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(160.dp)
                            .clip(shape)
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .clip(shape)
                            .background(MaterialTheme.colorScheme.secondaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = hewan.nama.take(1).uppercase(),
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        InfoRow(
                            label = stringResource(R.string.label_pemilik),
                            value = hewan.namaPelanggan.orEmpty()
                        )
                        InfoRow(label = stringResource(R.string.label_ras), value = hewan.ras)
                        InfoRow(
                            label = stringResource(R.string.label_jenis_kelamin),
                            value = hewan.jenisKelamin
                        )
                        InfoRow(
                            label = stringResource(R.string.label_umur),
                            value = stringResource(R.string.hewan_umur, hewan.umur)
                        )
                        InfoRow(label = stringResource(R.string.label_warna), value = hewan.warna)
                        hewan.kondisiKhusus?.let {
                            InfoRow(label = stringResource(R.string.label_kondisi), value = it)
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = { onOpenCatatan(hewan) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(stringResource(R.string.home_catatan))
                }
            }
        }
    }

    if (formOpen && hewan != null) {
        HewanFormDialog(
            initial = hewan,
            pelangganList = pelangganList,
            saveState = saveState,
            onPickFoto = viewModel::saveFoto,
            onDiscardFoto = viewModel::discardFoto,
            onSave = { pelangganId, nama, ras, umur, jenisKelamin, warna, kondisi, foto ->
                viewModel.save(
                    id = hewan.id,
                    pelangganId = pelangganId,
                    nama = nama,
                    ras = ras,
                    umur = umur,
                    jenisKelamin = jenisKelamin,
                    warna = warna,
                    kondisiKhusus = kondisi,
                    foto = foto,
                    fotoLama = hewan.foto
                )
            },
            onDismiss = {
                formOpen = false
                viewModel.resetSave()
            }
        )
    }

    if (confirmDelete && hewan != null) {
        ConfirmDialog(
            title = stringResource(R.string.hewan_delete_title),
            message = stringResource(R.string.hewan_delete_message, hewan.nama),
            onConfirm = {
                viewModel.delete(hewan.id, hewan.foto)
                confirmDelete = false
            },
            onDismiss = { confirmDelete = false }
        )
    }
}