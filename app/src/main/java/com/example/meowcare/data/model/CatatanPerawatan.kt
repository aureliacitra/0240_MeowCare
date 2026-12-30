package com.example.meowcare.data.model

import com.google.gson.annotations.SerializedName

data class CatatanPerawatan(
    val id: String,
    @SerializedName("hewan_id") val hewanId: Int,
    val tanggal: String,
    @SerializedName("jenis_catatan") val jenisCatatan: String,
    val judul: String,
    val isi: String
)