package com.procraftkrd.zhmyrar.utils

import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.ui.i18n.AppStrings
import com.procraftkrd.zhmyrar.ui.i18n.StringsCkb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object TelegramService {

    suspend fun sendMessage(
        botToken: String,
        chatId: String,
        messageText: String
    ): Result<String> = withContext(Dispatchers.IO) {
        val cleanToken = botToken.trim()
        val cleanChatId = chatId.trim()
        if (cleanToken.isBlank() || cleanChatId.isBlank()) {
            return@withContext Result.failure(
                IllegalArgumentException("Bot token and Chat ID cannot be empty")
            )
        }

        var connection: HttpURLConnection? = null
        try {
            val url = URL("https://api.telegram.org/bot$cleanToken/sendMessage")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 12_000
                readTimeout = 12_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=UTF-8")
                setRequestProperty("Accept", "application/json")
            }

            val payload = JSONObject().apply {
                put("chat_id", cleanChatId)
                put("text", messageText)
                put("parse_mode", "HTML")
            }

            OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(payload.toString())
                writer.flush()
            }

            val responseCode = connection.responseCode
            if (responseCode == HttpURLConnection.HTTP_OK) {
                val response = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8)).use {
                    it.readText()
                }
                Result.success(response)
            } else {
                val errorMessage = connection.errorStream?.let { stream ->
                    BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
                } ?: "HTTP Error: $responseCode"
                Result.failure(Exception("Telegram API Error ($responseCode): $errorMessage"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    fun escapeHtml(raw: String): String {
        return raw
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
    }

    fun formatReceiptMessage(
        receiptNumber: Long,
        sellerName: String,
        customerName: String,
        dateTimeStr: String,
        items: List<InvoiceItem>,
        totalAmount: Double,
        totalWeightKg: Double,
        totalPieces: Double,
        strings: AppStrings = StringsCkb
    ): String {
        val eastern = strings.useEasternDigits
        val sb = StringBuilder()
        sb.append("<b>${escapeHtml(strings.receiptTitle)}</b>\n")
        sb.append("──────────────────\n")
        sb.append("<b>${escapeHtml(strings.receiptNumber)}:</b> #${ArabicNumerals.localizeDigits(receiptNumber, eastern)}\n")
        if (sellerName.isNotBlank()) {
            sb.append("<b>${escapeHtml(strings.warehouseLabel)}:</b> ${escapeHtml(sellerName)}\n")
        }
        if (customerName.isNotBlank()) {
            sb.append("<b>${escapeHtml(strings.sellerLabel)}:</b> ${escapeHtml(customerName)}\n")
        }
        sb.append("<b>${escapeHtml(strings.dateTimeLabel)}:</b> ${escapeHtml(dateTimeStr)}\n")
        sb.append("──────────────────\n")
        sb.append("<b>${escapeHtml(strings.receiptItemsHeading)}:</b>\n")

        items.forEachIndexed { index, item ->
            val name = escapeHtml(item.customName.ifBlank { strings.customMaterial })
            val unitStr = if (item.unit == "piece") strings.unitPieceShort else strings.unitKgShort
            val qtyStr = ArabicNumerals.formatQuantity(item.kg, useEasternDigits = eastern)
            val priceFormatted = ArabicNumerals.formatMoney(item.numericPrice, eastern)
            val totalFormatted = ArabicNumerals.formatMoney(item.totalAmount, eastern)

            sb.append("${ArabicNumerals.localizeDigits(index + 1, eastern)}. <b>$name</b>\n")
            sb.append("   • $qtyStr $unitStr × $priceFormatted ${strings.currency} = <b>$totalFormatted ${strings.currency}</b>\n")
        }

        sb.append("──────────────────\n")
        if (totalWeightKg > 0) {
            sb.append("<b>${escapeHtml(strings.totalWeight)}:</b> ${ArabicNumerals.formatQuantity(totalWeightKg, eastern)} ${strings.unitKgShort}\n")
        }
        if (totalPieces > 0) {
            sb.append("<b>${escapeHtml(strings.totalPieces)}:</b> ${ArabicNumerals.formatQuantity(totalPieces, eastern)} ${strings.unitPieceShort}\n")
        }
        sb.append("<b>${escapeHtml(strings.grandTotal)}:</b> <u>${ArabicNumerals.formatMoney(totalAmount, eastern)} ${strings.currency}</u>\n")
        sb.append("──────────────────\n")
        sb.append("<i>${escapeHtml(strings.defaultFooterText)}</i>")

        return sb.toString()
    }

    fun formatPlainReceiptText(
        receiptNumber: Long,
        sellerName: String,
        customerName: String,
        dateTimeStr: String,
        items: List<InvoiceItem>,
        totalAmount: Double,
        totalWeightKg: Double,
        totalPieces: Double,
        strings: AppStrings = StringsCkb
    ): String {
        val eastern = strings.useEasternDigits
        val sb = StringBuilder()
        sb.append("${strings.receiptTitle} #${ArabicNumerals.localizeDigits(receiptNumber, eastern)}\n")
        if (sellerName.isNotBlank()) sb.append("${strings.warehouseLabel}: $sellerName\n")
        if (customerName.isNotBlank()) sb.append("${strings.sellerLabel}: $customerName\n")
        sb.append("${strings.dateTimeLabel}: $dateTimeStr\n")
        sb.append("──────────────────\n")
        items.forEachIndexed { i, itm ->
            val name = itm.customName.ifBlank { strings.customMaterial }
            val u = if (itm.unit == "piece") strings.unitPieceShort else strings.unitKgShort
            val qtyStr = ArabicNumerals.formatQuantity(itm.kg, useEasternDigits = eastern)
            sb.append("${ArabicNumerals.localizeDigits(i + 1, eastern)}. $name: $qtyStr $u × ${ArabicNumerals.formatMoney(itm.numericPrice, eastern)} = ${ArabicNumerals.formatMoney(itm.totalAmount, eastern)} ${strings.currency}\n")
        }
        sb.append("──────────────────\n")
        if (totalWeightKg > 0) sb.append("${strings.totalWeight}: ${ArabicNumerals.formatQuantity(totalWeightKg, eastern)} ${strings.unitKgShort}\n")
        if (totalPieces > 0) sb.append("${strings.totalPieces}: ${ArabicNumerals.formatQuantity(totalPieces, eastern)} ${strings.unitPieceShort}\n")
        sb.append("${strings.grandTotal}: ${ArabicNumerals.formatMoney(totalAmount, eastern)} ${strings.currency}\n")
        return sb.toString()
    }
}
