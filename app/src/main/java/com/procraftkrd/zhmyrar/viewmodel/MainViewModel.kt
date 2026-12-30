package com.procraftkrd.zhmyrar.viewmodel

import android.app.Application
import android.os.Build
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.procraftkrd.zhmyrar.data.local.AppDatabase
import com.procraftkrd.zhmyrar.data.local.PreferencesManager
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.data.model.ReceiptDesignConfig
import com.procraftkrd.zhmyrar.data.model.SavedReceipt
import com.procraftkrd.zhmyrar.data.repository.AppRepository
import com.procraftkrd.zhmyrar.ui.components.AppTab
import com.procraftkrd.zhmyrar.ui.i18n.AppLanguage
import com.procraftkrd.zhmyrar.ui.i18n.AppStrings
import com.procraftkrd.zhmyrar.ui.i18n.stringsFor
import com.procraftkrd.zhmyrar.utils.BluetoothPrinterDevice
import com.procraftkrd.zhmyrar.utils.BluetoothPrinterManager
import com.procraftkrd.zhmyrar.utils.HapticFeedbackManager
import com.procraftkrd.zhmyrar.utils.TelegramService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ConfirmDialogState(
    val title: String? = null,
    val message: String,
    val confirmLabel: String? = null,
    val dismissLabel: String? = null,
    val neutralLabel: String? = null,
    val isDestructive: Boolean = true,
    val onConfirm: () -> Unit,
    val onNeutral: (() -> Unit)? = null
)

private data class ReceiptLayoutPart(
    val paperWidth: String,
    val headerFontSize: Int,
    val showDate: Boolean,
    val showReceiptNumber: Boolean,
    val showSeller: Boolean
)

private data class ReceiptExtrasPart(
    val showWeight: Boolean,
    val showPieces: Boolean,
    val customFooter: String,
    val autoCut: Boolean,
    val feedLines: Int
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: AppRepository
    val hapticManager = HapticFeedbackManager(application)

    val currentTab = MutableStateFlow(AppTab.CALCULATOR)
    val activeCategoryFilter = MutableStateFlow("کانزا")
    val materialSearchQuery = MutableStateFlow("")

    val materials: StateFlow<List<MaterialItem>>
    val invoiceItems: StateFlow<List<InvoiceItem>>
    val savedReceipts: StateFlow<List<SavedReceipt>>
    val collapsedCategories: StateFlow<Set<String>>
    val colorPaletteKey: StateFlow<String>
    val themeMode: StateFlow<String>
    val languageCode: StateFlow<String>
    val displayScaleKey: StateFlow<String>

    val customerName = MutableStateFlow("")
    val totalAmount: StateFlow<Double>

    // Telegram Settings
    val telegramBotToken: StateFlow<String>
    val telegramChatId: StateFlow<String>
    val telegramAutoSend: StateFlow<Boolean>
    val sellerName: StateFlow<String>

    // Printer Settings
    val printerEnabled: StateFlow<Boolean>
    val selectedPrinterMac: StateFlow<String>
    val selectedPrinterName: StateFlow<String>
    val pairedPrinters = MutableStateFlow<List<BluetoothPrinterDevice>>(emptyList())

    // Receipt Design Customization (all 10 flows combined reactively!)
    val receiptDesignConfig: StateFlow<ReceiptDesignConfig>

    // Modals & Dialogs State
    val numpadTargetMaterial = MutableStateFlow<MaterialItem?>(null)
    val numpadEditingItem = MutableStateFlow<InvoiceItem?>(null)
    val isCustomNumpad = MutableStateFlow(false)
    val isNumpadOpen = MutableStateFlow(false)

    val isReceiptBottomSheetOpen = MutableStateFlow(false)
    val currentReceiptNumber = MutableStateFlow(1001L)

    val editingMaterialTemplate = MutableStateFlow<MaterialItem?>(null)
    val confirmDialogState = MutableStateFlow<ConfirmDialogState?>(null)

    val isSendingTelegram = MutableStateFlow(false)
    val isPrinting = MutableStateFlow(false)

    val deviceInfo: String by lazy {
        "${Build.MANUFACTURER.replaceFirstChar { it.uppercase() }} ${Build.MODEL}"
    }

    init {
        val database = AppDatabase.getDatabase(application, viewModelScope)
        val preferences = PreferencesManager(application)
        repository = AppRepository(
            materialDao = database.materialDao(),
            invoiceDao = database.invoiceDao(),
            savedReceiptDao = database.savedReceiptDao(),
            preferencesManager = preferences
        )

        materials = repository.materialsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        invoiceItems = repository.invoiceItemsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        savedReceipts = repository.allReceiptsFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        collapsedCategories = preferences.collapsedCategoriesFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
        colorPaletteKey = preferences.colorPaletteFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "DYNAMIC")
        themeMode = preferences.themeModeFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "system")
        languageCode = preferences.appLanguageFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "ckb")
        displayScaleKey = preferences.displayScaleFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "NORMAL")

        telegramBotToken = preferences.telegramBotTokenFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
        telegramChatId = preferences.telegramChatIdFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
        telegramAutoSend = preferences.telegramAutoSendFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)
        sellerName = preferences.sellerNameFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

        printerEnabled = preferences.printerEnabledFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)
        selectedPrinterMac = preferences.selectedPrinterMacFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")
        selectedPrinterName = preferences.selectedPrinterNameFlow.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

        val layoutFlow = combine(
            preferences.printerPaperWidthFlow,
            preferences.printerHeaderSizeFlow,
            preferences.printerShowDateFlow,
            preferences.printerShowReceiptNumberFlow,
            preferences.printerShowSellerFlow
        ) { paperWidth, headerSize, showDate, showNum, showSeller ->
            ReceiptLayoutPart(paperWidth, headerSize, showDate, showNum, showSeller)
        }

        val extrasFlow = combine(
            preferences.printerShowWeightFlow,
            preferences.printerShowPiecesFlow,
            preferences.printerCustomFooterFlow,
            preferences.printerAutoCutFlow,
            preferences.printerFeedLinesFlow
        ) { showWeight, showPieces, customFooter, autoCut, feedLines ->
            ReceiptExtrasPart(showWeight, showPieces, customFooter, autoCut, feedLines)
        }

        receiptDesignConfig = combine(layoutFlow, extrasFlow) { layout, extras ->
            ReceiptDesignConfig(
                paperWidth = layout.paperWidth,
                headerFontSize = layout.headerFontSize,
                showDate = layout.showDate,
                showReceiptNumber = layout.showReceiptNumber,
                showSeller = layout.showSeller,
                showWeight = extras.showWeight,
                showPieces = extras.showPieces,
                customFooter = extras.customFooter,
                autoCut = extras.autoCut,
                feedLines = extras.feedLines
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ReceiptDesignConfig())

        totalAmount = invoiceItems.map { list ->
            list.sumOf { it.totalAmount }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

        refreshReceiptNumber()
        scanPairedPrinters()

        viewModelScope.launch {
            materials.collect { list ->
                if (list.isNotEmpty()) {
                    val categories = list.map { it.category.ifBlank { "گشتی" } }.distinct()
                    if (!categories.contains(activeCategoryFilter.value)) {
                        activeCategoryFilter.value = categories.first()
                    }
                }
            }
        }
    }

    private val currentStrings: AppStrings
        get() = stringsFor(AppLanguage.fromCode(languageCode.value))

    private fun showToast(message: String, long: Boolean = false) {
        Toast.makeText(getApplication(), message, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()
    }

    fun setCustomerName(name: String) {
        customerName.value = name
    }

    fun switchTab(tab: AppTab) {
        hapticManager.lightClick()
        currentTab.value = tab
    }

    fun setCategoryFilter(category: String) {
        hapticManager.lightClick()
        activeCategoryFilter.value = category
    }

    fun setMaterialSearchQuery(query: String) {
        materialSearchQuery.value = query
    }

    fun clearMaterialSearch() {
        hapticManager.lightClick()
        materialSearchQuery.value = ""
    }

    fun toggleCategoryCollapse(category: String) {
        hapticManager.lightClick()
        viewModelScope.launch {
            repository.preferencesManager.toggleCategoryCollapsed(category)
        }
    }

    // Appearance & Language Settings
    fun setColorPalette(paletteKey: String) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setColorPalette(paletteKey) }
    }

    fun setThemeMode(mode: String) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setThemeMode(mode) }
    }

    fun setAppLanguage(language: AppLanguage) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setAppLanguage(language.code) }
    }

    fun setDisplayScale(scaleKey: String) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setDisplayScale(scaleKey) }
    }

    // Warehouse & Telegram Settings
    fun setSellerName(name: String) {
        viewModelScope.launch { repository.preferencesManager.setSellerName(name) }
    }

    fun setTelegramBotToken(token: String) {
        viewModelScope.launch { repository.preferencesManager.setTelegramBotToken(token) }
    }

    fun setTelegramChatId(chatId: String) {
        viewModelScope.launch { repository.preferencesManager.setTelegramChatId(chatId) }
    }

    fun setTelegramAutoSend(autoSend: Boolean) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setTelegramAutoSend(autoSend) }
    }

    fun setPrinterEnabled(enabled: Boolean) {
        hapticManager.lightClick()
        viewModelScope.launch {
            repository.preferencesManager.setPrinterEnabled(enabled)
        }
    }

    fun setSelectedPrinter(device: BluetoothPrinterDevice) {
        hapticManager.lightClick()
        viewModelScope.launch {
            repository.preferencesManager.setSelectedPrinter(device.name, device.address)
        }
    }

    fun scanPairedPrinters() {
        pairedPrinters.value = BluetoothPrinterManager.getPairedPrinters(getApplication())
    }

    fun testTelegramConnection() {
        if (isSendingTelegram.value) return
        hapticManager.lightClick()
        val s = currentStrings
        val token = telegramBotToken.value
        val chat = telegramChatId.value
        if (token.isBlank() || chat.isBlank()) {
            showToast(s.telegramMissingCreds, long = true)
            return
        }

        viewModelScope.launch {
            isSendingTelegram.value = true
            try {
                val result = TelegramService.sendMessage(token, chat, s.telegramTestMessage)
                result.onSuccess {
                    showToast(s.telegramTestSuccess)
                }.onFailure {
                    showToast("${s.telegramTestFailed}\n${it.localizedMessage}", long = true)
                }
            } finally {
                isSendingTelegram.value = false
            }
        }
    }

    fun testPrinter() {
        if (isPrinting.value) return
        hapticManager.lightClick()
        val s = currentStrings
        if (!printerEnabled.value) {
            showToast(s.printerDisabledStatus)
            return
        }
        val mac = selectedPrinterMac.value
        if (mac.isBlank()) {
            showToast(s.printerMissing)
            return
        }

        viewModelScope.launch {
            isPrinting.value = true
            try {
                val result = BluetoothPrinterManager.printTestReceipt(
                    context = getApplication(),
                    deviceMacOrUsb = mac,
                    config = receiptDesignConfig.value,
                    warehouseName = sellerName.value,
                    customerName = customerName.value,
                    actualItems = invoiceItems.value,
                    receiptNumber = currentReceiptNumber.value,
                    strings = s
                )
                result.onSuccess {
                    showToast(s.testPrintSuccess)
                }.onFailure {
                    showToast("${s.testPrintFailed}\n${it.localizedMessage}", long = true)
                }
            } finally {
                isPrinting.value = false
            }
        }
    }

    // Receipt Design Config Setters
    fun setPrinterPaperWidth(width: String) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setPrinterPaperWidth(width) }
    }

    fun setPrinterHeaderFontSize(size: Int) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setPrinterHeaderSize(size) }
    }

    fun setPrinterShowDate(show: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setPrinterShowDate(show) }
    }

    fun setPrinterShowReceiptNumber(show: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setPrinterShowReceiptNumber(show) }
    }

    fun setPrinterShowSeller(show: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setPrinterShowSeller(show) }
    }

    fun setPrinterShowWeight(show: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setPrinterShowWeight(show) }
    }

    fun setPrinterShowPieces(show: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setPrinterShowPieces(show) }
    }

    fun setPrinterCustomFooter(footer: String) {
        viewModelScope.launch { repository.preferencesManager.setPrinterCustomFooter(footer) }
    }

    fun setPrinterAutoCut(autoCut: Boolean) {
        viewModelScope.launch { repository.preferencesManager.setPrinterAutoCut(autoCut) }
    }

    fun setPrinterFeedLines(lines: Int) {
        hapticManager.lightClick()
        viewModelScope.launch { repository.preferencesManager.setPrinterFeedLines(lines) }
    }

    // Receipt Bottom Sheet
    fun openReceiptBottomSheet() {
        if (invoiceItems.value.isEmpty()) return
        hapticManager.lightClick()
        refreshReceiptNumber()
        isReceiptBottomSheetOpen.value = true
    }

    fun closeReceiptBottomSheet() {
        isReceiptBottomSheetOpen.value = false
    }

    private fun refreshReceiptNumber() {
        viewModelScope.launch {
            currentReceiptNumber.value = repository.getNextReceiptNumber()
        }
    }

    private fun serializeItems(items: List<InvoiceItem>): String {
        val jsonArray = JSONArray()
        items.forEach { itm ->
            val obj = JSONObject().apply {
                put("id", itm.id)
                put("materialId", itm.materialId)
                put("customName", resolveItemName(itm))
                put("price", itm.price)
                put("kg", itm.kg)
                put("unit", itm.unit)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString()
    }

    fun resolveItemName(item: InvoiceItem): String {
        if (item.customName.isNotBlank()) return item.customName
        if (item.materialId == "custom") return currentStrings.customMaterial
        return materials.value.find { it.id == item.materialId }?.name ?: currentStrings.unknownItem
    }

    private fun formatNow(timestamp: Long = System.currentTimeMillis()): String {
        return SimpleDateFormat("yyyy/MM/dd - hh:mm a", Locale.getDefault()).format(Date(timestamp))
    }

    fun finalizeCurrentReceipt(shouldPrint: Boolean) {
        val items = invoiceItems.value
        if (items.isEmpty()) return

        hapticManager.heavyClick()
        val s = currentStrings
        val custName = customerName.value.trim()
        val sName = sellerName.value.trim()
        val mac = selectedPrinterMac.value
        val token = telegramBotToken.value.trim()
        val chat = telegramChatId.value.trim()
        val shouldAutoSend = telegramAutoSend.value && token.isNotBlank() && chat.isNotBlank()
        val designConfig = receiptDesignConfig.value
        val serialized = serializeItems(items)
        val resolved = items.map { it.copy(customName = resolveItemName(it)) }

        // Close sheet and clear customer input immediately for instant feedback
        closeReceiptBottomSheet()
        customerName.value = ""

        viewModelScope.launch {
            val recNum = repository.getNextReceiptNumber()
            val now = System.currentTimeMillis()
            val dateStr = formatNow(now)
            val weightKg = items.filter { it.unit == "kg" }.sumOf { it.numericWeight }
            val pieces = items.filter { it.unit == "piece" }.sumOf { it.numericWeight }
            val total = items.sumOf { it.totalAmount }

            val baseReceipt = SavedReceipt(
                id = now.toString(),
                receiptNumber = recNum,
                customerName = custName,
                timestamp = now,
                itemsJson = serialized,
                totalAmount = total,
                totalWeightKg = weightKg,
                totalPieces = pieces,
                sellerName = sName,
                sentToTelegram = false
            )

            // Save & clear cart IMMEDIATELY before blocking Bluetooth/network I/O
            repository.insertReceipt(baseReceipt)
            repository.clearCart()
            refreshReceiptNumber()

            if (shouldPrint && printerEnabled.value) {
                if (mac.isNotBlank()) {
                    isPrinting.value = true
                    try {
                        val printResult = BluetoothPrinterManager.printReceipt(
                            context = getApplication(),
                            deviceMacOrUsb = mac,
                            receiptNumber = recNum,
                            sellerName = sName,
                            customerName = custName,
                            dateTimeStr = dateStr,
                            items = resolved,
                            totalAmount = total,
                            config = designConfig,
                            strings = s
                        )
                        printResult.onSuccess {
                            showToast(s.testPrintSuccess)
                        }.onFailure { err ->
                            showToast("${s.printErrorPrefix}: ${err.localizedMessage}", long = true)
                        }
                    } finally {
                        isPrinting.value = false
                    }
                } else {
                    showToast(s.receiptSavedNoPrinter)
                }
            } else {
                showToast(s.receiptSaved)
            }

            if (shouldAutoSend) {
                val msg = TelegramService.formatReceiptMessage(
                    receiptNumber = recNum,
                    sellerName = sName,
                    customerName = custName,
                    dateTimeStr = dateStr,
                    items = resolved,
                    totalAmount = total,
                    totalWeightKg = weightKg,
                    totalPieces = pieces,
                    strings = s
                )
                val result = TelegramService.sendMessage(token, chat, msg)
                result.onSuccess {
                    repository.insertReceipt(baseReceipt.copy(sentToTelegram = true))
                }.onFailure { err ->
                    showToast("${s.telegramSendErrorPrefix}: ${err.localizedMessage}", long = true)
                }
            }
        }
    }

    fun discardCurrentCart() {
        hapticManager.heavyClick()
        viewModelScope.launch {
            repository.clearCart()
            customerName.value = ""
            closeReceiptBottomSheet()
        }
    }

    fun sendCurrentReceiptToTelegram() {
        val items = invoiceItems.value
        if (items.isEmpty() || isSendingTelegram.value) return

        val s = currentStrings
        val token = telegramBotToken.value
        val chat = telegramChatId.value
        if (token.isBlank() || chat.isBlank()) {
            showToast(s.telegramMissingCreds, long = true)
            return
        }

        hapticManager.lightClick()
        viewModelScope.launch {
            isSendingTelegram.value = true
            try {
                val msg = TelegramService.formatReceiptMessage(
                    receiptNumber = currentReceiptNumber.value,
                    sellerName = sellerName.value,
                    customerName = customerName.value,
                    dateTimeStr = formatNow(),
                    items = items.map { it.copy(customName = resolveItemName(it)) },
                    totalAmount = totalAmount.value,
                    totalWeightKg = items.filter { it.unit == "kg" }.sumOf { it.numericWeight },
                    totalPieces = items.filter { it.unit == "piece" }.sumOf { it.numericWeight },
                    strings = s
                )
                val result = TelegramService.sendMessage(token, chat, msg)
                result.onSuccess {
                    showToast(s.telegramTestSuccess)
                }.onFailure {
                    showToast("${s.telegramTestFailed}\n${it.localizedMessage}", long = true)
                }
            } finally {
                isSendingTelegram.value = false
            }
        }
    }

    fun sendArchivedReceiptToTelegram(receipt: SavedReceipt, items: List<InvoiceItem>) {
        if (isSendingTelegram.value) return
        val s = currentStrings
        val token = telegramBotToken.value
        val chat = telegramChatId.value
        if (token.isBlank() || chat.isBlank()) {
            showToast(s.telegramMissingCreds, long = true)
            return
        }

        hapticManager.lightClick()
        viewModelScope.launch {
            isSendingTelegram.value = true
            try {
                val msg = TelegramService.formatReceiptMessage(
                    receiptNumber = receipt.receiptNumber,
                    sellerName = receipt.sellerName,
                    customerName = receipt.customerName,
                    dateTimeStr = formatNow(receipt.timestamp),
                    items = items,
                    totalAmount = receipt.totalAmount,
                    totalWeightKg = receipt.totalWeightKg,
                    totalPieces = receipt.totalPieces,
                    strings = s
                )
                val result = TelegramService.sendMessage(token, chat, msg)
                result.onSuccess {
                    if (!receipt.sentToTelegram) {
                        repository.insertReceipt(receipt.copy(sentToTelegram = true))
                    }
                    showToast(s.telegramTestSuccess)
                }.onFailure {
                    showToast("${s.telegramTestFailed}\n${it.localizedMessage}", long = true)
                }
            } finally {
                isSendingTelegram.value = false
            }
        }
    }

    fun printArchivedReceipt(receipt: SavedReceipt, items: List<InvoiceItem>) {
        if (isPrinting.value) return
        val s = currentStrings
        if (!printerEnabled.value) {
            showToast(s.printerDisabledStatus)
            return
        }
        val mac = selectedPrinterMac.value
        if (mac.isBlank()) {
            showToast(s.printerMissing)
            return
        }

        hapticManager.lightClick()
        viewModelScope.launch {
            isPrinting.value = true
            try {
                val result = BluetoothPrinterManager.printReceipt(
                    context = getApplication(),
                    deviceMacOrUsb = mac,
                    receiptNumber = receipt.receiptNumber,
                    sellerName = receipt.sellerName,
                    customerName = receipt.customerName,
                    dateTimeStr = formatNow(receipt.timestamp),
                    items = items,
                    totalAmount = receipt.totalAmount,
                    config = receiptDesignConfig.value,
                    strings = s
                )
                result.onSuccess {
                    showToast(s.testPrintSuccess)
                }.onFailure {
                    showToast("${s.testPrintFailed}\n${it.localizedMessage}", long = true)
                }
            } finally {
                isPrinting.value = false
            }
        }
    }

    fun deleteArchivedReceipt(receipt: SavedReceipt) {
        hapticManager.heavyClick()
        confirmDialogState.value = ConfirmDialogState(
            message = currentStrings.confirmDeleteReceipt,
            onConfirm = {
                closeConfirmDialog()
                viewModelScope.launch {
                    repository.deleteReceipt(receipt)
                }
            }
        )
    }

    fun clearAllArchivedReceipts() {
        if (savedReceipts.value.isEmpty()) return
        hapticManager.heavyClick()
        confirmDialogState.value = ConfirmDialogState(
            message = currentStrings.confirmClearHistory,
            onConfirm = {
                closeConfirmDialog()
                viewModelScope.launch {
                    repository.clearAllReceipts()
                }
            }
        )
    }

    // Numpad Modal
    fun openNumpadForMaterial(material: MaterialItem) {
        hapticManager.lightClick()
        numpadTargetMaterial.value = material
        numpadEditingItem.value = null
        isCustomNumpad.value = false
        isNumpadOpen.value = true
    }

    fun openNumpadForCustom() {
        hapticManager.lightClick()
        numpadTargetMaterial.value = null
        numpadEditingItem.value = null
        isCustomNumpad.value = true
        isNumpadOpen.value = true
    }

    fun openNumpadForEditItem(item: InvoiceItem) {
        hapticManager.lightClick()
        val target = materials.value.find { it.id == item.materialId }
        numpadTargetMaterial.value = target
        numpadEditingItem.value = item
        isCustomNumpad.value = item.materialId == "custom"
        isNumpadOpen.value = true
    }

    fun closeNumpad() {
        isNumpadOpen.value = false
        numpadTargetMaterial.value = null
        numpadEditingItem.value = null
    }

    fun saveNumpadItem(item: InvoiceItem) {
        viewModelScope.launch {
            val editing = numpadEditingItem.value
            val isNew = editing == null
            val currentKg = item.numericWeight
            val normalizedKg = if (currentKg % 1.0 == 0.0) currentKg.toLong().toString() else currentKg.toString()

            if (isNew && item.materialId != "custom") {
                val existing = invoiceItems.value.find {
                    it.materialId == item.materialId && it.numericPrice == item.numericPrice
                }
                if (existing != null) {
                    val exKg = existing.numericWeight
                    val newTotalKg = exKg + currentKg
                    val newHistory = if (existing.history.isEmpty()) listOf(exKg, currentKg) else existing.history + currentKg
                    repository.updateInvoiceItem(
                        existing.copy(
                            kg = if (newTotalKg % 1.0 == 0.0) newTotalKg.toLong().toString() else newTotalKg.toString(),
                            history = newHistory
                        )
                    )
                    closeNumpad()
                    return@launch
                }
            }

            val preservedHistory = if (editing != null && editing.numericWeight == currentKg && editing.history.isNotEmpty()) {
                editing.history
            } else {
                listOf(currentKg)
            }

            val finalItem = item.copy(kg = normalizedKg, history = preservedHistory)
            if (isNew) repository.insertInvoiceItem(finalItem) else repository.updateInvoiceItem(finalItem)
            closeNumpad()
        }
    }

    // Material Template Management
    fun addMaterial(name: String, category: String, unit: String, defaultPrice: Double) {
        hapticManager.lightClick()
        if (name.isBlank()) return
        viewModelScope.launch {
            repository.insertMaterial(
                MaterialItem(
                    id = System.currentTimeMillis().toString(),
                    category = category.trim().ifBlank { "گشتی" },
                    name = name.trim(),
                    defaultPrice = defaultPrice.coerceAtLeast(0.0),
                    unit = unit,
                    sortOrder = materials.value.size
                )
            )
        }
    }

    fun openEditTemplate(material: MaterialItem) {
        hapticManager.lightClick()
        editingMaterialTemplate.value = material
    }

    fun closeEditTemplate() {
        editingMaterialTemplate.value = null
    }

    fun saveMaterialTemplate(material: MaterialItem) {
        val allMaterials = materials.value
        val oldMaterial = allMaterials.find { it.id == material.id }
        val cartSnapshot = invoiceItems.value
        closeEditTemplate()

        val categoryChanged = oldMaterial != null &&
            oldMaterial.category.ifBlank { "گشتی" } != material.category.ifBlank { "گشتی" }
        val finalMaterial = if (categoryChanged) {
            val maxOrder = allMaterials.maxOfOrNull { it.sortOrder } ?: allMaterials.size
            material.copy(sortOrder = maxOrder + 1)
        } else {
            material
        }

        viewModelScope.launch {
            repository.updateMaterial(finalMaterial)
            // Keep matching cart items synchronized when default price, name, or unit changes
            cartSnapshot.forEach { cartItem ->
                val updatedCartItem = applyMaterialUpdateToCartItem(cartItem, oldMaterial, finalMaterial)
                if (updatedCartItem != null) {
                    repository.updateInvoiceItem(updatedCartItem)
                }
            }
        }
    }

    fun confirmDeleteMaterial(material: MaterialItem) {
        hapticManager.heavyClick()
        confirmDialogState.value = ConfirmDialogState(
            message = currentStrings.confirmRemoveMaterial,
            onConfirm = {
                closeConfirmDialog()
                viewModelScope.launch {
                    repository.deleteMaterial(material)
                }
            }
        )
    }

    fun confirmDeleteCartItem(item: InvoiceItem) {
        hapticManager.heavyClick()
        confirmDialogState.value = ConfirmDialogState(
            message = currentStrings.confirmRemoveCartItem,
            onConfirm = {
                closeConfirmDialog()
                viewModelScope.launch {
                    repository.deleteInvoiceItem(item)
                }
            }
        )
    }

    fun confirmClearCart() {
        if (invoiceItems.value.isEmpty()) return
        hapticManager.heavyClick()
        val s = currentStrings
        confirmDialogState.value = ConfirmDialogState(
            title = s.clearCartTitle,
            message = s.confirmClearCalculator,
            confirmLabel = s.saveAndClearAction,
            neutralLabel = s.discardCartAction,
            dismissLabel = s.cancel,
            isDestructive = false,
            onConfirm = {
                finalizeCurrentReceipt(shouldPrint = false)
                closeConfirmDialog()
            },
            onNeutral = {
                discardCurrentCart()
                closeConfirmDialog()
            }
        )
    }

    fun closeConfirmDialog() {
        confirmDialogState.value = null
    }

    fun updateMaterialsOrder(orderedList: List<MaterialItem>) {
        hapticManager.lightClick()
        viewModelScope.launch {
            repository.updateOrder(orderedList)
        }
    }

    companion object {
        /**
         * Returns an updated cart [InvoiceItem] if its template [updatedMaterial] changed name,
         * unit, or default price (only updating price when the cart item wasn't manually overridden).
         * Returns null when no update is needed.
         */
        fun applyMaterialUpdateToCartItem(
            cartItem: InvoiceItem,
            oldMaterial: MaterialItem?,
            updatedMaterial: MaterialItem
        ): InvoiceItem? {
            if (cartItem.materialId != updatedMaterial.id) return null

            val newName = if (cartItem.customName.isBlank() || cartItem.customName == oldMaterial?.name) {
                updatedMaterial.name
            } else {
                cartItem.customName
            }

            val shouldSyncPrice = oldMaterial == null || cartItem.numericPrice == oldMaterial.defaultPrice
            val newPrice = if (shouldSyncPrice) {
                com.procraftkrd.zhmyrar.utils.ArabicNumerals.formatPlainDecimal(updatedMaterial.defaultPrice, blankIfZero = false)
            } else {
                cartItem.price
            }

            val newUnit = if (oldMaterial == null || cartItem.unit == oldMaterial.unit) {
                updatedMaterial.unit
            } else {
                cartItem.unit
            }

            val changed = newName != cartItem.customName || newPrice != cartItem.price || newUnit != cartItem.unit
            return if (changed) {
                cartItem.copy(customName = newName, price = newPrice, unit = newUnit)
            } else null
        }
    }
}
