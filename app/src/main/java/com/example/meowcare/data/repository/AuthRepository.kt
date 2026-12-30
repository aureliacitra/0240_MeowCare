package com.example.meowcare.data.repository

import com.example.meowcare.data.local.TokenStore
import com.example.meowcare.data.model.LoginRequest
import com.example.meowcare.data.model.RefreshRequest
import com.example.meowcare.data.model.RegisterRequest
import com.example.meowcare.data.remote.ApiService
import com.example.meowcare.data.remote.apiCall
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    val isLoggedIn: Flow<Boolean> = tokenStore.accessToken.map { !it.isNullOrBlank() }
    val adminNama: Flow<String?> = tokenStore.adminNama
    val adminEmail: Flow<String?> = tokenStore.adminEmail

    suspend fun login(email: String, password: String): Result<Unit> =
        apiCall { api.login(LoginRequest(email, password)) }
            .map { res ->
                tokenStore.saveSession(
                    accessToken = res.accessToken,
                    refreshToken = res.refreshToken,
                    nama = res.admin.nama,
                    email = res.admin.email
                )
            }

    suspend fun register(
        nama: String,
        email: String,
        password: String,
        konfirmasiPassword: String
    ): Result<Unit> =
        apiCall { api.register(RegisterRequest(nama, email, password, konfirmasiPassword)) }
            .map { }

    suspend fun logout() {
        val refreshToken = tokenStore.getRefreshToken()
        if (refreshToken != null) {
            apiCall { api.logout(RefreshRequest(refreshToken)) }
        }
        tokenStore.clear()
    }
}