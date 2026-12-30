package com.example.meowcare.data.model

import com.google.gson.annotations.SerializedName

data class Pelanggan(
    val id: Int,
    val nama: String,
    @SerializedName("no_hp") val noHp: String,
    val alamat: String,
    val catatan: String?
)

data class PelangganRequest(
    val nama: String,
    @SerializedName("no_hp") val noHp: String,
    val alamat: String,
    val catatan: String?
)