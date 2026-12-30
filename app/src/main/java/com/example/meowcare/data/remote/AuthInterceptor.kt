package com.example.meowcare.data.remote

import com.example.meowcare.data.local.TokenStore
import com.example.meowcare.util.Constants
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(private val tokenStore: TokenStore) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = runBlocking { tokenStore.getAccessToken() }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                header(Constants.HEADER_AUTHORIZATION, "${Constants.AUTH_SCHEME} $token")
            }
        }.build()
        return chain.proceed(request)
    }
}