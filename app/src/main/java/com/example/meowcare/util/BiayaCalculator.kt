package com.example.meowcare.util

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object BiayaCalculator {

    fun estimasi(harga: Int, satuan: String, tglMasuk: String?, tglKeluar: String?): Int? {
        if (satuan == Constants.SATUAN_PER_SESI) return harga
        if (tglMasuk == null || tglKeluar == null) return null
        val hari = ChronoUnit.DAYS.between(LocalDate.parse(tglMasuk), LocalDate.parse(tglKeluar)).toInt()
        return harga * maxOf(hari, Constants.MIN_HARI_MENGINAP)
    }
}