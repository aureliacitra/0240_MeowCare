package com.example.meowcare

import android.content.Context
import com.example.meowcare.data.local.CatatanStorage
import com.example.meowcare.data.local.FotoStorage
import com.example.meowcare.data.local.TokenStore
import com.example.meowcare.data.remote.RetrofitClient
import com.example.meowcare.data.repository.AuthRepository
import com.example.meowcare.data.repository.CatatanRepository
import com.example.meowcare.data.repository.HewanRepository
import com.example.meowcare.data.repository.LayananRepository
import com.example.meowcare.data.repository.PelangganRepository
import com.example.meowcare.data.repository.ProfilRepository
import com.example.meowcare.data.repository.ReservasiRepository

class AppContainer(context: Context) {

    val tokenStore = TokenStore(context.applicationContext)
    val fotoStorage = FotoStorage(context.applicationContext)
    private val catatanStorage = CatatanStorage(context.applicationContext)

    private val api = RetrofitClient.create(tokenStore)

    val authRepository = AuthRepository(api, tokenStore)
    val layananRepository = LayananRepository(api)
    val pelangganRepository = PelangganRepository(api)
    val hewanRepository = HewanRepository(api)
    val reservasiRepository = ReservasiRepository(api)
    val profilRepository = ProfilRepository(api)
    val catatanRepository = CatatanRepository(catatanStorage)
}