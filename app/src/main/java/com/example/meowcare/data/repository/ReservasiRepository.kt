package com.example.meowcare.data.repository

import com.example.meowcare.data.model.Reservasi
import com.example.meowcare.data.model.ReservasiRequest
import com.example.meowcare.data.remote.ApiService
import com.example.meowcare.data.remote.apiCall

class ReservasiRepository(private val api: ApiService) {

    suspend fun getAll(search: String?): Result<List<Reservasi>> =
        apiCall { api.getReservasi(search?.takeIf { it.isNotBlank() }) }

    suspend fun create(request: ReservasiRequest): Result<Reservasi> =
        apiCall { api.createReservasi(request) }

    suspend fun update(id: Int, request: ReservasiRequest): Result<Reservasi> =
        apiCall { api.updateReservasi(id, request) }

    suspend fun delete(id: Int): Result<Unit> =
        apiCall { api.deleteReservasi(id) }.map { }
}