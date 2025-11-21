package com.sa.readid.core.mrz

import com.sa.readid.data.models.DocumentData

class MrzParser {

    fun parseMRZ(lines: List<String>): DocumentData {
        require(lines.isNotEmpty()) { "يجب أن يحتوي MRZ على أسطر" }

        // 🎯 تنظيف وتحسين البيانات المكتشفة
        val cleanedLines = lines.map { cleanMrzLine(it) }

        return when (cleanedLines.size) {
            3 -> parseTD1(cleanedLines) // بطاقة هوية 3 أسطر
            2 -> parseTD2(cleanedLines) // جواز سفر 2 سطر
            else -> throw IllegalArgumentException("تنسيق MRZ غير مدعوم: ${cleanedLines.size} أسطر")
        }
    }

    private fun cleanMrzLine(line: String): String {
        return line
            .uppercase()
            .replace('O', '0')  // استبدال O بـ 0
            .replace('I', '1')  // استبدال I بـ 1
            .replace(' ', '<')  // استبدال المسافات بـ <
            .replace(Regex("[^A-Z0-9<]"), "") // إزالة الأحرف غير المرغوبة
            .padEnd(30, '<')    // إكمال إلى 30 حرف إذا كان ناقصاً
            .take(44)           // أخذ أول 44 حرف كحد أقصى
    }

    private fun parseTD1(lines: List<String>): DocumentData {
        val line1 = lines[0]
        val line2 = lines[1]
        val line3 = lines[2]

        // 🎯 التحليل المفصل للسطر الأول
        val documentType = line1.substring(0, 2)        // ID, P, etc.
        val countryCode = line1.substring(2, 5)         // DZA (الجزائر)
        val documentNumber = extractField(line1.substring(5, 14)) // 1106355757

        // 🎯 التحليل المفصل للسطر الثاني
        val birthDate = line2.substring(0, 6)           // YYMMDD
        val gender = when (line2.substring(6, 7)) {
            "M" -> "ذكر"
            "F" -> "أنثى"
            else -> "غير محدد"
        }
        val expiryDate = line2.substring(8, 14)         // YYMMDD
        val nationality = line2.substring(15, 18)       // DZA

        // 🎯 التحليل المفصل للسطر الثالث - الاسم
        val fullName = parseName(line3)

        return DocumentData(
            documentNumber = documentNumber,
            birthDate = formatDate(birthDate),
            expiryDate = formatDate(expiryDate),
            fullName = fullName,
            nationality = nationality,
            gender = gender,
            documentType = documentType,
            issuingCountry = countryCode,
            isMrzValid = true
        )
    }

    private fun parseTD2(lines: List<String>): DocumentData {
        val line1 = lines[0]
        val line2 = lines[1]

        // 🎯 للسطر الأول في TD2
        val documentType = line1.substring(0, 2)
        val countryCode = line1.substring(2, 5)
        val nameLine = line1.substring(5)

        // 🎯 للسطر الثاني في TD2
        val documentNumber = extractField(line2.substring(0, 9))
        val nationality = line2.substring(10, 13)
        val birthDate = line2.substring(13, 19)
        val gender = when (line2.substring(20, 21)) {
            "M" -> "ذكر"
            "F" -> "أنثى"
            else -> "غير محدد"
        }
        val expiryDate = line2.substring(21, 27)

        val fullName = parseName(nameLine)

        return DocumentData(
            documentNumber = documentNumber,
            birthDate = formatDate(birthDate),
            expiryDate = formatDate(expiryDate),
            fullName = fullName,
            nationality = nationality,
            gender = gender,
            documentType = documentType,
            issuingCountry = countryCode,
            isMrzValid = true
        )
    }

    private fun extractField(rawField: String): String {
        return rawField.replace("<", "").trim()
    }

    private fun parseName(nameLine: String): String {
        return nameLine.split("<<")
            .filter { it.isNotBlank() }
            .joinToString(" ") { part ->
                part.split("<")
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
            }
            .trim()
    }

    private fun formatDate(mrzDate: String): String {
        if (mrzDate.length != 6) return mrzDate

        val year = mrzDate.substring(0, 2)
        val month = mrzDate.substring(2, 4)
        val day = mrzDate.substring(4, 6)

        val century = if (year.toIntOrNull() ?: 0 <= 50) "20" else "19"

        return "$century$year-$month-$day"
    }

    // 🎯 دالة مساعدة للتحقق من صحة MRZ
    fun validateMrzFormat(lines: List<String>): Boolean {
        return lines.size in 2..3 && lines.all { it.length in 20..44 }
    }
}