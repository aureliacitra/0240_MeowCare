package com.example.meowcare.ui.auth

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meowcare.R
import com.example.meowcare.data.repository.AuthRepository
import com.example.meowcare.util.Constants
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState
import com.example.meowcare.util.toUiError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Pesan error per field (berisi id string resource), tampil di bawah field terkait. */
data class FieldErrors(
    val nama: Int? = null,
    val email: Int? = null,
    val password: Int? = null,
    val konfirmasi: Int? = null
) {
    val hasError: Boolean
        get() = nama != null || email != null || password != null || konfirmasi != null
}

internal fun validateEmail(email: String): Int? = when {
    email.isBlank() -> R.string.field_error_email_required
    !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> R.string.field_error_email_invalid
    else -> null
}

/** Mendeteksi penolakan server karena email sudah dipakai. */
internal fun isEmailTaken(error: UiState.Error?): Boolean {
    if (error == null) return false
    val byMessage = error.message?.contains("terdaftar", ignoreCase = true) == true
    val byKind = error.kind.name.let { it.contains("EMAIL") || it.contains("CONFLICT") }
    return byMessage || byKind
}

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {

    private val _loginState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val loginState: StateFlow<UiState<Unit>> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val registerState: StateFlow<UiState<Unit>> = _registerState.asStateFlow()

    private val _fieldErrors = MutableStateFlow(FieldErrors())
    val fieldErrors: StateFlow<FieldErrors> = _fieldErrors.asStateFlow()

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
        val errors = FieldErrors(
            nama = if (nama.isBlank()) R.string.field_error_nama_required else null,
            email = validateEmail(email),
            password = when {
                password.isBlank() -> R.string.field_error_password_required
                password.length < Constants.PASSWORD_MIN_LENGTH -> R.string.field_error_password_short
                else -> null
            },
            konfirmasi = when {
                konfirmasi.isBlank() -> R.string.field_error_konfirmasi_required
                password != konfirmasi -> R.string.field_error_password_mismatch
                else -> null
            }
        )
        _fieldErrors.value = errors
        if (errors.hasError) return

        viewModelScope.launch {
            _registerState.value = UiState.Loading
            repository.register(nama.trim(), email.trim(), password, konfirmasi).fold(
                onSuccess = { _registerState.value = UiState.Success(Unit) },
                onFailure = {
                    val error = it.toUiError() as? UiState.Error
                    if (isEmailTaken(error)) {
                        _fieldErrors.value = FieldErrors(email = R.string.field_error_email_taken)
                        _registerState.value = UiState.Idle
                    } else {
                        _registerState.value = it.toUiError()
                    }
                }
            )
        }
    }

    fun clearFieldErrors() {
        if (_fieldErrors.value.hasError) _fieldErrors.value = FieldErrors()
    }

    fun resetState() {
        _loginState.value = UiState.Idle
        _registerState.value = UiState.Idle
        _fieldErrors.value = FieldErrors()
    }

    fun logout() {
        viewModelScope.launch { repository.logout() }
    }
}