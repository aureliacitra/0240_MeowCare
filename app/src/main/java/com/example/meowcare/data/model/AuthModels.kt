package com.example.meowcare.data.model

import com.google.gson.annotations.SerializedName

data class RegisterRequest(
    val nama: String,
    val email: String,
    val password: String,
    @SerializedName("konfirmasi_password") val konfirmasiPassword: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class RefreshRequest(
    @SerializedName("refresh_token") val refreshToken: String
)

data class Admin(
    val id: Int,
    val nama: String,
    val email: String
)

data class LoginResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String,
    val admin: Admin
)

data class TokenResponse(
    @SerializedName("access_token") val accessToken: String,
    @SerializedName("refresh_token") val refreshToken: String
)

data class MessageResponse(
    val message: String?
)

data class ErrorResponse(
    val message: String?
)