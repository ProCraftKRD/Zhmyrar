package com.procraftkrd.zhmyrar.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.procraftkrd.zhmyrar.BuildConfig
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.data.model.ReceiptDesignConfig
import com.procraftkrd.zhmyrar.ui.components.DeveloperCreditCard
import com.procraftkrd.zhmyrar.ui.components.DeveloperSocialLinksRow
import com.procraftkrd.zhmyrar.ui.components.MiuixInsetDivider
import com.procraftkrd.zhmyrar.ui.components.ZhmyrarLogo
import com.procraftkrd.zhmyrar.ui.i18n.AppLanguage
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.AppColorPalette
import com.procraftkrd.zhmyrar.ui.theme.AppDisplayScale
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import com.procraftkrd.zhmyrar.ui.theme.ThemeMode
import com.procraftkrd.zhmyrar.utils.AppIcons
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import com.procraftkrd.zhmyrar.utils.BluetoothPrinterDevice
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.extra.SuperArrow
import top.yukonga.miuix.kmp.extra.SuperDropdown
import top.yukonga.miuix.kmp.extra.SuperSwitch
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.HorizontalDivider
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import top.yukonga.miuix.kmp.utils.overScrollVertical

/**
 * Authentic Xiaomi HyperOS Settings screen built with native MIUIX 0.3.0 primitives:
 * collapsing large TopAppBar, SmallTitle group headers, borderless grouped Cards,
 * inset hairline dividers, SuperDropdown pickers, SuperSwitch toggles, and rubber-band overscroll.
 */
@Composable
fun SettingsScreen(
    selectedPalette: AppColorPalette,
    selectedThemeMode: ThemeMode,
    selectedLanguage: AppLanguage,
    selectedDisplayScale: AppDisplayScale,
    deviceInfo: String,
    sellerName: String,
    telegramBotToken: String,
    telegramChatId: String,
    telegramAutoSend: Boolean,
    pairedPrinters: List<BluetoothPrinterDevice>,
    printerEnabled: Boolean,
    selectedPrinterMac: String,
    receiptDesignConfig: ReceiptDesignConfig,
    invoiceItems: List<InvoiceItem>,
    materials: List<MaterialItem>,
    customerName: String,
    onSelectColorPalette: (AppColorPalette) -> Unit,
    onSelectThemeMode: (ThemeMode) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectDisplayScale: (AppDisplayScale) -> Unit,
    onSellerNameChange: (String) -> Unit,
    onTelegramBotTokenChange: (String) -> Unit,
    onTelegramChatIdChange: (String) -> Unit,
    onTelegramAutoSendChange: (Boolean) -> Unit,
    onTestTelegram: () -> Unit,
    onPrinterEnabledChange: (Boolean) -> Unit,
    onSelectPrinter: (BluetoothPrinterDevice) -> Unit,
    onScanPrinters: () -> Unit,
    onTestPrint: () -> Unit,
    onPaperWidthChange: (String) -> Unit,
    onHeaderFontSizeChange: (Int) -> Unit,
    onShowDateChange: (Boolean) -> Unit,
    onShowReceiptNumberChange: (Boolean) -> Unit,
    onShowSellerChange: (Boolean) -> Unit,
    onShowWeightChange: (Boolean) -> Unit,
    onShowPiecesChange: (Boolean) -> Unit,
    onCustomFooterChange: (String) -> Unit,
    onAutoCutChange: (Boolean) -> Unit,
    onFeedLinesChange: (Int) -> Unit,
    onExitApp: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current
    val eastern = strings.useEasternDigits
    val context = LocalContext.current
    val focusManager = LocalFocusManager.current

    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    var showTelegramConfig by remember { mutableStateOf(false) }
    var showPrinterConfig by remember { mutableStateOf(false) }
    var showReceiptDesign by remember { mutableStateOf(false) }

    var localWarehouseName by remember(sellerName) { mutableStateOf(sellerName) }
    var localBotToken by remember(telegramBotToken) { mutableStateOf(telegramBotToken) }
    var showToken by remember { mutableStateOf(false) }
    var localChatId by remember(telegramChatId) { mutableStateOf(telegramChatId) }
    var localFooterText by remember(receiptDesignConfig.customFooter) { mutableStateOf(receiptDesignConfig.customFooter) }

    val bluetoothPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        if (permissions.values.all { it }) onScanPrinters()
        else Toast.makeText(context, strings.bluetoothPermissionNeeded, Toast.LENGTH_LONG).show()
    }

    fun requestAndScanPrinters() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val connectGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED
            val scanGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
            if (connectGranted && scanGranted) onScanPrinters()
            else bluetoothPermissionLauncher.launch(arrayOf(Manifest.permission.BLUETOOTH_CONNECT, Manifest.permission.BLUETOOTH_SCAN))
        } else {
            onScanPrinters()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
    ) {
        TopAppBar(
            title = strings.tabSettings,
            scrollBehavior = scrollBehavior,
            color = MiuixTheme.colorScheme.background
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            // ── Group 1: Warehouse Identity ──
            item {
                SmallTitle(text = strings.warehouseNameLabel)
                Card(insideMargin = PaddingValues(horizontal = 14.dp, vertical = 12.dp)) {
                    TextField(
                        value = localWarehouseName,
                        onValueChange = {
                            localWarehouseName = it
                            onSellerNameChange(it)
                        },
                        label = strings.warehouseNamePlaceholder,
                        backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // ── Group 2: Display, Language & Accent (Pure HyperOS grouped Card) ──
            item {
                SmallTitle(text = strings.appearanceSectionTitle)
                Card(insideMargin = PaddingValues(0.dp)) {
                    SuperDropdown(
                        title = strings.themeModeTitle,
                        items = listOf(strings.themeSystem, strings.themeLight, strings.themeDark),
                        selectedIndex = ThemeMode.entries.indexOf(selectedThemeMode),
                        onSelectedIndexChange = { idx -> onSelectThemeMode(ThemeMode.entries[idx]) }
                    )
                    MiuixInsetDivider()
                    SuperDropdown(
                        title = strings.languageTitle,
                        items = AppLanguage.entries.map { it.nativeLabel },
                        selectedIndex = AppLanguage.entries.indexOf(selectedLanguage),
                        onSelectedIndexChange = { idx -> onSelectLanguage(AppLanguage.entries[idx]) }
                    )
                    MiuixInsetDivider()
                    SuperDropdown(
                        title = strings.displayScaleTitle,
                        summary = strings.displayScaleDesc,
                        items = listOf(
                            strings.scaleCompact,
                            strings.scaleNormal,
                            strings.scaleLarge,
                            strings.scaleExtraLarge
                        ),
                        selectedIndex = AppDisplayScale.entries.indexOf(selectedDisplayScale),
                        onSelectedIndexChange = { idx -> onSelectDisplayScale(AppDisplayScale.entries[idx]) }
                    )
                    MiuixInsetDivider()
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = strings.colorPaletteTitle,
                            style = MiuixTheme.textStyles.headline2,
                            color = MiuixTheme.colorScheme.onSurface
                        )
                        HyperOsPaletteSwatches(
                            selectedPalette = selectedPalette,
                            onSelectColorPalette = onSelectColorPalette
                        )
                    }
                    MiuixInsetDivider()
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.displayScalePreviewSample,
                            style = MiuixTheme.textStyles.body2,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f).padding(end = 10.dp)
                        )
                        Text(
                            text = "${ArabicNumerals.formatMoney(15000.0, eastern)} ${strings.currencyShort}",
                            style = MiuixTheme.textStyles.headline2,
                            fontWeight = FontWeight.Bold,
                            color = MiuixTheme.colorScheme.primary
                        )
                    }
                }
            }

            // ── Group 3: Printing & Telegram (Clean HyperOS SuperArrow list) ──
            item {
                val currentPrinter = pairedPrinters.find { it.address == selectedPrinterMac }
                val printerSummary = if (!printerEnabled) {
                    strings.printerDisabledStatus
                } else {
                    currentPrinter?.name ?: strings.noPrinterSelected
                }
                val telegramSummary = if (telegramBotToken.isNotBlank() && telegramChatId.isNotBlank()) {
                    if (telegramAutoSend) strings.telegramAutoSend else strings.sentBadge
                } else "—"
                val designSummary = "${receiptDesignConfig.paperWidth} · ${ArabicNumerals.localizeDigits(receiptDesignConfig.headerFontSize, eastern)}"

                SmallTitle(text = strings.printerSectionTitle)
                Card(insideMargin = PaddingValues(0.dp)) {
                    // Printer expandable HyperOS row
                    SuperArrow(
                        title = strings.printerSectionTitle,
                        rightText = printerSummary,
                        onClick = {
                            showPrinterConfig = !showPrinterConfig
                            if (showPrinterConfig) requestAndScanPrinters()
                        }
                    )
                    AnimatedVisibility(
                        visible = showPrinterConfig,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(0.dp)
                        ) {
                            MiuixInsetDivider()
                            SuperSwitch(
                                title = strings.printerEnabledLabel,
                                checked = printerEnabled,
                                onCheckedChange = onPrinterEnabledChange
                            )
                            AnimatedVisibility(
                                visible = printerEnabled,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    MiuixInsetDivider()
                                    val printerNames = if (pairedPrinters.isEmpty()) listOf(strings.noPrintersFound) else pairedPrinters.map { "${it.name} (${it.address})" }
                                    val printerIdx = pairedPrinters.indexOfFirst { it.address == selectedPrinterMac }.coerceAtLeast(0)
                                    SuperDropdown(
                                        title = strings.scanPrinters,
                                        items = printerNames,
                                        selectedIndex = printerIdx,
                                        enabled = pairedPrinters.isNotEmpty(),
                                        onSelectedIndexChange = { idx ->
                                            pairedPrinters.getOrNull(idx)?.let(onSelectPrinter)
                                        }
                                    )
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 12.dp),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Button(
                                            onClick = { requestAndScanPrinters() },
                                            cornerRadius = 14.dp,
                                            minHeight = 44.dp,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MiuixTheme.colorScheme.onSecondary, modifier = Modifier.size(16.dp))
                                            Text(" ${strings.scanPrinters}", style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Button(
                                            onClick = onTestPrint,
                                            colors = ButtonDefaults.buttonColorsPrimary(),
                                            cornerRadius = 14.dp,
                                            minHeight = 44.dp,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Rounded.Print, contentDescription = null, tint = MiuixTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
                                            Text(" ${strings.testPrintBtn}", style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onPrimary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    MiuixInsetDivider()

                    // Receipt Design expandable HyperOS row
                    SuperArrow(
                        title = strings.receiptDesignTitle,
                        rightText = designSummary,
                        onClick = { showReceiptDesign = !showReceiptDesign }
                    )
                    AnimatedVisibility(
                        visible = showReceiptDesign,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MiuixInsetDivider()
                            SuperDropdown(
                                title = strings.paperWidthLabel,
                                items = listOf("58mm", "80mm"),
                                selectedIndex = if (receiptDesignConfig.paperWidth == "80mm") 1 else 0,
                                onSelectedIndexChange = { idx -> onPaperWidthChange(if (idx == 1) "80mm" else "58mm") }
                            )
                            MiuixInsetDivider()
                            val sizes = listOf(20, 24, 28)
                            SuperDropdown(
                                title = strings.headerSizeLabel,
                                items = sizes.map { ArabicNumerals.localizeDigits(it, eastern) },
                                selectedIndex = sizes.indexOf(receiptDesignConfig.headerFontSize).coerceAtLeast(0),
                                onSelectedIndexChange = { idx -> onHeaderFontSizeChange(sizes[idx]) }
                            )
                            MiuixInsetDivider()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(strings.feedLinesLabel, style = MiuixTheme.textStyles.headline2, color = MiuixTheme.colorScheme.onSurface)
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    IconButton(
                                        onClick = { if (receiptDesignConfig.feedLines > 0) onFeedLinesChange(receiptDesignConfig.feedLines - 1) },
                                        backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                        cornerRadius = 10.dp,
                                        minWidth = 36.dp,
                                        minHeight = 36.dp
                                    ) { Icon(Icons.Rounded.Remove, contentDescription = null, tint = MiuixTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp)) }
                                    Text(
                                        ArabicNumerals.localizeDigits(receiptDesignConfig.feedLines, eastern),
                                        style = MiuixTheme.textStyles.headline1,
                                        fontWeight = FontWeight.Bold,
                                        color = MiuixTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = { if (receiptDesignConfig.feedLines < 8) onFeedLinesChange(receiptDesignConfig.feedLines + 1) },
                                        backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                        cornerRadius = 10.dp,
                                        minWidth = 36.dp,
                                        minHeight = 36.dp
                                    ) { Icon(Icons.Rounded.Add, contentDescription = null, tint = MiuixTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp)) }
                                }
                            }
                            MiuixInsetDivider()
                            SuperSwitch(title = strings.toggleShowReceiptNumber, checked = receiptDesignConfig.showReceiptNumber, onCheckedChange = onShowReceiptNumberChange)
                            MiuixInsetDivider()
                            SuperSwitch(title = strings.toggleShowDate, checked = receiptDesignConfig.showDate, onCheckedChange = onShowDateChange)
                            MiuixInsetDivider()
                            SuperSwitch(title = strings.toggleShowSeller, checked = receiptDesignConfig.showSeller, onCheckedChange = onShowSellerChange)
                            MiuixInsetDivider()
                            SuperSwitch(title = strings.toggleShowWeight, checked = receiptDesignConfig.showWeight, onCheckedChange = onShowWeightChange)
                            MiuixInsetDivider()
                            SuperSwitch(title = strings.toggleShowPieces, checked = receiptDesignConfig.showPieces, onCheckedChange = onShowPiecesChange)
                            MiuixInsetDivider()
                            SuperSwitch(title = strings.toggleAutoCut, checked = receiptDesignConfig.autoCut, onCheckedChange = onAutoCutChange)
                            MiuixInsetDivider()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TextField(
                                    value = localFooterText,
                                    onValueChange = { localFooterText = it; onCustomFooterChange(it) },
                                    label = strings.customFooterLabel,
                                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    strings.livePreviewLabel,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )

                                ThermalReceiptPreview(
                                    sellerName = sellerName,
                                    customerName = customerName,
                                    config = receiptDesignConfig,
                                    invoiceItems = invoiceItems,
                                    materials = materials,
                                    footerText = localFooterText,
                                    modifier = Modifier
                                        .fillMaxWidth(if (receiptDesignConfig.paperWidth == "80mm") 1f else 0.88f)
                                        .align(Alignment.CenterHorizontally)
                                )

                                Button(
                                    onClick = onTestPrint,
                                    colors = ButtonDefaults.buttonColorsPrimary(),
                                    cornerRadius = 14.dp,
                                    minHeight = 46.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(strings.testPrintDesignBtn, style = MiuixTheme.textStyles.button, color = MiuixTheme.colorScheme.onPrimary)
                                }
                            }
                        }
                    }

                    MiuixInsetDivider()

                    // Telegram Bot expandable HyperOS row
                    SuperArrow(
                        title = strings.telegramSectionTitle,
                        rightText = telegramSummary,
                        onClick = { showTelegramConfig = !showTelegramConfig }
                    )
                    AnimatedVisibility(
                        visible = showTelegramConfig,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            MiuixInsetDivider()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                TextField(
                                    value = localBotToken,
                                    onValueChange = { localBotToken = it; onTelegramBotTokenChange(it) },
                                    label = strings.telegramBotToken,
                                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                    visualTransformation = if (showToken) VisualTransformation.None else PasswordVisualTransformation(),
                                    trailingIcon = {
                                        IconButton(onClick = { showToken = !showToken }, minWidth = 38.dp, minHeight = 38.dp) {
                                            Icon(
                                                if (showToken) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                                contentDescription = strings.toggleTokenVisibility,
                                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    },
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                TextField(
                                    value = localChatId,
                                    onValueChange = { localChatId = it; onTelegramChatIdChange(it) },
                                    label = strings.telegramChatId,
                                    backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            MiuixInsetDivider()
                            SuperSwitch(
                                title = strings.telegramAutoSend,
                                checked = telegramAutoSend,
                                onCheckedChange = onTelegramAutoSendChange
                            )
                            Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                                Button(
                                    onClick = onTestTelegram,
                                    colors = ButtonDefaults.buttonColors(
                                        color = MiuixTheme.colorScheme.tertiaryContainer,
                                        disabledColor = MiuixTheme.colorScheme.tertiaryContainer.copy(alpha = 0.5f)
                                    ),
                                    cornerRadius = 14.dp,
                                    minHeight = 44.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Icon(AppIcons.Telegram, contentDescription = null, tint = MiuixTheme.colorScheme.onTertiaryContainer, modifier = Modifier.size(17.dp))
                                        Text(strings.telegramTestBtn, style = MiuixTheme.textStyles.button, color = MiuixTheme.colorScheme.onTertiaryContainer)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // ── Group 4: About (Authentic HyperOS "My Device / About App" card) ──
            item {
                SmallTitle(text = strings.aboutVersionLabel)
                Card(insideMargin = PaddingValues(0.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ZhmyrarLogo(
                            size = 44.dp,
                            contentDescription = strings.appName
                        )
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = strings.appName,
                                style = MiuixTheme.textStyles.headline1,
                                fontWeight = FontWeight.Bold,
                                color = MiuixTheme.colorScheme.onSurface
                            )
                            Text(
                                text = strings.aboutAppDesc,
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    MiuixInsetDivider()
                    HyperOsInfoRow(label = strings.aboutVersionLabel, value = BuildConfig.VERSION_NAME)
                    MiuixInsetDivider()
                    HyperOsInfoRow(label = strings.aboutDeviceLabel, value = deviceInfo)
                }
            }

            // ── Exit App (HyperOS "Sign Out"-style single centered Card) ──
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(0.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onExitApp)
                            .padding(vertical = 15.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.exitApp,
                            style = MiuixTheme.textStyles.headline1,
                            fontWeight = FontWeight.Medium,
                            color = semantic.danger
                        )
                    }
                }
            }

            // ── EPU Bologna-style Developer Credit Card & Social Links Row ──
            item {
                Spacer(modifier = Modifier.height(14.dp))
                DeveloperCreditCard()
            }

            item {
                DeveloperSocialLinksRow()
            }
        }
    }
}

@Composable
private fun HyperOsInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MiuixTheme.textStyles.headline2,
            color = MiuixTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            style = MiuixTheme.textStyles.body2,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 12.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HyperOsPaletteSwatches(
    selectedPalette: AppColorPalette,
    onSelectColorPalette: (AppColorPalette) -> Unit
) {
    val strings = LocalAppStrings.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        AppColorPalette.entries.forEach { palette ->
            val selected = selectedPalette == palette
            val swatchColor = if (palette == AppColorPalette.DYNAMIC) {
                MiuixTheme.colorScheme.primary
            } else {
                palette.swatchColor
            }
            val label = when (palette) {
                AppColorPalette.DYNAMIC -> strings.paletteDynamic
                AppColorPalette.INDIGO -> strings.paletteIndigo
                AppColorPalette.NAVY -> strings.paletteNavy
                AppColorPalette.AMOLED -> strings.paletteAmoled
                AppColorPalette.YIN_YANG -> strings.paletteYinYang
                AppColorPalette.EMERALD -> strings.paletteEmerald
                AppColorPalette.TEAL -> strings.paletteTeal
                AppColorPalette.AMETHYST -> strings.paletteAmethyst
                AppColorPalette.ROSE -> strings.paletteRose
                AppColorPalette.SUNSET -> strings.paletteSunset
            }
            Column(
                modifier = Modifier
                    .clip(SmoothRoundedCornerShape(10.dp))
                    .clickable { onSelectColorPalette(palette) }
                    .padding(horizontal = 4.dp, vertical = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .then(
                            if (selected) Modifier.border(2.dp, MiuixTheme.colorScheme.onSurface, CircleShape).padding(3.dp)
                            else Modifier
                        )
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (palette == AppColorPalette.YIN_YANG) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .border(0.75.dp, MiuixTheme.colorScheme.outline, CircleShape)
                        ) {
                            Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color.Black))
                            Box(modifier = Modifier.weight(1f).fillMaxSize().background(Color.White))
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(swatchColor)
                        )
                    }
                    if (selected && palette != AppColorPalette.YIN_YANG) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = label,
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
                Text(
                    text = label,
                    style = MiuixTheme.textStyles.footnote2,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                    color = if (selected) MiuixTheme.colorScheme.onSurface else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ThermalReceiptPreview(
    sellerName: String,
    customerName: String,
    config: ReceiptDesignConfig,
    invoiceItems: List<InvoiceItem>,
    materials: List<MaterialItem>,
    footerText: String,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val eastern = strings.useEasternDigits

    val rows = remember(invoiceItems, materials, strings) {
        if (invoiceItems.isNotEmpty()) {
            invoiceItems.map { item ->
                val name = if (item.materialId != "custom") {
                    item.customName.ifBlank { materials.find { it.id == item.materialId }?.name ?: strings.customMaterial }
                } else {
                    item.customName.ifBlank { strings.customMaterial }
                }
                Triple(name, item.unit == "piece", item.numericWeight) to (item.numericPrice to item.totalAmount)
            }
        } else {
            listOf(
                Triple(strings.sampleItem1, false, 20.0) to (2500.0 to 50000.0),
                Triple(strings.sampleItem2, true, 5.0) to (4000.0 to 20000.0),
                Triple(strings.sampleItem3, false, 10.0) to (1800.0 to 18000.0)
            )
        }
    }
    val totalKg = rows.filter { !it.first.second }.sumOf { it.first.third }
    val totalPcs = rows.filter { it.first.second }.sumOf { it.first.third }
    val grandTotal = rows.sumOf { it.second.second }

    Surface(
        shape = SmoothRoundedCornerShape(12.dp),
        color = Color.White,
        shadowElevation = 2f,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = sellerName.ifBlank { strings.warehouseDefault },
                fontWeight = FontWeight.Black,
                fontSize = (config.headerFontSize * 0.72f).sp,
                color = Color.Black,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = if (config.showReceiptNumber) "${strings.receiptTitle} · #${ArabicNumerals.localizeDigits(1001, eastern)}" else strings.receiptTitle,
                fontSize = 11.sp,
                color = Color.DarkGray,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            if (config.showDate) {
                Text(
                    text = "${strings.dateTimeLabel}: ${ArabicNumerals.localizeDigits("2026/12/30 - 02:30 PM", eastern)}",
                    fontSize = 10.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            if (config.showSeller) {
                Text(
                    text = "${strings.sellerLabel}: ${customerName.ifBlank { if (invoiceItems.isEmpty()) strings.sampleSellerName else strings.generalSeller }}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            HorizontalDivider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
            rows.forEachIndexed { idx, (meta, money) ->
                val unit = if (meta.second) strings.unitPieceShort else strings.unitKgShort
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${ArabicNumerals.localizeDigits(idx + 1, eastern)}. ${meta.first}", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 11.sp)
                    Text("${ArabicNumerals.formatMoney(money.second, eastern)} ${strings.currencyShort}", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 11.sp)
                }
                Text(
                    "${ArabicNumerals.formatQuantity(meta.third, eastern)} $unit × ${ArabicNumerals.formatMoney(money.first, eastern)} ${strings.currency}",
                    color = Color.DarkGray,
                    fontSize = 10.sp
                )
            }
            HorizontalDivider(color = Color.Black, thickness = 1.dp, modifier = Modifier.padding(vertical = 4.dp))
            if (config.showWeight && totalKg > 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${strings.totalWeight}:", color = Color.Black, fontSize = 11.sp)
                    Text("${ArabicNumerals.formatQuantity(totalKg, eastern)} ${strings.unitKgShort}", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            if (config.showPieces && totalPcs > 0) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${strings.totalPieces}:", color = Color.Black, fontSize = 11.sp)
                    Text("${ArabicNumerals.formatQuantity(totalPcs, eastern)} ${strings.unitPieceShort}", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("${strings.grandTotal}:", fontWeight = FontWeight.Black, color = Color.Black, fontSize = 13.sp)
                Text("${ArabicNumerals.formatMoney(grandTotal, eastern)} ${strings.currency}", fontWeight = FontWeight.Black, color = Color.Black, fontSize = 13.sp)
            }
            if (footerText.isNotBlank()) {
                HorizontalDivider(color = Color.Gray, thickness = 0.5.dp, modifier = Modifier.padding(vertical = 4.dp))
                Text(footerText, fontSize = 10.sp, color = Color.DarkGray, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
