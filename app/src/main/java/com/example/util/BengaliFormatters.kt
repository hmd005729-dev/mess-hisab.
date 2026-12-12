package com.example.util

import java.util.Calendar
import kotlin.math.roundToLong

object BengaliFormatters {

    private val bengaliDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    val bengaliMonths = listOf(
        "জানুয়ারি",
        "ফেব্রুয়ারি",
        "মার্চ",
        "এপ্রিল",
        "মে",
        "জুন",
        "জুলাই",
        "আগস্ট",
        "সেপ্টেম্বর",
        "অক্টোবর",
        "নভেম্বর",
        "ডিসেম্বর"
    )

    val availableYears = listOf(2024, 2025, 2026, 2027, 2028)

    fun toBengaliDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(bengaliDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun toBengaliNumber(value: Int): String = toBengaliDigits(value.toString())

    fun toBengaliNumber(value: Long): String = toBengaliDigits(value.toString())

    fun toBengaliDayPadded(day: Int): String {
        val raw = if (day < 10) "0$day" else "$day"
        return toBengaliDigits(raw)
    }

    fun toEnglishDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val idx = bengaliDigits.indexOf(ch)
            if (idx >= 0) {
                sb.append(('0' + idx))
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun parsePositiveDouble(input: String): Double? {
        val normalized = toEnglishDigits(input).replace(",", "").trim()
        if (normalized.isEmpty()) return 0.0
        return normalized.toDoubleOrNull()?.takeIf { it >= 0.0 }
    }

    fun parseSignedDouble(input: String): Double? {
        val normalized = toEnglishDigits(input).replace(",", "").trim()
        if (normalized.isEmpty()) return 0.0
        return normalized.toDoubleOrNull()
    }

    fun formatTaka(amount: Double): String {
        val rounded = amount.roundToLong()
        val isWhole = kotlin.math.abs(amount - rounded.toDouble()) < 0.01
        val raw = if (isWhole) {
            formatWithIndianCommas(kotlin.math.abs(rounded))
        } else {
            val formatted = String.format(java.util.Locale.US, "%.2f", kotlin.math.abs(amount))
            val parts = formatted.split(".")
            "${formatWithIndianCommas(parts[0].toLong())}.${parts[1]}"
        }
        val sign = if (amount < -0.005) "-" else ""
        return "$sign৳ ${toBengaliDigits(raw)}"
    }

    fun formatEditableNumber(amount: Double): String {
        val rounded = amount.roundToLong()
        val raw = if (kotlin.math.abs(amount - rounded.toDouble()) < 0.01) {
            rounded.toString()
        } else {
            String.format(java.util.Locale.US, "%.2f", amount)
        }
        return toBengaliDigits(raw)
    }

    private fun formatWithIndianCommas(value: Long): String {
        val s = value.toString()
        if (s.length <= 3) return s
        val lastThree = s.takeLast(3)
        val remaining = s.dropLast(3)
        val grouped = remaining.reversed().chunked(2).joinToString(",").reversed()
        return "$grouped,$lastThree"
    }

    fun daysInMonth(year: Int, monthIndexZeroBased: Int): Int {
        val cal = Calendar.getInstance()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, monthIndexZeroBased)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun monthYearKey(year: Int, monthIndexZeroBased: Int): String {
        val monthOneBased = monthIndexZeroBased + 1
        return "$year-${monthOneBased.toString().padStart(2, '0')}"
    }

    /**
     * Transliterates Bengali text to lowercase Romanized Latin characters so that
     * English search queries (e.g. "sakib", "rafiq", "tanjim", "mehedi") match Bengali names seamlessly.
     */
    fun bengaliToPhoneticLatin(input: String): String {
        val map = mapOf(
            'অ' to "o", 'আ' to "a", 'ই' to "i", 'ঈ' to "i", 'উ' to "u", 'ঊ' to "u",
            'ঋ' to "ri", 'এ' to "e", 'ঐ' to "oi", 'ও' to "o", 'ঔ' to "ou",
            'া' to "a", 'ি' to "i", 'ী' to "i", 'ু' to "u", 'ূ' to "u",
            'ৃ' to "ri", 'ে' to "e", 'ৈ' to "oi", 'ো' to "o", 'ৌ' to "ou",
            'ক' to "k", 'খ' to "kh", 'গ' to "g", 'ঘ' to "gh", 'ঙ' to "ng",
            'চ' to "ch", 'ছ' to "ch", 'জ' to "j", 'ঝ' to "jh", 'ঞ' to "n",
            'ট' to "t", 'ঠ' to "th", 'ড' to "d", 'ঢ' to "dh", 'ণ' to "n",
            'ত' to "t", 'থ' to "th", 'দ' to "d", 'ধ' to "dh", 'ন' to "n",
            'প' to "p", 'ফ' to "f", 'ব' to "b", 'ভ' to "bh", 'ম' to "m",
            'য' to "j", 'র' to "r", 'ল' to "l", 'শ' to "s", 'ষ' to "s",
            'স' to "s", 'হ' to "h", 'ড়' to "r", 'ঢ়' to "r", 'য়' to "y",
            'ৎ' to "t", 'ং' to "ng", 'ঃ' to "h", 'ঁ' to "", '্' to ""
        )
        val sb = StringBuilder(input.length * 2)
        for (ch in input) {
            val mapped = map[ch]
            if (mapped != null) {
                sb.append(mapped)
            } else {
                val bnIdx = bengaliDigits.indexOf(ch)
                if (bnIdx >= 0) {
                    sb.append(('0' + bnIdx))
                } else {
                    sb.append(ch.lowercaseChar())
                }
            }
        }
        return sb.toString()
            .replace("md.", "md")
            .replace("ph", "f")
            .replace("sh", "s")
            .replace("q", "k")
            .replace("z", "j")
            .replace("v", "bh")
            .replace(Regex("\\s+"), " ")
            .trim()
    }

    fun matchesBilingualQuery(
        bengaliFields: List<String>,
        englishFields: List<String>,
        rawQuery: String
    ): Boolean {
        val q = rawQuery.trim()
        if (q.isEmpty()) return false

        val normalizedQueryDigits = toEnglishDigits(q).lowercase()
        val phoneticQuery = bengaliToPhoneticLatin(q)
            .replace("ph", "f")
            .replace("sh", "s")
            .replace("q", "k")
            .replace("z", "j")

        for (field in bengaliFields) {
            if (field.contains(q, ignoreCase = true)) return true
            if (toEnglishDigits(field).contains(normalizedQueryDigits, ignoreCase = true)) return true
            val phoneticField = bengaliToPhoneticLatin(field)
            if (phoneticQuery.isNotEmpty() && phoneticField.contains(phoneticQuery, ignoreCase = true)) {
                return true
            }
        }

        for (field in englishFields) {
            if (field.isNotBlank() && field.contains(q, ignoreCase = true)) return true
            if (phoneticQuery.isNotEmpty() &&
                bengaliToPhoneticLatin(field).contains(phoneticQuery, ignoreCase = true)
            ) {
                return true
            }
        }

        return false
    }

    fun normalizePhoneForChat(rawPhone: String): String? {
        val englishDigitsOnly = toEnglishDigits(rawPhone).filter { it.isDigit() }
        if (englishDigitsOnly.length < 6) return null
        return when {
            englishDigitsOnly.startsWith("00") && englishDigitsOnly.length > 8 ->
                englishDigitsOnly.drop(2)
            englishDigitsOnly.startsWith("01") && englishDigitsOnly.length == 11 ->
                "88$englishDigitsOnly"
            else -> englishDigitsOnly
        }
    }

    fun formatWhatsAppUrl(rawPhone: String): String? {
        val normalized = normalizePhoneForChat(rawPhone) ?: return null
        return "https://wa.me/$normalized"
    }

    fun formatMessengerUrl(rawMessengerId: String): String? {
        val trimmed = rawMessengerId.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith("http://", ignoreCase = true) ||
            trimmed.startsWith("https://", ignoreCase = true)
        ) {
            return trimmed
        }
        val cleaned = trimmed
            .removePrefix("m.me/")
            .removePrefix("www.m.me/")
            .removePrefix("facebook.com/")
            .removePrefix("www.facebook.com/")
            .removePrefix("fb.com/")
            .removePrefix("@")
            .trim('/')
            .trim()
        if (cleaned.isEmpty()) return null
        return "https://m.me/$cleaned"
    }

    fun maskPhoneNumber(rawPhone: String): String {
        val digitsOnly = rawPhone.filter { it.isDigit() || it in '০'..'৯' }
        val len = digitsOnly.length
        return when {
            len == 0 -> ""
            len >= 7 -> "${digitsOnly.take(3)}${"x".repeat(len - 5)}${digitsOnly.takeLast(2)}"
            len >= 5 -> "${digitsOnly.take(2)}${"x".repeat(len - 4)}${digitsOnly.takeLast(2)}"
            len >= 2 -> "${digitsOnly.take(1)}${"x".repeat(len - 1)}"
            else -> "x"
        }
    }
}
