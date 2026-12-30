package com.example.meowcare.data.repository

import com.example.meowcare.data.model.Pelanggan
import com.example.meowcare.data.model.PelangganRequest
import com.example.meowcare.data.remote.ApiService
import com.example.meowcare.data.remote.apiCall

class PelangganRepository(private val api: ApiService) {

    suspend fun getAll(search: String?): Result<List<Pelanggan>> =
        apiCall { api.getPelanggan(search?.takeIf { it.isNotBlank() }) }

    suspend fun create(request: PelangganRequest): Result<Pelanggan> =
        apiCall { api.createPelanggan(request) }

    suspend fun update(id: Int, request: PelangganRequest): Result<Pelanggan> =
        apiCall { api.updatePelanggan(id, request) }

    suspend fun delete(id: Int): Result<Unit> =
        apiCall { api.deletePelanggan(id) }.map { }
}