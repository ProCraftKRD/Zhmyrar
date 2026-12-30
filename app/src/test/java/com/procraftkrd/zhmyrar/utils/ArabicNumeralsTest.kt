package com.procraftkrd.zhmyrar.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class ArabicNumeralsTest {

    @Test
    fun `toArabicNums converts western digits to eastern arabic`() {
        assertEquals("١٢٣٤٥٦٧٨٩٠", ArabicNumerals.toArabicNums("1234567890"))
        assertEquals("#١٠٠١", ArabicNumerals.toArabicNums("#1001"))
    }

    @Test
    fun `toArabicNums handles null safely`() {
        assertEquals("", ArabicNumerals.toArabicNums(null))
    }

    @Test
    fun `fromArabicNums converts eastern arabic and persian digits`() {
        assertEquals("12345", ArabicNumerals.fromArabicNums("١٢٣٤٥"))
        assertEquals("45678", ArabicNumerals.fromArabicNums("۴۵۶۷۸"))
    }

    @Test
    fun `sanitizeDecimalInput strips letters and extra decimal points`() {
        assertEquals("1250.59", ArabicNumerals.sanitizeDecimalInput("١٢٥٠.٥abc.9"))
        assertEquals("100.25", ArabicNumerals.sanitizeDecimalInput("100,25"))
        assertEquals("", ArabicNumerals.sanitizeDecimalInput("abc"))
    }

    @Test
    fun `formatMoney formats integers decimals zero and NaN`() {
        assertEquals("٠", ArabicNumerals.formatMoney(0.0))
        assertEquals("٠", ArabicNumerals.formatMoney(Double.NaN))
        assertEquals("٠", ArabicNumerals.formatMoney(Double.POSITIVE_INFINITY))
        assertEquals("١٥,٠٠٠", ArabicNumerals.formatMoney(15000.0))
        assertEquals("٢,٥٠٠.٥", ArabicNumerals.formatMoney(2500.5))
    }

    @Test
    fun `formatQuantity trims trailing zeros and defaults blank input`() {
        assertEquals("١", ArabicNumerals.formatQuantity(""))
        assertEquals("٢٠", ArabicNumerals.formatQuantity("20.0"))
        assertEquals("٣.٥", ArabicNumerals.formatQuantity("3.50"))
        assertEquals("١٠", ArabicNumerals.formatQuantity(10.0))
    }
}
