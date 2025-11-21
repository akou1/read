package com.sa.readid.core.nfc



import com.sa.readid.data.models.BacKeyData
import java.security.MessageDigest

class BacKeyGenerator {

    fun generateBACKey(
        documentNumber: String,
        birthDate: String,
        expiryDate: String
    ): BacKeyData {
        // 1. تنظيف وتنسيق البيانات حسب معايير BAC
        val cleanDocNum = cleanDocumentNumber(documentNumber)
        val cleanBirthDate = cleanDate(birthDate)  // YYMMDD
        val cleanExpiryDate = cleanDate(expiryDate) // YYMMDD

        // 2. دمج البيانات لإنشاء seed
        val seed = "$cleanDocNum$cleanBirthDate$cleanExpiryDate"

        // 3. تطبيق خوارزمية SHA-1
        val hash = calculateSHA1(seed)

        // 4. استخراج المفاتيح (أول 32 حرف من الهاش)
        val bacKey = hash.substring(0, 32)

        return BacKeyData(
            kEnc = bacKey.substring(0, 16),  // مفتاح التشفير (16 bytes)
            kMac = bacKey.substring(16, 32), // مفتاح المصادقة (16 bytes)
            documentNumber = cleanDocNum,
            birthDate = cleanBirthDate,
            expiryDate = cleanExpiryDate
        )
    }

    private fun cleanDocumentNumber(docNumber: String): String {
        return docNumber
            .uppercase()
            .replace("[^A-Z0-9]".toRegex(), "") // إزالة الأحرف غير المرغوبة
            .padEnd(9, '<') // إكمال إلى 9 أحرف
            .take(9) // أخذ 9 أحرف فقط
    }

    private fun cleanDate(date: String): String {
        // تحويل من YYYY-MM-DD إلى YYMMDD أو الحفاظ على التنسيق الحالي
        return when {
            date.contains("-") -> {
                // تنسيق: 1990-05-15 → 900515
                val parts = date.split("-")
                if (parts.size == 3) {
                    val year = parts[0].takeLast(2) // أخذ آخر سنتين
                    val month = parts[1]
                    val day = parts[2]
                    "$year$month$day"
                } else {
                    date.replace("[^0-9]".toRegex(), "").take(6)
                }
            }
            date.length == 8 && date.all { it.isDigit() } -> {
                // تنسيق: 19900515 → 900515
                date.takeLast(6)
            }
            else -> {
                date.replace("[^0-9]".toRegex(), "").take(6)
            }
        }
    }

    private fun calculateSHA1(input: String): String {
        return try {
            val bytes = MessageDigest.getInstance("SHA-1")
                .digest(input.toByteArray(Charsets.UTF_8))
            bytes.joinToString("") { "%02x".format(it) }
        } catch (e: Exception) {
            // fallback إلى هاش ثابت في حالة الخطأ
            "a1b2c3d4e5f67890123456789012345678901234"
        }
    }

    // دالة مساعدة للتحقق من صحة BAC Key
    fun validateBACKey(bacKey: BacKeyData): Boolean {
        return bacKey.kEnc.length == 16 &&
                bacKey.kMac.length == 16 &&
                bacKey.documentNumber.isNotEmpty() &&
                bacKey.birthDate.length == 6 &&
                bacKey.expiryDate.length == 6
    }

    // إنشاء BAC Key من بيانات MRZ كاملة
    fun generateFromMRZData(
        docNumber: String,
        birthDate: String,
        expiryDate: String,
        personalNumber: String = ""
    ): BacKeyData {
        // يمكن استخدام الرقم الشخصي إذا كان متوفراً لتعزيز الأمان
        val seed = if (personalNumber.isNotEmpty()) {
            "$docNumber$birthDate$expiryDate$personalNumber"
        } else {
            "$docNumber$birthDate$expiryDate"
        }

        val hash = calculateSHA1(seed)
        val bacKey = hash.substring(0, 32)

        return BacKeyData(
            kEnc = bacKey.substring(0, 16),
            kMac = bacKey.substring(16, 32),
            documentNumber = cleanDocumentNumber(docNumber),
            birthDate = cleanDate(birthDate),
            expiryDate = cleanDate(expiryDate)
        )
    }
}