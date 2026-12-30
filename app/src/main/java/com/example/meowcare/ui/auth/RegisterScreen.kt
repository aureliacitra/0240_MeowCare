package com.example.meowcare.ui.auth

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.meowcare.R
import com.example.meowcare.util.Constants
import com.example.meowcare.util.UiState

/** Teks pesan error kecil berwarna merah, dipakai di bawah field. */
@Composable
internal fun FieldError(res: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(res, Constants.PASSWORD_MIN_LENGTH),
        color = MaterialTheme.colorScheme.error,
        style = MaterialTheme.typography.bodySmall,
        modifier = modifier
    )
}

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    val state by viewModel.registerState.collectAsState()
    val errors by viewModel.fieldErrors.collectAsState()
    val context = LocalContext.current
    var nama by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var konfirmasi by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.resetState() }

    LaunchedEffect(state) {
        if (state is UiState.Success) {
            Toast.makeText(context, context.getString(R.string.register_success), Toast.LENGTH_SHORT).show()
            onRegisterSuccess()
            viewModel.resetState()
        }
    }

    val isLoading = state is UiState.Loading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.register_title),
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = nama,
            onValueChange = {
                nama = it
                viewModel.clearFieldErrors()
            },
            label = { Text(stringResource(R.string.label_nama)) },
            singleLine = true,
            isError = errors.nama != null,
            supportingText = errors.nama?.let { res -> { FieldError(res) } },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                viewModel.clearFieldErrors()
            },
            label = { Text(stringResource(R.string.label_email)) },
            singleLine = true,
            isError = errors.email != null,
            supportingText = errors.email?.let { res -> { FieldError(res) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(12.dp))

        PasswordField(
            value = password,
            onValueChange = {
                password = it
                viewModel.clearFieldErrors()
            },
            label = stringResource(R.string.label_password)
        )
        errors.password?.let { FieldError(it, Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp)) }
        Spacer(Modifier.height(12.dp))

        PasswordField(
            value = konfirmasi,
            onValueChange = {
                konfirmasi = it
                viewModel.clearFieldErrors()
            },
            label = stringResource(R.string.label_konfirmasi_password)
        )
        errors.konfirmasi?.let { FieldError(it, Modifier.fillMaxWidth().padding(start = 16.dp, top = 4.dp)) }

        (state as? UiState.Error)?.let {
            Spacer(Modifier.height(12.dp))
            Text(
                text = it.asText(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        Spacer(Modifier.height(20.dp))
        Button(
            onClick = { viewModel.register(nama, email, password, konfirmasi) },
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text(stringResource(R.string.button_register))
            }
        }

        TextButton(onClick = onNavigateToLogin) {
            Text(stringResource(R.string.link_to_login))
        }
    }
}