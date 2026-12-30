package com.example.meowcare.ui.profil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.R
import com.example.meowcare.data.model.Admin
import com.example.meowcare.data.repository.ProfilRepository
import com.example.meowcare.ui.auth.FieldErrors
import com.example.meowcare.ui.auth.isEmailTaken
import com.example.meowcare.ui.auth.validateEmail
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

    private val _fieldErrors = MutableStateFlow(FieldErrors())
    val fieldErrors: StateFlow<FieldErrors> = _fieldErrors.asStateFlow()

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
        val errors = FieldErrors(
            nama = if (nama.isBlank()) R.string.field_error_nama_required else null,
            email = validateEmail(email)
        )
        _fieldErrors.value = errors
        if (errors.hasError) return

        viewModelScope.launch {
            _saveState.value = UiState.Loading
            repository.updateProfil(nama.trim(), email.trim())
                .onSuccess {
                    _profilState.value = UiState.Success(it)
                    _saveState.value = UiState.Success(Unit)
                }
                .onFailure {
                    val error = it.toUiError() as? UiState.Error
                    if (isEmailTaken(error)) {
                        _fieldErrors.value = FieldErrors(email = R.string.field_error_email_taken)
                        _saveState.value = UiState.Idle
                    } else {
                        _saveState.value = it.toUiError()
                    }
                }
        }
    }

    fun clearFieldErrors() {
        if (_fieldErrors.value.hasError) _fieldErrors.value = FieldErrors()
    }

    fun resetSave() {
        _saveState.value = UiState.Idle
    }
}