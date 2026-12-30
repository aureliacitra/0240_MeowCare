package com.example.meowcare.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.meowcare.R
import com.example.meowcare.util.Constants
import com.example.meowcare.util.ErrorKind
import com.example.meowcare.util.UiState

@Composable
internal fun UiState.Error.asText(): String = when (kind) {
    ErrorKind.SERVER -> message ?: stringResource(R.string.error_unknown)
    ErrorKind.NETWORK -> stringResource(R.string.error_network)
    ErrorKind.EMPTY_FIELD -> stringResource(R.string.error_empty_field)
    ErrorKind.PASSWORD_TOO_SHORT ->
        stringResource(R.string.error_password_too_short, Constants.PASSWORD_MIN_LENGTH)
    ErrorKind.PASSWORD_MISMATCH -> stringResource(R.string.error_password_mismatch)
    ErrorKind.UNKNOWN -> stringResource(R.string.error_unknown)
    ErrorKind.INVALID_PRICE -> stringResource(R.string.error_invalid_price)
    ErrorKind.INVALID_PHONE ->
        stringResource(
            R.string.error_invalid_phone,
            Constants.NO_HP_MIN_LENGTH,
            Constants.NO_HP_MAX_LENGTH
        )
    ErrorKind.INVALID_AGE -> stringResource(R.string.error_invalid_age)
    ErrorKind.INVALID_DATE_RANGE -> stringResource(R.string.error_invalid_date_range)
    ErrorKind.STORAGE -> stringResource(R.string.error_storage)
}