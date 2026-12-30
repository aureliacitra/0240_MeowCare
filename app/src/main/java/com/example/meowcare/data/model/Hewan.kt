package com.example.meowcare.data.model

import com.google.gson.annotations.SerializedName

data class Hewan(
    val id: Int,
    @SerializedName("pelanggan_id") val pelangganId: Int,
    @SerializedName("nama_pelanggan") val namaPelanggan: String?,
    val nama: String,
    val ras: String,
    val umur: Int,
    @SerializedName("jenis_kelamin") val jenisKelamin: String,
    val warna: String,
    @SerializedName("kondisi_khusus") val kondisiKhusus: String?,
    val foto: String?
)

data class HewanRequest(
    @SerializedName("pelanggan_id") val pelangganId: Int,
    val nama: String,
    val ras: String,
    val umur: Int,
    @SerializedName("jenis_kelamin") val jenisKelamin: String,
    val warna: String,
    @SerializedName("kondisi_khusus") val kondisiKhusus: String?,
    val foto: String?
)