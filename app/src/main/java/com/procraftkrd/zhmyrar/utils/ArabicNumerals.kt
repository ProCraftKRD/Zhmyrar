package com.procraftkrd.zhmyrar.utils

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object ArabicNumerals {
    private val westernToArabicMap = mapOf(
        '0' to '٠', '1' to '١', '2' to '٢', '3' to '٣', '4' to '٤',
        '5' to '٥', '6' to '٦', '7' to '٧', '8' to '٨', '9' to '٩'
    )

    private val easternArabicToWesternMap = mapOf(
        '٠' to '0', '١' to '1', '٢' to '2', '٣' to '3', '٤' to '4',
        '٥' to '5', '٦' to '6', '٧' to '7', '٨' to '8', '٩' to '9',
        '۰' to '0', '۱' to '1', '۲' to '2', '۳' to '3', '۴' to '4',
        '۵' to '5', '۶' to '6', '۷' to '7', '۸' to '8', '۹' to '9'
    )

    fun toArabicNums(input: Any?): String {
        if (input == null) return ""
        val str = input.toString()
        val builder = StringBuilder(str.length)
        for (ch in str) {
            builder.append(westernToArabicMap[ch] ?: ch)
        }
        return builder.toString()
    }

    fun localizeDigits(input: Any?, useEasternDigits: Boolean = true): String {
        if (input == null) return ""
        return if (useEasternDigits) toArabicNums(input) else fromArabicNums(input.toString())
    }

    fun fromArabicNums(input: String?): String {
        if (input.isNullOrBlank()) return ""
        val builder = StringBuilder(input.length)
        for (ch in input) {
            builder.append(easternArabicToWesternMap[ch] ?: ch)
        }
        return builder.toString()
    }

    /**
     * Converts eastern Arabic/Persian digits to Western digits and keeps only digits + at most one dot.
     */
    fun sanitizeDecimalInput(input: String): String {
        val western = fromArabicNums(input)
        val out = StringBuilder(western.length)
        var hasDot = false
        for (ch in western) {
            when {
                ch.isDigit() -> out.append(ch)
                (ch == '.' || ch == ',') && !hasDot -> {
                    out.append('.')
                    hasDot = true
                }
            }
        }
        return out.toString()
    }

    fun formatPlainDecimal(num: Double, blankIfZero: Boolean = true): String {
        if (num.isNaN() || num.isInfinite() || num <= 0.0) {
            return if (blankIfZero) "" else "0"
        }
        return if (num % 1.0 == 0.0) {
            num.toLong().toString()
        } else {
            DecimalFormat("0.####", DecimalFormatSymbols(Locale.US)).format(num)
        }
    }

    fun formatMoney(num: Double, useEasternDigits: Boolean = true): String {
        if (num.isNaN() || num.isInfinite() || num == 0.0) {
            return if (useEasternDigits) toArabicNums("0") else "0"
        }
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ','
        }
        val formatter = if (num % 1.0 == 0.0) {
            DecimalFormat("#,###", symbols)
        } else {
            DecimalFormat("#,###.##", symbols)
        }
        val formatted = formatter.format(num)
        return if (useEasternDigits) toArabicNums(formatted) else formatted
    }

    fun formatQuantity(
        kg: String,
        defaultIfEmpty: String = "١",
        useEasternDigits: Boolean = true
    ): String {
        if (kg.isBlank()) return if (useEasternDigits) defaultIfEmpty else fromArabicNums(defaultIfEmpty)
        val parsed = fromArabicNums(kg).toDoubleOrNull() ?: return localizeDigits(kg, useEasternDigits)
        return formatQuantity(parsed, useEasternDigits)
    }

    fun formatQuantity(kg: Double, useEasternDigits: Boolean = true): String {
        if (kg.isNaN() || kg.isInfinite()) {
            return if (useEasternDigits) toArabicNums("0") else "0"
        }
        val formatted = if (kg % 1.0 == 0.0) {
            kg.toLong().toString()
        } else {
            DecimalFormat("0.##", DecimalFormatSymbols(Locale.US)).format(kg)
        }
        return if (useEasternDigits) toArabicNums(formatted) else formatted
    }
}
