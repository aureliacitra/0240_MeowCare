package com.example.meowcare.ui.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.model.Admin
import com.example.meowcare.data.repository.ProfilRepository
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfilViewModel(private val repository: ProfilRepository) : ViewModel() {

    private val _profilState = MutableStateFlow<UiState<Admin>>(UiState.Loading)
    val profilState: StateFlow<UiState<Admin>> = _profilState.asStateFlow()

    private val _saveState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val saveState: StateFlow<UiState<Unit>> = _saveState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _profilState.value = UiState.Loading
            repository.getProfil()
                .onSuccess { _profilState.value = UiState.Success(it) }
                .onFailure { _profilState.value = it.toUiError() }
        }
    }

    fun save(nama: String, email: String) {
        if (nama.isBlank() || email.isBlank()) {
            _saveState.value = UiState.Error(ErrorKind.EMPTY_FIELD, null)
            return
        }
        viewModelScope.launch {
            _saveState.value = UiState.Loading
            repository.updateProfil(nama.trim(), email.trim())
                .onSuccess {
                    _profilState.value = UiState.Success(it)
                    _saveState.value = UiState.Success(Unit)
                }
                .onFailure { _saveState.value = it.toUiError() }
        }
    }

    fun resetSave() {
        _saveState.value = UiState.Idle
    }
}