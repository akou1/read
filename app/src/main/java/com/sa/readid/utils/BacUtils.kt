// ملف جديد: utils/BacUtils.kt
package com.sa.readid.utils

import java.security.MessageDigest

// 🎯 توليد مفتاح BAC باستخدام SHA-1
fun generateBacKey(docNumber: String, birthDate: String, expiryDate: String): String {
    return try {
        val input = (docNumber.padEnd(9, '<') + birthDate + expiryDate)
            .toByteArray(Charsets.UTF_8)

        val sha1 = MessageDigest.getInstance("SHA-1").digest(input)
        val keyBytes = sha1.copyOfRange(0, 16)

        keyBytes.joinToString("") { "%02X".format(it) }
    } catch (e: Exception) {
        "❌ خطأ في توليد BAC"
    }
}

// 🎯 تنسيق التاريخ من صيغة YYMMDD إلى YYYY-MM-DD
fun formatDate(raw: String): String {
    return if (raw.length == 6) {
        val year2 = raw.substring(0, 2)
        val month = raw.substring(2, 4)
        val day = raw.substring(4, 6)

        val yearInt = year2.toInt()
        val fullYear = if (yearInt >= 50) "19$year2" else "20$year2"

        "$fullYear-$month-$day"
    } else {
        raw
    }
}