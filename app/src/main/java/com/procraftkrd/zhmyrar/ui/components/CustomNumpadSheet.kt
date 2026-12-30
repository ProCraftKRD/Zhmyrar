package com.procraftkrd.zhmyrar.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

enum class ActiveNumpadField {
    KG, PRICE
}

/**
 * Xiaomi HyperOS Calculator-inspired numeric entry sheet.
 * Pure #F7F7F7 / #000000 canvas, borderless squircle keys, crisp tabular numerals,
 * and subtle primary focus indicator.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomNumpadSheet(
    targetMaterial: MaterialItem?,
    editingItem: InvoiceItem?,
    isCustomMaterial: Boolean,
    onDismiss: () -> Unit,
    onSave: (InvoiceItem) -> Unit,
    onHaptic: () -> Unit
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current
    val eastern = strings.useEasternDigits
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val scrollState = rememberScrollState()

    val stateKey = Triple(targetMaterial?.id, editingItem?.id, isCustomMaterial)
    var activeField by remember(stateKey) { mutableStateOf(ActiveNumpadField.KG) }
    var customName by remember(stateKey) { mutableStateOf(editingItem?.customName ?: "") }
    var customNameError by remember(stateKey) { mutableStateOf(false) }
    var unit by remember(stateKey) { mutableStateOf(editingItem?.unit ?: targetMaterial?.unit ?: "kg") }
    var kgValue by remember(stateKey) { mutableStateOf(editingItem?.kg ?: "") }
    var priceValue by remember(stateKey) {
        mutableStateOf(
            editingItem?.price ?: (targetMaterial?.defaultPrice?.let {
                ArabicNumerals.formatPlainDecimal(it)
            } ?: "")
        )
    }

    val materialTitle = if (isCustomMaterial) {
        strings.customMaterial
    } else {
        editingItem?.customName?.takeIf { it.isNotBlank() } ?: targetMaterial?.name ?: ""
    }

    val numericKg = if (kgValue.isBlank()) {
        if (unit == "piece") 1.0 else 0.0
    } else {
        kgValue.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    }
    val numericPrice = priceValue.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
    val subtotal = numericKg * numericPrice
    val unitLabel = if (unit == "piece") strings.unitPieceShort else strings.unitKgShort

    fun onType(char: String) {
        onHaptic()
        val current = if (activeField == ActiveNumpadField.KG) kgValue else priceValue
        if (current.length >= 12) return
        val next = when {
            char == "." && current.contains(".") -> return
            char == "." && current.isEmpty() -> "0."
            current == "0" && char != "." -> char
            else -> current + char
        }
        if (activeField == ActiveNumpadField.KG) kgValue = next else priceValue = next
    }

    fun onBackspace() {
        onHaptic()
        if (activeField == ActiveNumpadField.KG) kgValue = kgValue.dropLast(1)
        else priceValue = priceValue.dropLast(1)
    }

    fun onClearActive() {
        onHaptic()
        if (activeField == ActiveNumpadField.KG) kgValue = "" else priceValue = ""
    }

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss,
        containerColor = MiuixTheme.colorScheme.background,
        shape = SmoothRoundedCornerShape(28.dp),
        dragHandle = {
            Box(
                modifier = Modifier
                    .padding(top = 12.dp, bottom = 6.dp)
                    .size(width = 36.dp, height = 4.dp)
                    .clip(SmoothRoundedCornerShape(2.dp))
                    .background(MiuixTheme.colorScheme.dividerLine)
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 520.dp)
                    .verticalScroll(scrollState)
                    .padding(start = 16.dp, end = 16.dp, bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clean HyperOS Sheet Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = materialTitle,
                        style = MiuixTheme.textStyles.title3,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(end = 8.dp)
                    )
                    IconButton(
                        onClick = onDismiss,
                        minWidth = 36.dp,
                        minHeight = 36.dp
                    ) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = strings.close,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                if (isCustomMaterial) {
                    TextField(
                        value = customName,
                        onValueChange = {
                            customName = it
                            if (it.isNotBlank()) customNameError = false
                        },
                        label = strings.customNamePrompt,
                        backgroundColor = MiuixTheme.colorScheme.surface,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (customNameError) {
                        Text(
                            text = strings.materialNameRequired,
                            style = MiuixTheme.textStyles.footnote2,
                            color = semantic.danger,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                    }

                    MiuixSegmentedToggle(
                        options = listOf(strings.unitKgLong, strings.unitPieceLong),
                        selectedIndex = if (unit == "piece") 1 else 0,
                        onSelect = { idx ->
                            onHaptic()
                            unit = if (idx == 1) "piece" else "kg"
                        }
                    )
                }

                // Dual Value Selector Cards (clean Xiaomi Calculator style)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    NumpadValueCard(
                        title = if (unit == "piece") strings.unitPieceShort else strings.weightOrQty,
                        value = ArabicNumerals.localizeDigits(kgValue.ifEmpty { if (unit == "piece") "1" else "0" }, eastern),
                        isActive = activeField == ActiveNumpadField.KG,
                        onClick = { onHaptic(); activeField = ActiveNumpadField.KG },
                        modifier = Modifier.weight(1f)
                    )
                    NumpadValueCard(
                        title = strings.unitPrice,
                        value = ArabicNumerals.localizeDigits(priceValue.ifEmpty { "0" }, eastern),
                        isActive = activeField == ActiveNumpadField.PRICE,
                        onClick = { onHaptic(); activeField = ActiveNumpadField.PRICE },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Clean Subtotal Summary Card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = strings.itemSubtotal,
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                            Text(
                                text = "${ArabicNumerals.formatQuantity(numericKg, eastern)} $unitLabel × ${ArabicNumerals.formatMoney(numericPrice, eastern)}",
                                style = MiuixTheme.textStyles.footnote2,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                            )
                        }
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = ArabicNumerals.formatMoney(subtotal, eastern),
                                style = MiuixTheme.textStyles.title2,
                                fontWeight = FontWeight.Bold,
                                color = MiuixTheme.colorScheme.primary
                            )
                            Text(
                                text = strings.currencyShort,
                                style = MiuixTheme.textStyles.footnote1,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                modifier = Modifier.padding(bottom = 3.dp)
                            )
                        }
                    }
                }

                // Tactile Borderless HyperOS 3x4 Numpad
                NumpadGrid(
                    useEasternDigits = eastern,
                    onNumberClick = { onType(it) },
                    onDotClick = { onType(".") },
                    onBackspaceClick = { onBackspace() },
                    onClearClick = { onClearActive() }
                )

                Button(
                    onClick = {
                        onHaptic()
                        if (isCustomMaterial && customName.isBlank()) {
                            customNameError = true
                            return@Button
                        }
                        val resolvedKg = kgValue.ifBlank { if (unit == "piece") "1" else "0" }
                        val resolvedPrice = ArabicNumerals.formatPlainDecimal(numericPrice).ifEmpty { "0" }
                        onSave(
                            InvoiceItem(
                                id = editingItem?.id ?: System.currentTimeMillis().toString(),
                                materialId = if (isCustomMaterial) "custom" else (targetMaterial?.id ?: "custom"),
                                customName = if (isCustomMaterial) customName.trim() else (targetMaterial?.name ?: editingItem?.customName.orEmpty()),
                                price = resolvedPrice,
                                kg = resolvedKg,
                                unit = unit,
                                history = editingItem?.history ?: emptyList(),
                                timestamp = editingItem?.timestamp ?: System.currentTimeMillis()
                            )
                        )
                    },
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    cornerRadius = 16.dp,
                    minHeight = 50.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            Icons.Rounded.Check,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            strings.save,
                            style = MiuixTheme.textStyles.button,
                            color = MiuixTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NumpadValueCard(
    title: String,
    value: String,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = SmoothRoundedCornerShape(16.dp),
        color = if (isActive) MiuixTheme.colorScheme.tertiaryContainer else MiuixTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MiuixTheme.textStyles.footnote1,
                color = if (isActive) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
            Text(
                text = value,
                style = MiuixTheme.textStyles.title2.copy(fontSize = 24.sp, fontWeight = FontWeight.Bold),
                color = if (isActive) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun NumpadGrid(
    useEasternDigits: Boolean,
    onNumberClick: (String) -> Unit,
    onDotClick: () -> Unit,
    onBackspaceClick: () -> Unit,
    onClearClick: () -> Unit
) {
    val semantic = LocalSemanticColors.current
    val rows = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf(".", "0", "bksp")
    )

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { row ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row.forEach { action ->
                    val isBackspace = action == "bksp"
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 52.dp)
                            .clip(SmoothRoundedCornerShape(16.dp))
                            .background(if (isBackspace) semantic.dangerContainer else MiuixTheme.colorScheme.surface)
                            .combinedClickable(
                                onClick = {
                                    when (action) {
                                        "bksp" -> onBackspaceClick()
                                        "." -> onDotClick()
                                        else -> onNumberClick(action)
                                    }
                                },
                                onLongClick = if (isBackspace) onClearClick else null
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBackspace) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                                contentDescription = "Backspace",
                                tint = semantic.onDangerContainer,
                                modifier = Modifier.size(21.dp)
                            )
                        } else {
                            Text(
                                text = ArabicNumerals.localizeDigits(action, useEasternDigits),
                                style = MiuixTheme.textStyles.title3.copy(fontSize = 23.sp, fontWeight = FontWeight.Medium),
                                color = MiuixTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}
