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
        val normalized = toEnglishDigits(input).trim()
        if (normalized.isEmpty()) return 0.0
        return normalized.toDoubleOrNull()?.takeIf { it >= 0.0 }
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
}
