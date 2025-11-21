package com.sa.readid.data.models

data class DocumentData(
    // المعلومات الأساسية من MRZ
    val documentNumber: String,
    val birthDate: String,
    val expiryDate: String,
    val fullName: String = "",
    val nationality: String = "",
    val gender: String = "",
    val personalNumber: String = "",
    val documentType: String = "ID",

    // معلومات إضافية
    val issuingCountry: String = "",
    val issuingAuthority: String = "",
    val documentVersion: String = "",

    // حالة التحقق
    val isMrzValid: Boolean = false,
    val isNfcAuthenticated: Boolean = false,
    val isBacKeyGenerated: Boolean = false,

    // التواريخ
    val scanDate: Long = System.currentTimeMillis(),

    // بيانات BAC Key
    val bacKeyData: BacKeyData? = null
)

data class BacKeyData(
    val kEnc: String,        // مفتاح التشفير (16 bytes)
    val kMac: String,        // مفتاح المصادقة (16 bytes)
    val documentNumber: String,
    val birthDate: String,
    val expiryDate: String
) {
    // دالة للتحقق من صحة المفاتيح
    fun isValid(): Boolean {
        return kEnc.length == 16 && kMac.length == 16 &&
                documentNumber.isNotEmpty() &&
                birthDate.length == 6 &&
                expiryDate.length == 6
    }

    // دالة لعرض المفاتيح بشكل منسق
    fun getFormattedKeys(): String {
        return "K_ENC: $kEnc\nK_MAC: $kMac"
    }
}

// حالة المسح
enum class ScanState {
    IDLE, SCANNING, SUCCESS, ERROR
}

// أنواع الوثائق
enum class DocumentType(val code: String, val description: String) {
    ID("I", "بطاقة هوية"),
    PASSPORT("P", "جواز سفر"),
    VISA("V", "تأشيرة"),
    DRIVING_LICENSE("D", "رخصة قيادة"),
    UNKNOWN("", "غير معروف")
}

// نتيجة المسح
data class ScanResult(
    val documentData: DocumentData,
    val scanState: ScanState,
    val errorMessage: String? = null
) {
    val isSuccess: Boolean
        get() = scanState == ScanState.SUCCESS && documentData.isMrzValid
}

// بيانات MRZ الخام
data class RawMrzData(
    val lines: List<String>,
    val scanTimestamp: Long = System.currentTimeMillis()
) {
    val isValidFormat: Boolean
        get() = lines.size == 3 && lines.all { it.length == 30 }
}