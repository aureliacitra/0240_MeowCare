package com.example.meowcare.ui.navigation

import android.net.Uri

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "beranda"
    const val LAYANAN = "layanan"
    const val PELANGGAN = "pelanggan"
    const val HEWAN = "hewan"
    const val RESERVASI = "reservasi"
    const val PROFIL = "profil"

    // Catatan semua hewan (dibuka dari Beranda)
    const val CATATAN_SEMUA = "catatan"

    // Catatan satu hewan (dibuka dari detail Hewan)
    const val ARG_HEWAN_ID = "hewanId"
    const val ARG_NAMA_HEWAN = "namaHewan"
    const val CATATAN = "catatan/{$ARG_HEWAN_ID}/{$ARG_NAMA_HEWAN}"

    const val HEWAN_DETAIL = "hewan/{$ARG_HEWAN_ID}"

    const val ARG_RESERVASI_ID = "reservasiId"
    const val RESERVASI_DETAIL = "reservasi/{$ARG_RESERVASI_ID}"

    fun catatan(hewanId: Int, namaHewan: String): String =
        "catatan/$hewanId/${Uri.encode(namaHewan)}"

    fun hewanDetail(hewanId: Int): String = "hewan/$hewanId"

    fun reservasiDetail(reservasiId: Int): String = "reservasi/$reservasiId"
}