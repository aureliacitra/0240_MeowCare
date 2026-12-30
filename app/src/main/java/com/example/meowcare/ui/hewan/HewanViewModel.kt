package com.example.meowcare.ui.hewan

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.local.FotoStorage
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.model.HewanRequest
import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.data.repository.CatatanRepository
import com.example.meowcare.data.repository.HewanRepository
import com.example.meowcare.data.repository.PelangganRepository
import com.example.meowcare.util.Constants
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(FlowPreview::class)
class HewanViewModel(
    private val repository: HewanRepository,
    private val pelangganRepository: PelangganRepository,
    private val fotoStorage: FotoStorage,
    private val catatanRepository: CatatanRepository
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _listState = MutableStateFlow<UiState<List<Hewan>>>(UiState.Loading)
    val listState: StateFlow<UiState<List<Hewan>>> = _listState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveState: StateFlow<UiState<Unit>> = _saveState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val deleteState: StateFlow<UiState<Unit>> = _deleteState.asStateFlow()

    private val _pelangganList = MutableStateFlow<List<Pelanggan>>(emptyList())
    val pelangganList: StateFlow<List<Pelanggan>> = _pelangganList.asStateFlow()

    init {
        viewModelScope.launch {
            _query.debounce(Constants.SEARCH_DEBOUNCE_MS).collectLatest { load(it) }
        }
        loadPelanggan()
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun refresh() {
        viewModelScope.launch { load(_query.value) }
    }

    // Dipanggil juga saat form dibuka, supaya pelanggan yang baru ditambah ikut muncul
    fun loadPelanggan() {
        viewModelScope.launch {
            pelangganRepository.getAll(null).onSuccess { _pelangganList.value = it }
        }
    }

    private suspend fun load(search: String) {
        if (_listState.value !is UiState.Success) {
            _listState.value = UiState.Loading
        }
        repository.getAll(search).fold(
            onSuccess = { _listState.value = UiState.Success(it) },
            onFailure = { _listState.value = it.toUiError() }
        )
    }

    suspend fun saveFoto(uri: Uri): String? = withContext(Dispatchers.IO) {
        fotoStorage.save(uri)
    }

    fun discardFoto(path: String?) {
        viewModelScope.launch(Dispatchers.IO) { fotoStorage.delete(path) }
    }

    fun save(
        id: Int?,
        pelangganId: Int?,
        nama: String,
        ras: String,
        umur: String,
        jenisKelamin: String,
        warna: String,
        kondisiKhusus: String,
        foto: String?,
        fotoLama: String?
    ) {
        if (pelangganId == null || nama.isBlank() || ras.isBlank() ||
            umur.isBlank() || jenisKelamin.isBlank() || warna.isBlank()
        ) {
            _saveState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        val umurInt = umur.trim().toIntOrNull()
        if (umurInt == null || umurInt < 0) {
            _saveState.value = UiState.Error(ErrorKind.INVALID_AGE)
            return
        }
        val request = HewanRequest(
            pelangganId = pelangganId,
            nama = nama.trim(),
            ras = ras.trim(),
            umur = umurInt,
            jenisKelamin = jenisKelamin,
            warna = warna.trim(),
            kondisiKhusus = kondisiKhusus.trim().ifBlank { null },
            foto = foto
        )
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            val result = if (id == null) {
                repository.create(request).map { }
            } else {
                repository.update(id, request).map { }
            }
            result.fold(
                onSuccess = {
                    if (fotoLama != null && fotoLama != foto) discardFoto(fotoLama)
                    _saveState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _saveState.value = it.toUiError() }
            )
        }
    }

    // REQ-HEW-04: hewan terhapus, file fotonya dan seluruh catatan perawatan lokalnya ikut dihapus
    fun delete(id: Int, foto: String?) {
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            repository.delete(id).fold(
                onSuccess = {
                    discardFoto(foto)
                    catatanRepository.deleteByHewan(id)
                    _deleteState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _deleteState.value = it.toUiError() }
            )
        }
    }

    fun resetSave() {
        _saveState.value = UiState.Idle
    }

    fun resetDelete() {
        _deleteState.value = UiState.Idle
    }
}