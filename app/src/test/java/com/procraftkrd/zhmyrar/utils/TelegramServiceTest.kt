package com.procraftkrd.zhmyrar.utils

import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TelegramServiceTest {

    @Test
    fun `escapeHtml escapes angle brackets and ampersands`() {
        val escaped = TelegramService.escapeHtml("A & B <test>")
        assertTrue(escaped == "A &amp; B &lt;test&gt;")
    }

    @Test
    fun `formatReceiptMessage escapes untrusted names and omits emojis`() {
        val items = listOf(
            InvoiceItem(
                id = "1",
                materialId = "101",
                customName = "ئاسن & فافۆن",
                price = "1000",
                kg = "5",
                unit = "kg"
            )
        )
        val msg = TelegramService.formatReceiptMessage(
            receiptNumber = 1005,
            sellerName = "کۆگای <سەرەکی>",
            customerName = "ئاکۆ & کوڕانی",
            dateTimeStr = "2026/12/30",
            items = items,
            totalAmount = 5000.0,
            totalWeightKg = 5.0,
            totalPieces = 0.0
        )

        assertTrue(msg.contains("کۆگای &lt;سەرەکی&gt;"))
        assertTrue(msg.contains("ئاکۆ &amp; کوڕانی"))
        assertTrue(msg.contains("ئاسن &amp; فافۆن"))
        assertFalse(msg.contains("🧾"))
        assertFalse(msg.contains("💰"))
    }

    @Test
    fun `formatPlainReceiptText contains clean totals without emojis`() {
        val items = listOf(
            InvoiceItem(id = "1", materialId = "201", customName = "برنج", price = "2500", kg = "4", unit = "kg")
        )
        val text = TelegramService.formatPlainReceiptText(
            receiptNumber = 1010,
            sellerName = "کۆگا",
            customerName = "ئاکۆ",
            dateTimeStr = "2026/12/30",
            items = items,
            totalAmount = 10000.0,
            totalWeightKg = 4.0,
            totalPieces = 0.0
        )
        assertTrue(text.contains("#١٠١٠"))
        assertTrue(text.contains("١٠,٠٠٠"))
        assertFalse(text.contains("🧾"))
        assertFalse(text.contains("📅"))
    }
}
