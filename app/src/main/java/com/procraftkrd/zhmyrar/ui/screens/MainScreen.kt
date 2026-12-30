package com.procraftkrd.zhmyrar.ui.screens

import android.app.Activity
import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.CancellationException
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import com.procraftkrd.zhmyrar.ui.components.AppTab
import com.procraftkrd.zhmyrar.ui.components.BottomNavigationBar
import com.procraftkrd.zhmyrar.ui.components.ConfirmDialog
import com.procraftkrd.zhmyrar.ui.components.CustomNumpadSheet
import com.procraftkrd.zhmyrar.ui.components.EditMaterialDialog
import com.procraftkrd.zhmyrar.ui.components.GrandTotalBar
import com.procraftkrd.zhmyrar.ui.components.ReceiptBottomSheet
import com.procraftkrd.zhmyrar.ui.components.TopHeader
import com.procraftkrd.zhmyrar.ui.i18n.AppLanguage
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.AppColorPalette
import com.procraftkrd.zhmyrar.ui.theme.AppDisplayScale
import com.procraftkrd.zhmyrar.ui.theme.ThemeMode
import com.procraftkrd.zhmyrar.viewmodel.MainViewModel
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun MainScreen(
    viewModel: MainViewModel = viewModel()
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    val calculatorListState = rememberLazyListState()

    val currentTab by viewModel.currentTab.collectAsState()
    val materials by viewModel.materials.collectAsState()
    val invoiceItems by viewModel.invoiceItems.collectAsState()
    val savedReceipts by viewModel.savedReceipts.collectAsState()
    val activeCategory by viewModel.activeCategoryFilter.collectAsState()
    val collapsedCategories by viewModel.collapsedCategories.collectAsState()
    val searchQuery by viewModel.materialSearchQuery.collectAsState()
    val colorPaletteKey by viewModel.colorPaletteKey.collectAsState()
    val themeModeKey by viewModel.themeMode.collectAsState()
    val languageCode by viewModel.languageCode.collectAsState()
    val displayScaleKey by viewModel.displayScaleKey.collectAsState()
    val totalAmount by viewModel.totalAmount.collectAsState()
    val customerName by viewModel.customerName.collectAsState()

    val sellerName by viewModel.sellerName.collectAsState()
    val telegramBotToken by viewModel.telegramBotToken.collectAsState()
    val telegramChatId by viewModel.telegramChatId.collectAsState()
    val telegramAutoSend by viewModel.telegramAutoSend.collectAsState()
    val printerEnabled by viewModel.printerEnabled.collectAsState()
    val selectedPrinterMac by viewModel.selectedPrinterMac.collectAsState()
    val pairedPrinters by viewModel.pairedPrinters.collectAsState()
    val receiptDesignConfig by viewModel.receiptDesignConfig.collectAsState()

    val isNumpadOpen by viewModel.isNumpadOpen.collectAsState()
    val numpadTargetMaterial by viewModel.numpadTargetMaterial.collectAsState()
    val numpadEditingItem by viewModel.numpadEditingItem.collectAsState()
    val isCustomNumpad by viewModel.isCustomNumpad.collectAsState()

    val isReceiptBottomSheetOpen by viewModel.isReceiptBottomSheetOpen.collectAsState()
    val currentReceiptNumber by viewModel.currentReceiptNumber.collectAsState()

    val editingMaterialTemplate by viewModel.editingMaterialTemplate.collectAsState()
    val confirmDialogState by viewModel.confirmDialogState.collectAsState()

    val availableCategories = remember(materials) {
        materials.map { it.category.ifBlank { "گشتی" } }.distinct()
    }

    // Full Android 14/15 Predictive Back Gesture with live scale/slide preview
    val backProgress = remember { Animatable(0f) }
    var backEdge by remember { mutableIntStateOf(BackEventCompat.EDGE_LEFT) }
    var suppressNextTabTransition by remember { mutableStateOf(false) }

    LaunchedEffect(currentTab) {
        if (suppressNextTabTransition && currentTab == AppTab.CALCULATOR) {
            backProgress.snapTo(0f)
            androidx.compose.runtime.withFrameNanos { }
            suppressNextTabTransition = false
        }
    }

    val shouldInterceptBack = confirmDialogState != null ||
        editingMaterialTemplate != null ||
        isReceiptBottomSheetOpen ||
        isNumpadOpen ||
        (currentTab == AppTab.MATERIALS && searchQuery.isNotEmpty()) ||
        currentTab != AppTab.CALCULATOR

    val isPreviewingTabBack = confirmDialogState == null &&
        editingMaterialTemplate == null &&
        !isReceiptBottomSheetOpen &&
        !isNumpadOpen &&
        !(currentTab == AppTab.MATERIALS && searchQuery.isNotEmpty()) &&
        currentTab != AppTab.CALCULATOR

    PredictiveBackHandler(enabled = shouldInterceptBack) { progressFlow ->
        try {
            progressFlow.collect { event ->
                backEdge = event.swipeEdge
                backProgress.snapTo(event.progress)
            }
            when {
                confirmDialogState != null -> {
                    backProgress.snapTo(0f)
                    viewModel.closeConfirmDialog()
                }
                editingMaterialTemplate != null -> {
                    backProgress.snapTo(0f)
                    viewModel.closeEditTemplate()
                }
                isReceiptBottomSheetOpen -> {
                    backProgress.snapTo(0f)
                    viewModel.closeReceiptBottomSheet()
                }
                isNumpadOpen -> {
                    backProgress.snapTo(0f)
                    viewModel.closeNumpad()
                }
                currentTab == AppTab.MATERIALS && searchQuery.isNotEmpty() -> {
                    backProgress.snapTo(0f)
                    viewModel.clearMaterialSearch()
                }
                currentTab != AppTab.CALCULATOR -> {
                    // Finish the predictive back animation smoothly to 1.0f before committing
                    // the tab switch so releasing never abruptly disappears.
                    val remaining = (1f - backProgress.value).coerceIn(0f, 1f)
                    val finishDuration = (remaining * 220f).toInt().coerceIn(85, 220)
                    backProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = finishDuration, easing = FastOutSlowInEasing)
                    )
                    suppressNextTabTransition = true
                    viewModel.switchTab(AppTab.CALCULATOR)
                    // backProgress resets atomically in LaunchedEffect(currentTab) once CALCULATOR commits
                }
            }
        } catch (_: CancellationException) {
            backProgress.animateTo(0f, spring(dampingRatio = 0.78f, stiffness = 500f))
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.background)
    ) {
        Scaffold(
            containerColor = MiuixTheme.colorScheme.background,
            bottomBar = {
                BottomNavigationBar(
                    currentTab = currentTab,
                    onTabSelected = { viewModel.switchTab(it) },
                    transitionTargetTab = if (isPreviewingTabBack && !suppressNextTabTransition) AppTab.CALCULATOR else null,
                    transitionProgress = if (isPreviewingTabBack && !suppressNextTabTransition) backProgress.value else 0f,
                    snapActiveState = suppressNextTabTransition
                )
            }
        ) { paddingValues ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(bottom = paddingValues.calculateBottomPadding()),
                contentAlignment = Alignment.TopCenter
            ) {
                val showBackPeek by remember(isPreviewingTabBack) {
                    derivedStateOf { isPreviewingTabBack && !suppressNextTabTransition && backProgress.value > 0.01f }
                }

                // Real destination screen rendered live underneath in the EXACT same coordinate space
                // as the real Calculator tab (so releasing causes ZERO layout/inset jump or flinch!).
                if (showBackPeek) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .widthIn(max = 840.dp)
                            .graphicsLayer {
                                val p = backProgress.value
                                val bgScale = 0.94f + (0.06f * p)
                                scaleX = bgScale
                                scaleY = bgScale
                                alpha = 0.72f + (0.28f * p)
                            }
                    ) {
                        TopHeader(
                            subtitle = strings.appSubtitle,
                            showClearBtn = invoiceItems.isNotEmpty(),
                            clearContentDescription = strings.clearCartTitle,
                            onClearClick = {}
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            CalculatorScreen(
                                materials = materials,
                                invoiceItems = invoiceItems,
                                customerName = customerName,
                                onCustomerNameChange = {},
                                activeCategory = activeCategory,
                                listState = calculatorListState,
                                onCategorySelected = {},
                                onMaterialClick = {},
                                onCustomMaterialClick = {},
                                onEditCartItem = {},
                                onDeleteCartItem = {}
                            )
                        }
                        GrandTotalBar(
                            totalAmount = totalAmount,
                            itemCount = invoiceItems.size,
                            onClick = {}
                        )
                    }
                }

                val layoutDirection = LocalLayoutDirection.current
                val isRtl = layoutDirection == LayoutDirection.Rtl

                // Crisp directional HyperOS slide+fade tab transition (zero alpha ghosting;
                // bypassed automatically during an active predictive back swipe).
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .widthIn(max = 840.dp)
                        .graphicsLayer {
                            if (showBackPeek) {
                                val p = backProgress.value
                                val s = 1f - (p * 0.14f)
                                scaleX = s
                                scaleY = s
                                val dir = if (backEdge == BackEventCompat.EDGE_LEFT) 1f else -1f
                                translationX = dir * p * 120.dp.toPx()
                                // Quadratic fade-out reaches pure 0f cleanly at p = 1f for a seamless handoff
                                alpha = (1f - (p * p)).coerceIn(0f, 1f)
                            }
                        }
                        .then(
                            if (showBackPeek) {
                                val r = 24.dp
                                Modifier
                                    .shadow(elevation = 12.dp, shape = SmoothRoundedCornerShape(r))
                                    .clip(SmoothRoundedCornerShape(r))
                                    .background(MiuixTheme.colorScheme.background)
                            } else Modifier
                        )
                ) {
                    if (suppressNextTabTransition) {
                        // Bypass AnimatedContent completely on predictive-back commit so the outgoing
                        // tab is unmounted immediately and can NEVER flash for even 1 frame on release.
                        Column(modifier = Modifier.fillMaxSize()) {
                            TopHeader(
                                subtitle = strings.appSubtitle,
                                showClearBtn = invoiceItems.isNotEmpty(),
                                clearContentDescription = strings.clearCartTitle,
                                onClearClick = { viewModel.confirmClearCart() }
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                CalculatorScreen(
                                    materials = materials,
                                    invoiceItems = invoiceItems,
                                    customerName = customerName,
                                    onCustomerNameChange = { viewModel.setCustomerName(it) },
                                    activeCategory = activeCategory,
                                    listState = calculatorListState,
                                    onCategorySelected = { viewModel.setCategoryFilter(it) },
                                    onMaterialClick = { viewModel.openNumpadForMaterial(it) },
                                    onCustomMaterialClick = { viewModel.openNumpadForCustom() },
                                    onEditCartItem = { viewModel.openNumpadForEditItem(it) },
                                    onDeleteCartItem = { viewModel.confirmDeleteCartItem(it) }
                                )
                            }
                            GrandTotalBar(
                                totalAmount = totalAmount,
                                itemCount = invoiceItems.size,
                                onClick = { viewModel.openReceiptBottomSheet() }
                            )
                        }
                    } else {
                    AnimatedContent(
                        targetState = currentTab,
                        transitionSpec = {
                            if (showBackPeek || initialState == targetState) {
                                EnterTransition.None togetherWith ExitTransition.None
                            } else {
                                val movingForward = targetState.index > initialState.index
                                val dirSign = if (isRtl) -1 else 1
                                val offsetMultiplier = if (movingForward) dirSign else -dirSign

                                (slideInHorizontally(
                                    animationSpec = tween(durationMillis = 240, easing = FastOutSlowInEasing)
                                ) { width -> (width * 0.12f * offsetMultiplier).toInt() } +
                                    fadeIn(
                                        animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing)
                                    )) togetherWith (
                                    slideOutHorizontally(
                                        animationSpec = tween(durationMillis = 190, easing = FastOutSlowInEasing)
                                    ) { width -> (-width * 0.08f * offsetMultiplier).toInt() } +
                                        fadeOut(
                                            animationSpec = tween(durationMillis = 110, easing = FastOutSlowInEasing)
                                        )
                                    )
                            }
                        },
                        label = "hyperOsTabTransition"
                    ) { tab ->
                        when (tab) {
                        AppTab.CALCULATOR -> Column(modifier = Modifier.fillMaxSize()) {
                            TopHeader(
                                subtitle = strings.appSubtitle,
                                showClearBtn = invoiceItems.isNotEmpty(),
                                clearContentDescription = strings.clearCartTitle,
                                onClearClick = { viewModel.confirmClearCart() }
                            )
                            Box(modifier = Modifier.weight(1f)) {
                                CalculatorScreen(
                                    materials = materials,
                                    invoiceItems = invoiceItems,
                                    customerName = customerName,
                                    onCustomerNameChange = { viewModel.setCustomerName(it) },
                                    activeCategory = activeCategory,
                                    listState = calculatorListState,
                                    onCategorySelected = { viewModel.setCategoryFilter(it) },
                                    onMaterialClick = { viewModel.openNumpadForMaterial(it) },
                                    onCustomMaterialClick = { viewModel.openNumpadForCustom() },
                                    onEditCartItem = { viewModel.openNumpadForEditItem(it) },
                                    onDeleteCartItem = { viewModel.confirmDeleteCartItem(it) }
                                )
                            }
                            GrandTotalBar(
                                totalAmount = totalAmount,
                                itemCount = invoiceItems.size,
                                onClick = { viewModel.openReceiptBottomSheet() }
                            )
                        }

                        AppTab.MATERIALS -> MaterialsScreen(
                            materials = materials,
                            collapsedCategories = collapsedCategories,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { viewModel.setMaterialSearchQuery(it) },
                            onClearSearch = { viewModel.clearMaterialSearch() },
                            onToggleCategoryCollapse = { viewModel.toggleCategoryCollapse(it) },
                            onAddMaterial = { name, cat, unit, price ->
                                viewModel.addMaterial(name, cat, unit, price)
                            },
                            onEditMaterial = { viewModel.openEditTemplate(it) },
                            onDeleteMaterial = { viewModel.confirmDeleteMaterial(it) },
                            onReorderMaterials = { viewModel.updateMaterialsOrder(it) },
                            onHaptic = { viewModel.hapticManager.lightClick() }
                        )

                        AppTab.HISTORY -> HistoryScreen(
                            receipts = savedReceipts,
                            onDeleteReceipt = { viewModel.deleteArchivedReceipt(it) },
                            onClearAllHistory = { viewModel.clearAllArchivedReceipts() },
                            onSendTelegram = { receipt, items ->
                                viewModel.sendArchivedReceiptToTelegram(receipt, items)
                            },
                            onPrintReceipt = { receipt, items ->
                                viewModel.printArchivedReceipt(receipt, items)
                            },
                            onHaptic = { viewModel.hapticManager.lightClick() }
                        )

                        AppTab.SETTINGS -> SettingsScreen(
                            selectedPalette = AppColorPalette.fromKey(colorPaletteKey),
                            selectedThemeMode = ThemeMode.fromKey(themeModeKey),
                            selectedLanguage = AppLanguage.fromCode(languageCode),
                            selectedDisplayScale = AppDisplayScale.fromKey(displayScaleKey),
                            deviceInfo = viewModel.deviceInfo,
                            sellerName = sellerName,
                            telegramBotToken = telegramBotToken,
                            telegramChatId = telegramChatId,
                            telegramAutoSend = telegramAutoSend,
                            pairedPrinters = pairedPrinters,
                            printerEnabled = printerEnabled,
                            selectedPrinterMac = selectedPrinterMac,
                            receiptDesignConfig = receiptDesignConfig,
                            invoiceItems = invoiceItems,
                            materials = materials,
                            customerName = customerName,
                            onSelectColorPalette = { viewModel.setColorPalette(it.storageKey) },
                            onSelectThemeMode = { viewModel.setThemeMode(it.storageKey) },
                            onSelectLanguage = { viewModel.setAppLanguage(it) },
                            onSelectDisplayScale = { viewModel.setDisplayScale(it.storageKey) },
                            onSellerNameChange = { viewModel.setSellerName(it) },
                            onTelegramBotTokenChange = { viewModel.setTelegramBotToken(it) },
                            onTelegramChatIdChange = { viewModel.setTelegramChatId(it) },
                            onTelegramAutoSendChange = { viewModel.setTelegramAutoSend(it) },
                            onTestTelegram = { viewModel.testTelegramConnection() },
                            onPrinterEnabledChange = { viewModel.setPrinterEnabled(it) },
                            onSelectPrinter = { viewModel.setSelectedPrinter(it) },
                            onScanPrinters = { viewModel.scanPairedPrinters() },
                            onTestPrint = { viewModel.testPrinter() },
                            onPaperWidthChange = { viewModel.setPrinterPaperWidth(it) },
                            onHeaderFontSizeChange = { viewModel.setPrinterHeaderFontSize(it) },
                            onShowDateChange = { viewModel.setPrinterShowDate(it) },
                            onShowReceiptNumberChange = { viewModel.setPrinterShowReceiptNumber(it) },
                            onShowSellerChange = { viewModel.setPrinterShowSeller(it) },
                            onShowWeightChange = { viewModel.setPrinterShowWeight(it) },
                            onShowPiecesChange = { viewModel.setPrinterShowPieces(it) },
                            onCustomFooterChange = { viewModel.setPrinterCustomFooter(it) },
                            onAutoCutChange = { viewModel.setPrinterAutoCut(it) },
                            onFeedLinesChange = { viewModel.setPrinterFeedLines(it) },
                            onExitApp = { (context as? Activity)?.finishAffinity() }
                        )
                        }
                    }
                    }
                }
            }
        }
    }

    if (isNumpadOpen) {
        CustomNumpadSheet(
            targetMaterial = numpadTargetMaterial,
            editingItem = numpadEditingItem,
            isCustomMaterial = isCustomNumpad,
            onDismiss = { viewModel.closeNumpad() },
            onSave = { viewModel.saveNumpadItem(it) },
            onHaptic = { viewModel.hapticManager.lightClick() }
        )
    }

    if (isReceiptBottomSheetOpen) {
        ReceiptBottomSheet(
            receiptNumber = currentReceiptNumber,
            sellerName = sellerName,
            customerName = customerName,
            items = invoiceItems,
            totalAmount = totalAmount,
            printerEnabled = printerEnabled,
            resolveItemName = { viewModel.resolveItemName(it) },
            onDismiss = { viewModel.closeReceiptBottomSheet() },
            onPrintAndSave = { viewModel.finalizeCurrentReceipt(shouldPrint = true) },
            onSaveOnly = { viewModel.finalizeCurrentReceipt(shouldPrint = false) },
            onSendTelegram = { viewModel.sendCurrentReceiptToTelegram() },
            onHaptic = { viewModel.hapticManager.lightClick() }
        )
    }

    editingMaterialTemplate?.let { mat ->
        EditMaterialDialog(
            material = mat,
            availableCategories = availableCategories,
            onDismiss = { viewModel.closeEditTemplate() },
            onSave = { viewModel.saveMaterialTemplate(it) },
            onHaptic = { viewModel.hapticManager.lightClick() }
        )
    }

    confirmDialogState?.let { state ->
        ConfirmDialog(
            title = state.title,
            message = state.message,
            confirmLabel = state.confirmLabel,
            dismissLabel = state.dismissLabel,
            neutralLabel = state.neutralLabel,
            isDestructive = state.isDestructive,
            onConfirm = state.onConfirm,
            onNeutral = state.onNeutral,
            onDismiss = { viewModel.closeConfirmDialog() },
            onHaptic = { viewModel.hapticManager.lightClick() }
        )
    }
}
