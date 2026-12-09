package com.example.ternakku.util

import java.text.NumberFormat
import java.util.Locale

/** Format harga menjadi "Rp25.000.000". */
fun formatRupiah(value: Long): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("in", "ID"))
    formatter.maximumFractionDigits = 0
    return formatter.format(value)
}

/** Mengubah input "25000000" atau "25.000.000" menjadi Long, null jika tidak valid. */
fun parseHarga(input: String): Long? {
    val digits = input.filter { it.isDigit() }
    if (digits.isEmpty()) return null
    return digits.toLongOrNull()
}
