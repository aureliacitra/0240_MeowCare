package com.example.meowcare.data.model

import com.google.gson.annotations.SerializedName

data class Reservasi(
    val id: Int,
    @SerializedName("pelanggan_id") val pelangganId: Int,
    @SerializedName("hewan_id") val hewanId: Int,
    @SerializedName("layanan_id") val layananId: Int,
    @SerializedName("nama_pelanggan") val namaPelanggan: String?,
    @SerializedName("nama_hewan") val namaHewan: String?,
    @SerializedName("nama_layanan") val namaLayanan: String?,
    val harga: Int?,
    val satuan: String?,
    @SerializedName("tgl_masuk") val tglMasuk: String,
    @SerializedName("tgl_keluar") val tglKeluar: String,
    val status: String,
    @SerializedName("total_biaya") val totalBiaya: Int,
    @SerializedName("metode_pembayaran") val metodePembayaran: String?
)

data class ReservasiRequest(
    @SerializedName("pelanggan_id") val pelangganId: Int,
    @SerializedName("hewan_id") val hewanId: Int,
    @SerializedName("layanan_id") val layananId: Int,
    @SerializedName("tgl_masuk") val tglMasuk: String,
    @SerializedName("tgl_keluar") val tglKeluar: String,
    val status: String,
    @SerializedName("metode_pembayaran") val metodePembayaran: String?
)