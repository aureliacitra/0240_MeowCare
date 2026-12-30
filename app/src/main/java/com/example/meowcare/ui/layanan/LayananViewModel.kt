package com.example.meowcare.ui.layanan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.model.Layanan
import com.example.meowcare.data.model.LayananRequest
import com.example.meowcare.data.repository.LayananRepository
import com.example.meowcare.util.Constants
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class LayananViewModel(private val repository: LayananRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _listState = MutableStateFlow<UiState<List<Layanan>>>(UiState.Loading)
    val listState: StateFlow<UiState<List<Layanan>>> = _listState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveState: StateFlow<UiState<Unit>> = _saveState.asStateFlow()

    private val _deleteState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val deleteState: StateFlow<UiState<Unit>> = _deleteState.asStateFlow()

    init {
        viewModelScope.launch {
            _query.debounce(Constants.SEARCH_DEBOUNCE_MS).collectLatest { load(it) }
        }
    }

    fun onQueryChange(value: String) {
        _query.value = value
    }

    fun refresh() {
        viewModelScope.launch { load(_query.value) }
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

    fun save(id: Int?, nama: String, deskripsi: String, harga: String, satuan: String) {
        if (nama.isBlank() || harga.isBlank() || satuan.isBlank()) {
            _saveState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        val hargaInt = harga.trim().toIntOrNull()
        if (hargaInt == null || hargaInt <= 0) {
            _saveState.value = UiState.Error(ErrorKind.INVALID_PRICE)
            return
        }
        val request = LayananRequest(
            namaLayanan = nama.trim(),
            deskripsi = deskripsi.trim().ifBlank { null },
            harga = hargaInt,
            satuan = satuan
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
                    _saveState.value = UiState.Success(Unit)
                    refresh()
                },
                onFailure = { _saveState.value = it.toUiError() }
            )
        }
    }

    fun delete(id: Int) {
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
}