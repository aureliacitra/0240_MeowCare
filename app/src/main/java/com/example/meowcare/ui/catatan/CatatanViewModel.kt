package com.example.meowcare.ui.catatan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.local.CatatanReadResult
import com.example.meowcare.data.model.CatatanPerawatan
import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.repository.CatatanRepository
import com.example.meowcare.data.repository.HewanRepository
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

// hewanId = SEMUA_HEWAN berarti menampilkan catatan semua hewan (dibuka dari Beranda).
class CatatanViewModel(
    private val repository: CatatanRepository,
    private val hewanRepository: HewanRepository,
    private val hewanId: Int
) : ViewModel() {

    val semuaHewan: Boolean = hewanId == SEMUA_HEWAN

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _listState = MutableStateFlow<UiState<CatatanReadResult>>(UiState.Loading)
    val listState: StateFlow<UiState<CatatanReadResult>> = _listState.asStateFlow()

    private val _hewanList = MutableStateFlow<List<Hewan>>(emptyList())
    val hewanList: StateFlow<List<Hewan>> = _hewanList.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveState: StateFlow<UiState<Unit>> = _saveState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val deleteState: StateFlow<UiState<Unit>> = _deleteState.asStateFlow()

    init {
        loadHewan()
        viewModelScope.launch {
            _query.collectLatest { load(it) }
        }
    }

    private fun loadHewan() {
        viewModelScope.launch {
            hewanRepository.getAll(null).onSuccess { _hewanList.value = it }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun refresh() {
        viewModelScope.launch { load(_query.value) }
    }

    private suspend fun load(search: String) {
        val filter = if (semuaHewan) null else hewanId
        _listState.value = UiState.Success(repository.getByHewan(filter, search))
    }

    // pilihanHewanId dipakai saat semua hewan ditampilkan; kalau dibuka dari satu hewan,
    // hewan itu otomatis dipakai.
    fun save(
        id: String?,
        pilihanHewanId: Int?,
        tanggal: String?,
        jenis: String,
        judul: String,
        isi: String
    ) {
        val targetHewanId = if (semuaHewan) pilihanHewanId else hewanId
        if (targetHewanId == null || tanggal == null ||
            jenis.isBlank() || judul.isBlank() || isi.isBlank()
        ) {
            _saveState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        val catatan = CatatanPerawatan(
            id = id ?: UUID.randomUUID().toString(),
            hewanId = targetHewanId,
            tanggal = tanggal,
            jenisCatatan = jenis,
            judul = judul.trim(),
            isi = isi.trim()
        )
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            val result = if (id == null) repository.add(catatan) else repository.update(catatan)
            result.fold(
                onSuccess = {
                    _saveState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _saveState.value = it.toUiError() }
            )
        }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            _deleteState.value = UiState.Loading
            repository.delete(id).fold(
                onSuccess = {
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

    companion object {
        const val SEMUA_HEWAN = 0
    }
}