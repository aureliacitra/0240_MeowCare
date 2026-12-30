package com.example.meowcare.data.repository

import com.example.meowcare.data.model.Layanan
import com.example.meowcare.data.model.LayananRequest
import com.example.meowcare.data.remote.ApiService
import com.example.meowcare.data.remote.apiCall

class LayananRepository(private val api: ApiService) {

    suspend fun getAll(search: String?): Result<List<Layanan>> =
        apiCall { api.getLayanan(search?.takeIf { it.isNotBlank() }) }

    suspend fun create(request: LayananRequest): Result<Layanan> =
        apiCall { api.createLayanan(request) }

    suspend fun update(id: Int, request: LayananRequest): Result<Layanan> =
        apiCall { api.updateLayanan(id, request) }

    suspend fun delete(id: Int): Result<Unit> =
        apiCall { api.deleteLayanan(id) }.map { }
}