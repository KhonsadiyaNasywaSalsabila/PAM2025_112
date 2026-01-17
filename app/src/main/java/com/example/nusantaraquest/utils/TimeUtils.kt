package com.example.nusantaraquest.utils

import java.util.Calendar

object TimeUtils {

    // Cek apakah waktu sekarang antara 18.00 - 23.00
    fun isKalaMalamTime(): Boolean {
        val calendar = Calendar.getInstance()
        val hour = calendar.get(Calendar.HOUR_OF_DAY) // Format 24 Jam

        // Rentang jam 18 (6 sore) sampai 22 (10:59 malam).
        // Jam 23.00 tepat biasanya sudah cut-off (batas akhir)
        return hour in 18..22
    }

    // Cek apakah kategori ini dibatasi waktu
    fun isMysteryCategory(category: String): Boolean {
        return category.equals("MYSTERY", ignoreCase = true)
    }
}