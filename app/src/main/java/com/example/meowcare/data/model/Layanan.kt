package com.example.meowcare.data.model

import com.google.gson.annotations.SerializedName

data class Layanan(
    val id: Int,
    @SerializedName("nama_layanan") val namaLayanan: String,
    val deskripsi: String?,
    val harga: Int,
    val satuan: String
)

data class LayananRequest(
    @SerializedName("nama_layanan") val namaLayanan: String,
    val deskripsi: String?,
    val harga: Int,
    val satuan: String
)