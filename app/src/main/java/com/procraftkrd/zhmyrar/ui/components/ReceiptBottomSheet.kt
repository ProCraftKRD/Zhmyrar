package com.procraftkrd.zhmyrar.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.utils.AppIcons
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import com.procraftkrd.zhmyrar.utils.TelegramService
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceiptBottomSheet(
    receiptNumber: Long,
    sellerName: String,
    customerName: String,
    items: List<InvoiceItem>,
    totalAmount: Double,
    printerEnabled: Boolean = true,
    resolveItemName: (InvoiceItem) -> String,
    onDismiss: () -> Unit,
    onPrintAndSave: () -> Unit,
    onSaveOnly: () -> Unit,
    onSendTelegram: () -> Unit,
    onHaptic: () -> Unit
) {
    val strings = LocalAppStrings.current
    val eastern = strings.useEasternDigits
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val dateFormatted = remember { SimpleDateFormat("yyyy/MM/dd · hh:mm a", Locale.getDefault()).format(Date()) }
    val totalWeightKg = remember(items) { items.filter { it.unit == "kg" }.sumOf { it.numericWeight } }
    val totalPieces = remember(items) { items.filter { it.unit == "piece" }.sumOf { it.numericWeight } }
    val resolvedItems = remember(items) { items.map { it.copy(customName = resolveItemName(it)) } }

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
                    .widthIn(max = 600.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Clean HyperOS Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(strings.receiptBreakdown, style = MiuixTheme.textStyles.title3, fontWeight = FontWeight.Bold, color = MiuixTheme.colorScheme.onBackground)
                        Text(
                            "${strings.receiptNumber}: #${ArabicNumerals.localizeDigits(receiptNumber, eastern)}",
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onBackgroundVariant
                        )
                    }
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

                // Meta Card (grouped borderless Card with inset dividers)
                Card(insideMargin = PaddingValues(0.dp)) {
                    Column {
                        if (sellerName.isNotBlank()) {
                            MetaRow(strings.warehouseLabel, sellerName)
                            MiuixInsetDivider()
                        }
                        if (customerName.isNotBlank()) {
                            MetaRow(strings.sellerLabel, customerName, highlightValue = true)
                            MiuixInsetDivider()
                        }
                        MetaRow(strings.dateTimeLabel, dateFormatted)
                    }
                }

                // Scrollable Itemized Breakdown
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp),
                    insideMargin = PaddingValues(0.dp)
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(vertical = 4.dp)
                    ) {
                        itemsIndexed(resolvedItems, key = { _, item -> item.id }) { index, item ->
                            val unitStr = if (item.unit == "piece") strings.unitPieceShort else strings.unitKgShort
                            val qtyStr = ArabicNumerals.formatQuantity(item.kg, useEasternDigits = eastern)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${ArabicNumerals.localizeDigits(index + 1, eastern)}. ${item.customName}",
                                        style = MiuixTheme.textStyles.headline2,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MiuixTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "$qtyStr $unitStr × ${ArabicNumerals.formatMoney(item.numericPrice, eastern)} ${strings.currency}",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                                Text(
                                    "${ArabicNumerals.formatMoney(item.totalAmount, eastern)} ${strings.currencyShort}",
                                    style = MiuixTheme.textStyles.headline2,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                            }
                            if (index < resolvedItems.lastIndex) {
                                MiuixInsetDivider()
                            }
                        }
                    }
                }

                // Clean Totals Summary Card
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (totalWeightKg > 0 || totalPieces > 0) {
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                if (totalWeightKg > 0) {
                                    Text(
                                        "${strings.totalWeight}: ${ArabicNumerals.formatQuantity(totalWeightKg, eastern)} ${strings.unitKgShort}",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                                if (totalPieces > 0) {
                                    Text(
                                        "${strings.totalPieces}: ${ArabicNumerals.formatQuantity(totalPieces, eastern)} ${strings.unitPieceShort}",
                                        style = MiuixTheme.textStyles.footnote1,
                                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                    )
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(strings.grandTotal, style = MiuixTheme.textStyles.headline1, color = MiuixTheme.colorScheme.onSurface)
                            Row(
                                verticalAlignment = Alignment.Bottom,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    ArabicNumerals.formatMoney(totalAmount, eastern),
                                    style = MiuixTheme.textStyles.title2,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.primary
                                )
                                Text(
                                    strings.currency,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    modifier = Modifier.padding(bottom = 3.dp)
                                )
                            }
                        }
                    }
                }

                // Secondary Actions: Save Only, Telegram, Copy
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { onHaptic(); onSaveOnly() },
                        colors = ButtonDefaults.buttonColors(
                            color = MiuixTheme.colorScheme.surface,
                            disabledColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.5f)
                        ),
                        cornerRadius = 14.dp,
                        minHeight = 44.dp,
                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, tint = MiuixTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        Text(" ${strings.saveOnly}", style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Button(
                        onClick = { onHaptic(); onSendTelegram() },
                        colors = ButtonDefaults.buttonColors(
                            color = MiuixTheme.colorScheme.surface,
                            disabledColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.5f)
                        ),
                        cornerRadius = 14.dp,
                        minHeight = 44.dp,
                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(AppIcons.Telegram, contentDescription = null, tint = MiuixTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        Text(" ${strings.sendTelegram}", style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Button(
                        onClick = {
                            onHaptic()
                            val plainText = TelegramService.formatPlainReceiptText(
                                receiptNumber = receiptNumber,
                                sellerName = sellerName,
                                customerName = customerName,
                                dateTimeStr = dateFormatted,
                                items = resolvedItems,
                                totalAmount = totalAmount,
                                totalWeightKg = totalWeightKg,
                                totalPieces = totalPieces,
                                strings = strings
                            )
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Receipt", plainText))
                            Toast.makeText(context, strings.receiptCopied, Toast.LENGTH_SHORT).show()
                        },
                        colors = ButtonDefaults.buttonColors(
                            color = MiuixTheme.colorScheme.surface,
                            disabledColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.5f)
                        ),
                        cornerRadius = 14.dp,
                        minHeight = 44.dp,
                        insideMargin = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MiuixTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
                        Text(" ${strings.copyReceipt}", style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                // Bottom Action Row: Close + Print & Save
                Row(
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TextButton(
                        text = strings.close,
                        onClick = { onHaptic(); onDismiss() },
                        minHeight = 50.dp,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onHaptic(); if (printerEnabled) onPrintAndSave() else onSaveOnly() },
                        colors = ButtonDefaults.buttonColorsPrimary(),
                        cornerRadius = 16.dp,
                        minHeight = 50.dp,
                        modifier = Modifier.weight(2f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                if (printerEnabled) Icons.Rounded.Print else Icons.Rounded.Save,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(19.dp)
                            )
                            Text(
                                if (printerEnabled) strings.printAndSave else strings.saveOnly,
                                style = MiuixTheme.textStyles.button,
                                color = MiuixTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetaRow(
    label: String,
    value: String,
    highlightValue: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
        Text(
            value,
            style = MiuixTheme.textStyles.body2,
            fontWeight = FontWeight.SemiBold,
            color = if (highlightValue) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface
        )
    }
}
