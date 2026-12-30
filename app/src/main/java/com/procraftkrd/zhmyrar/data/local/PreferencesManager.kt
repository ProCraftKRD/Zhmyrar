package com.procraftkrd.zhmyrar.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "zhmyrar_settings")

class PreferencesManager(private val context: Context) {

    companion object {
        val COLOR_PALETTE = stringPreferencesKey("color_palette") // DYNAMIC, INDIGO, NAVY, AMOLED, YIN_YANG, EMERALD, TEAL, AMETHYST, ROSE, SUNSET
        val THEME_MODE = stringPreferencesKey("theme_mode") // "system", "light", or "dark"
        val APP_LANGUAGE = stringPreferencesKey("app_language") // "ckb", "ar", or "en"
        val DISPLAY_SCALE = stringPreferencesKey("display_scale") // COMPACT, NORMAL, LARGE, EXTRA_LARGE
        val COLLAPSED_CATEGORIES_SET = stringSetPreferencesKey("collapsed_categories_set")

        // Telegram Settings
        val TELEGRAM_BOT_TOKEN = stringPreferencesKey("telegram_bot_token")
        val TELEGRAM_CHAT_ID = stringPreferencesKey("telegram_chat_id")
        val TELEGRAM_AUTO_SEND = booleanPreferencesKey("telegram_auto_send")
        val SELLER_NAME = stringPreferencesKey("seller_name") // Warehouse Name

        // Bluetooth / USB Printer Settings
        val PRINTER_ENABLED = booleanPreferencesKey("printer_enabled")
        val SELECTED_PRINTER_MAC = stringPreferencesKey("selected_printer_mac")
        val SELECTED_PRINTER_NAME = stringPreferencesKey("selected_printer_name")

        // Receipt Print Design Customization Settings
        val PRINTER_PAPER_WIDTH = stringPreferencesKey("printer_paper_width") // "58mm" or "80mm"
        val PRINTER_HEADER_SIZE = intPreferencesKey("printer_header_size") // 20, 24, 28
        val PRINTER_SHOW_DATE = booleanPreferencesKey("printer_show_date")
        val PRINTER_SHOW_RECEIPT_NUMBER = booleanPreferencesKey("printer_show_receipt_number")
        val PRINTER_SHOW_SELLER = booleanPreferencesKey("printer_show_seller")
        val PRINTER_SHOW_WEIGHT = booleanPreferencesKey("printer_show_weight")
        val PRINTER_SHOW_PIECES = booleanPreferencesKey("printer_show_pieces")
        val PRINTER_CUSTOM_FOOTER = stringPreferencesKey("printer_custom_footer")
        val PRINTER_AUTO_CUT = booleanPreferencesKey("printer_auto_cut")
        val PRINTER_FEED_LINES = intPreferencesKey("printer_feed_lines")
    }

    val colorPaletteFlow: Flow<String> = context.dataStore.data.map { it[COLOR_PALETTE] ?: "DYNAMIC" }
    val themeModeFlow: Flow<String> = context.dataStore.data.map { it[THEME_MODE] ?: "system" }
    val appLanguageFlow: Flow<String> = context.dataStore.data.map { it[APP_LANGUAGE] ?: "ckb" }
    val displayScaleFlow: Flow<String> = context.dataStore.data.map { it[DISPLAY_SCALE] ?: "NORMAL" }
    val collapsedCategoriesFlow: Flow<Set<String>> = context.dataStore.data.map {
        it[COLLAPSED_CATEGORIES_SET] ?: emptySet()
    }

    val telegramBotTokenFlow: Flow<String> = context.dataStore.data.map { it[TELEGRAM_BOT_TOKEN] ?: "" }
    val telegramChatIdFlow: Flow<String> = context.dataStore.data.map { it[TELEGRAM_CHAT_ID] ?: "" }
    val telegramAutoSendFlow: Flow<Boolean> = context.dataStore.data.map { it[TELEGRAM_AUTO_SEND] ?: false }
    val sellerNameFlow: Flow<String> = context.dataStore.data.map { it[SELLER_NAME] ?: "" }

    val printerEnabledFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_ENABLED] ?: true }
    val selectedPrinterMacFlow: Flow<String> = context.dataStore.data.map { it[SELECTED_PRINTER_MAC] ?: "" }
    val selectedPrinterNameFlow: Flow<String> = context.dataStore.data.map { it[SELECTED_PRINTER_NAME] ?: "" }

    val printerPaperWidthFlow: Flow<String> = context.dataStore.data.map { it[PRINTER_PAPER_WIDTH] ?: "58mm" }
    val printerHeaderSizeFlow: Flow<Int> = context.dataStore.data.map { it[PRINTER_HEADER_SIZE] ?: 24 }
    val printerShowDateFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_SHOW_DATE] ?: true }
    val printerShowReceiptNumberFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_SHOW_RECEIPT_NUMBER] ?: true }
    val printerShowSellerFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_SHOW_SELLER] ?: true }
    val printerShowWeightFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_SHOW_WEIGHT] ?: true }
    val printerShowPiecesFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_SHOW_PIECES] ?: true }
    val printerCustomFooterFlow: Flow<String> = context.dataStore.data.map {
        it[PRINTER_CUSTOM_FOOTER] ?: "سوپاس بۆ مامەڵەکەتان"
    }
    val printerAutoCutFlow: Flow<Boolean> = context.dataStore.data.map { it[PRINTER_AUTO_CUT] ?: true }
    val printerFeedLinesFlow: Flow<Int> = context.dataStore.data.map { it[PRINTER_FEED_LINES] ?: 2 }

    suspend fun setColorPalette(paletteKey: String) {
        context.dataStore.edit { it[COLOR_PALETTE] = paletteKey }
    }

    suspend fun setThemeMode(mode: String) {
        context.dataStore.edit { it[THEME_MODE] = mode }
    }

    suspend fun setAppLanguage(languageCode: String) {
        context.dataStore.edit { it[APP_LANGUAGE] = languageCode }
    }

    suspend fun setDisplayScale(scaleKey: String) {
        context.dataStore.edit { it[DISPLAY_SCALE] = scaleKey }
    }

    suspend fun toggleCategoryCollapsed(category: String) {
        context.dataStore.edit { prefs ->
            val current = prefs[COLLAPSED_CATEGORIES_SET] ?: emptySet()
            prefs[COLLAPSED_CATEGORIES_SET] = if (category in current) current - category else current + category
        }
    }

    suspend fun setTelegramBotToken(token: String) {
        context.dataStore.edit { it[TELEGRAM_BOT_TOKEN] = token.trim() }
    }

    suspend fun setTelegramChatId(chatId: String) {
        context.dataStore.edit { it[TELEGRAM_CHAT_ID] = chatId.trim() }
    }

    suspend fun setTelegramAutoSend(autoSend: Boolean) {
        context.dataStore.edit { it[TELEGRAM_AUTO_SEND] = autoSend }
    }

    suspend fun setSellerName(sellerName: String) {
        context.dataStore.edit { it[SELLER_NAME] = sellerName.trim() }
    }

    suspend fun setPrinterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[PRINTER_ENABLED] = enabled }
    }

    suspend fun setSelectedPrinter(name: String, mac: String) {
        context.dataStore.edit {
            it[SELECTED_PRINTER_NAME] = name
            it[SELECTED_PRINTER_MAC] = mac
        }
    }

    suspend fun clearSelectedPrinter() {
        context.dataStore.edit {
            it[SELECTED_PRINTER_NAME] = ""
            it[SELECTED_PRINTER_MAC] = ""
        }
    }

    suspend fun setPrinterPaperWidth(width: String) {
        context.dataStore.edit { it[PRINTER_PAPER_WIDTH] = width }
    }

    suspend fun setPrinterHeaderSize(size: Int) {
        context.dataStore.edit { it[PRINTER_HEADER_SIZE] = size }
    }

    suspend fun setPrinterShowDate(show: Boolean) {
        context.dataStore.edit { it[PRINTER_SHOW_DATE] = show }
    }

    suspend fun setPrinterShowReceiptNumber(show: Boolean) {
        context.dataStore.edit { it[PRINTER_SHOW_RECEIPT_NUMBER] = show }
    }

    suspend fun setPrinterShowSeller(show: Boolean) {
        context.dataStore.edit { it[PRINTER_SHOW_SELLER] = show }
    }

    suspend fun setPrinterShowWeight(show: Boolean) {
        context.dataStore.edit { it[PRINTER_SHOW_WEIGHT] = show }
    }

    suspend fun setPrinterShowPieces(show: Boolean) {
        context.dataStore.edit { it[PRINTER_SHOW_PIECES] = show }
    }

    suspend fun setPrinterCustomFooter(footer: String) {
        context.dataStore.edit { it[PRINTER_CUSTOM_FOOTER] = footer.trim() }
    }

    suspend fun setPrinterAutoCut(autoCut: Boolean) {
        context.dataStore.edit { it[PRINTER_AUTO_CUT] = autoCut }
    }

    suspend fun setPrinterFeedLines(lines: Int) {
        context.dataStore.edit { it[PRINTER_FEED_LINES] = lines.coerceIn(0, 8) }
    }
}
