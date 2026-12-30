package com.example.meowcare.data.remote

import com.example.meowcare.data.model.ErrorResponse
import com.example.meowcare.util.ApiException
import com.example.meowcare.util.ErrorKind
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import retrofit2.Response
import java.io.IOException

private val gson = Gson()

suspend fun <T> apiCall(block: suspend () -> Response<T>): Result<T> {
    return try {
        val response = block()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Result.success(body)
        } else {
            Result.failure(
                ApiException(ErrorKind.SERVER, parseErrorMessage(response), response.code())
            )
        }
    } catch (e: IOException) {
        Result.failure(ApiException(ErrorKind.NETWORK))
    }
}

private fun parseErrorMessage(response: Response<*>): String? {
    val raw = response.errorBody()?.string() ?: return null
    return try {
        gson.fromJson(raw, ErrorResponse::class.java)?.message
    } catch (e: JsonSyntaxException) {
        null
    }
}