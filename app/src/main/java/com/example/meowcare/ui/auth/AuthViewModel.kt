package com.example.meowcare.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.data.repository.AuthRepository
import com.example.meowcare.util.Constants
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val registerState: StateFlow<UiState<Unit>> = _registerState.asStateFlow()

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _loginState.value = UiState.Error(ErrorKind.EMPTY_FIELD)
            return
        }
        viewModelScope.launch {
            _loginState.value = UiState.Loading
            repository.login(email.trim(), password).fold(
                onSuccess = { _loginState.value = UiState.Success(Unit) },
                onFailure = { _loginState.value = it.toUiError() }
            )
        }
    }

    fun register(nama: String, email: String, password: String, konfirmasi: String) {
        val error = when {
            nama.isBlank() || email.isBlank() || password.isBlank() || konfirmasi.isBlank() ->
                ErrorKind.EMPTY_FIELD
            password.length < Constants.PASSWORD_MIN_LENGTH -> ErrorKind.PASSWORD_TOO_SHORT
            password != konfirmasi -> ErrorKind.PASSWORD_MISMATCH
            else -> null
        }
        if (error != null) {
            _registerState.value = UiState.Error(error)
            return
        }
        viewModelScope.launch {
            _registerState.value = UiState.Loading
            repository.register(nama.trim(), email.trim(), password, konfirmasi).fold(
                onSuccess = { _registerState.value = UiState.Success(Unit) },
                onFailure = { _registerState.value = it.toUiError() }
            )
        }
    }

    fun resetState() {
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}