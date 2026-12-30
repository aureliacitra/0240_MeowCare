package com.example.meowcare.ui.pelanggan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.data.model.PelangganRequest
import com.example.meowcare.data.repository.PelangganRepository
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
class PelangganViewModel(private val repository: PelangganRepository) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _listState = MutableStateFlow<UiState<List<Pelanggan>>>(UiState.Loading)
    val listState: StateFlow<UiState<List<Pelanggan>>> = _listState.asStateFlow()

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

    fun save(id: Int?, nama: String, noHp: String, alamat: String, catatan: String) {
        if (nama.isBlank() || noHp.isBlank() || alamat.isBlank()) {
            _saveState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        val phone = noHp.trim()
        val validPhone = phone.all(Char::isDigit) &&
                phone.length in Constants.NO_HP_MIN_LENGTH..Constants.NO_HP_MAX_LENGTH
        if (!validPhone) {
            _saveState.value = UiState.Error(ErrorKind.INVALID_PHONE)
            return
        }
        val request = PelangganRequest(
            nama = nama.trim(),
            noHp = phone,
            alamat = alamat.trim(),
            catatan = catatan.trim().ifBlank { null }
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