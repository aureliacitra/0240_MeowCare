package com.example.meowcare.util

object Constants {
    const val DATASTORE_NAME = "meowcare_prefs"
    const val PASSWORD_MIN_LENGTH = 8
    const val HEADER_AUTHORIZATION = "Authorization"
    const val AUTH_SCHEME = "Bearer"
    const val AUTH_PATH_SEGMENT = "/auth/"

    const val SATUAN_PER_HARI = "per hari"
    const val SATUAN_PER_SESI = "per sesi"
    val SATUAN_LIST = listOf(SATUAN_PER_HARI, SATUAN_PER_SESI)

    const val SEARCH_DEBOUNCE_MS = 300L

    const val LOCALE_LANGUAGE = "id"
    const val LOCALE_REGION = "ID"

    const val NO_HP_MIN_LENGTH = 10
    const val NO_HP_MAX_LENGTH = 15

    val JENIS_KELAMIN_LIST = listOf("Jantan", "Betina")

    const val FOTO_DIR = "foto_hewan"
    const val FOTO_EXTENSION = "jpg"

    const val STATUS_MENUNGGU = "Menunggu"
    const val STATUS_DITITIPKAN = "Dititipkan"
    const val STATUS_SELESAI = "Selesai"
    const val STATUS_DIBATALKAN = "Dibatalkan"
    val STATUS_LIST = listOf(STATUS_MENUNGGU, STATUS_DITITIPKAN, STATUS_SELESAI, STATUS_DIBATALKAN)
    const val STATUS_DEFAULT = STATUS_MENUNGGU

    val METODE_PEMBAYARAN_LIST = listOf("Tunai", "Transfer", "QRIS")

    const val MIN_HARI_MENGINAP = 1

    val JENIS_CATATAN_LIST = listOf("Makan", "Kesehatan", "Perilaku", "Lainnya")
    const val CATATAN_FILE_NAME = "catatan_perawatan.json"
    const val TEMP_SUFFIX = ".tmp"
}