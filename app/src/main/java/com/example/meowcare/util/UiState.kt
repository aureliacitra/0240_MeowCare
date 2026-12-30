package com.example.meowcare.util

enum class ErrorKind {
    SERVER,
    NETWORK,
    UNKNOWN,
    EMPTY_FIELD,
    PASSWORD_TOO_SHORT,
    PASSWORD_MISMATCH,
    INVALID_PRICE,
    INVALID_PHONE,
    INVALID_AGE,
    INVALID_DATE_RANGE,
    STORAGE
}

class ApiException(
    val kind: ErrorKind,
    message: String? = null,
    val code: Int? = null
) : Exception(message)

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val kind: ErrorKind, val message: String? = null) : UiState<Nothing>
}

fun Throwable.toUiError(): UiState.Error =
    if (this is ApiException) {
        UiState.Error(kind, message)
    } else {
        UiState.Error(ErrorKind.UNKNOWN, message)
    }