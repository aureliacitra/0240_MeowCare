package com.example.meowcare.util

import java.text.NumberFormat
import java.util.Locale

fun formatRupiah(value: Int): String {
    val locale = Locale.Builder()
        .setLanguage(Constants.LOCALE_LANGUAGE)
        .setRegion(Constants.LOCALE_REGION)
        .build()
    return NumberFormat.getCurrencyInstance(locale)
        .apply { maximumFractionDigits = 0 }
        .format(value)
}