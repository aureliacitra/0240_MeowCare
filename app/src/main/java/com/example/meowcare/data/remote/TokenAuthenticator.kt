package com.example.meowcare.data.remote

import com.example.meowcare.data.local.TokenStore
import com.example.meowcare.data.model.RefreshRequest
import com.example.meowcare.util.Constants
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

class TokenAuthenticator(
    private val tokenStore: TokenStore,
    private val authApi: ApiService
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        // Jangan coba refresh untuk endpoint auth itu sendiri, dan jangan ulang tanpa batas
        if (response.request.url.encodedPath.contains(Constants.AUTH_PATH_SEGMENT)) return null
        if (response.priorResponse != null) return null

        synchronized(this) {
            val failedToken = response.request.header(Constants.HEADER_AUTHORIZATION)
                ?.removePrefix("${Constants.AUTH_SCHEME} ")
            val currentToken = runBlocking { tokenStore.getAccessToken() }

            // Request lain sudah memperbarui token, tinggal pakai yang baru
            if (currentToken != null && currentToken != failedToken) {
                return buildRetry(response, currentToken)
            }

            val refreshToken = runBlocking { tokenStore.getRefreshToken() } ?: return null

            val result = try {
                runBlocking { authApi.refresh(RefreshRequest(refreshToken)) }
            } catch (e: IOException) {
                return null
            }

            val body = result.body()
            if (!result.isSuccessful || body == null) {
                runBlocking { tokenStore.clear() }
                return null
            }

            runBlocking { tokenStore.saveTokens(body.accessToken, body.refreshToken) }
            return buildRetry(response, body.accessToken)
        }
    }

    private fun buildRetry(response: Response, token: String): Request =
        response.request.newBuilder()
            .header(Constants.HEADER_AUTHORIZATION, "${Constants.AUTH_SCHEME} $token")
            .build()
}