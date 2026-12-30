package com.example.meowcare.data.repository

import com.example.meowcare.data.model.Admin
import com.example.meowcare.data.model.ProfilRequest
import com.example.meowcare.data.remote.ApiService
import com.example.meowcare.data.remote.apiCall

class ProfilRepository(private val api: ApiService) {

    suspend fun getProfil(): Result<Admin> = apiCall { api.getProfil() }

    suspend fun updateProfil(nama: String, email: String): Result<Admin> =
        apiCall { api.updateProfil(ProfilRequest(nama, email)) }
}