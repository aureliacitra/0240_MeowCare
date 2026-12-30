package com.example.meowcare.data.remote

import com.example.meowcare.BuildConfig
import com.example.meowcare.data.local.TokenStore
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private fun logging() = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private fun buildApi(client: OkHttpClient): ApiService =
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)

    fun create(tokenStore: TokenStore): ApiService {
        // Client polos khusus untuk refresh token, supaya tidak berputar ke authenticator
        val plainApi = buildApi(
            OkHttpClient.Builder().addInterceptor(logging()).build()
        )

        val client = OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(tokenStore))
            .authenticator(TokenAuthenticator(tokenStore, plainApi))
            .addInterceptor(logging())
            .build()

        return buildApi(client)
    }
}