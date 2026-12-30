package com.example.meowcare.data.repository

import com.example.meowcare.data.model.Hewan
import com.example.meowcare.data.model.HewanRequest
import com.example.meowcare.data.remote.ApiService
import com.example.meowcare.data.remote.apiCall

class HewanRepository(private val api: ApiService) {

    suspend fun getAll(search: String?): Result<List<Hewan>> =
        apiCall { api.getHewan(search?.takeIf { it.isNotBlank() }) }

    suspend fun create(request: HewanRequest): Result<Hewan> =
        apiCall { api.createHewan(request) }

    suspend fun update(id: Int, request: HewanRequest): Result<Hewan> =
        apiCall { api.updateHewan(id, request) }

    suspend fun delete(id: Int): Result<Unit> =
        apiCall { api.deleteHewan(id) }.map { }
}