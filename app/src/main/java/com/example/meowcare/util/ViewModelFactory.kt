package com.example.meowcare.util

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.meowcare.AppContainer
import com.example.meowcare.ui.auth.AuthViewModel
import com.example.meowcare.ui.catatan.CatatanViewModel
import com.example.meowcare.ui.hewan.HewanViewModel
import com.example.meowcare.ui.layanan.LayananViewModel
import com.example.meowcare.ui.pelanggan.PelangganViewModel
import com.example.meowcare.ui.profil.ProfilViewModel
import com.example.meowcare.ui.reservasi.ReservasiViewModel

class ViewModelFactory(private val container: AppContainer) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) ->
            AuthViewModel(container.authRepository) as T
        modelClass.isAssignableFrom(LayananViewModel::class.java) ->
            LayananViewModel(container.layananRepository) as T
        modelClass.isAssignableFrom(PelangganViewModel::class.java) ->
            PelangganViewModel(container.pelangganRepository) as T
        modelClass.isAssignableFrom(HewanViewModel::class.java) ->
            HewanViewModel(
                container.hewanRepository,
                container.pelangganRepository,
                container.fotoStorage,
                container.catatanRepository
            ) as T
        modelClass.isAssignableFrom(ReservasiViewModel::class.java) ->
            ReservasiViewModel(
                container.reservasiRepository,
                container.pelangganRepository,
                container.hewanRepository,
                container.layananRepository
            ) as T
        modelClass.isAssignableFrom(ProfilViewModel::class.java) ->
            ProfilViewModel(container.profilRepository) as T
        else -> error("ViewModel tidak dikenal: ${modelClass.name}")
    }

    // Catatan perawatan: hewanId = SEMUA_HEWAN untuk semua hewan, selain itu satu hewan
    fun forCatatan(hewanId: Int): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            CatatanViewModel(
                container.catatanRepository,
                container.hewanRepository,
                hewanId
            ) as T
    }
}