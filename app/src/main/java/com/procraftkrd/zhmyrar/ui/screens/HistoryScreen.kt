package com.procraftkrd.zhmyrar.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.SavedReceipt
import com.procraftkrd.zhmyrar.ui.components.HyperOsDialog
import com.procraftkrd.zhmyrar.ui.components.MiuixInsetDivider
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import com.procraftkrd.zhmyrar.utils.AppIcons
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import com.procraftkrd.zhmyrar.utils.TelegramService
import org.json.JSONArray
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.basic.rememberTopAppBarState
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import top.yukonga.miuix.kmp.utils.overScrollVertical
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HistoryScreen(
    receipts: List<SavedReceipt>,
    onDeleteReceipt: (SavedReceipt) -> Unit,
    onClearAllHistory: () -> Unit,
    onSendTelegram: (SavedReceipt, List<InvoiceItem>) -> Unit,
    onPrintReceipt: (SavedReceipt, List<InvoiceItem>) -> Unit,
    onHaptic: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current
    val eastern = strings.useEasternDigits
    val context = LocalContext.current
    val scrollBehavior = MiuixScrollBehavior(rememberTopAppBarState())

    var searchQuery by remember { mutableStateOf("") }
    var selectedReceiptId by remember { mutableStateOf<String?>(null) }
    val selectedReceiptForDetail = remember(receipts, selectedReceiptId) {
        selectedReceiptId?.let { id -> receipts.firstOrNull { it.id == id } }
    }

    val filteredReceipts = remember(receipts, searchQuery) {
        if (searchQuery.isBlank()) receipts
        else {
            val q = searchQuery.trim().lowercase()
            receipts.filter {
                it.customerName.lowercase().contains(q) ||
                    it.receiptNumber.toString().contains(q) ||
                    ArabicNumerals.toArabicNums(it.receiptNumber).contains(q)
            }
        }
    }
    val totalValue = remember(filteredReceipts) { filteredReceipts.sumOf { it.totalAmount } }
    val dateFormatter = remember { SimpleDateFormat("yyyy/MM/dd · hh:mm a", Locale.getDefault()) }

    Column(modifier = modifier.fillMaxSize()) {
        TopAppBar(
            title = strings.historyTitle,
            scrollBehavior = scrollBehavior,
            color = MiuixTheme.colorScheme.background,
            actions = {
                if (receipts.isNotEmpty()) {
                    IconButton(
                        onClick = { onHaptic(); onClearAllHistory() },
                        backgroundColor = semantic.dangerContainer,
                        cornerRadius = 12.dp,
                        minWidth = 40.dp,
                        minHeight = 40.dp,
                        modifier = Modifier.padding(end = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = strings.deleteAllHistory,
                            tint = semantic.onDangerContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .overScrollVertical()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (receipts.isNotEmpty()) {
                item {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Card(modifier = Modifier.weight(1f), insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    strings.historyTotalReceipts,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                                Text(
                                    ArabicNumerals.localizeDigits(filteredReceipts.size, eastern),
                                    style = MiuixTheme.textStyles.title2,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Card(modifier = Modifier.weight(1.45f), insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp)) {
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    strings.historyTotalValue,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                )
                                Text(
                                    "${ArabicNumerals.formatMoney(totalValue, eastern)} ${strings.currencyShort}",
                                    style = MiuixTheme.textStyles.title3,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // HyperOS Pill Search Bar
            item {
                TextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = strings.historySearchPlaceholder,
                    backgroundColor = MiuixTheme.colorScheme.surface,
                    cornerRadius = 16.dp,
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.Search,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                            modifier = Modifier.padding(start = 14.dp).size(20.dp)
                        )
                    },
                    trailingIcon = if (searchQuery.isNotEmpty()) {
                        {
                            IconButton(onClick = { searchQuery = "" }, minWidth = 38.dp, minHeight = 38.dp) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = MiuixTheme.colorScheme.onSurfaceVariantActions, modifier = Modifier.size(18.dp))
                            }
                        }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (filteredReceipts.isEmpty()) {
                item {
                    Card(insideMargin = PaddingValues(vertical = 44.dp, horizontal = 20.dp)) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                Icons.Rounded.History,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(strings.emptyHistoryTitle, style = MiuixTheme.textStyles.headline2, color = MiuixTheme.colorScheme.onSurface)
                            Text(strings.emptyHistoryDesc, style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                        }
                    }
                }
            } else {
                // Single grouped HyperOS Card for archived receipts with inset hairline dividers
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        insideMargin = PaddingValues(0.dp)
                    ) {
                        filteredReceipts.forEachIndexed { idx, receipt ->
                            val dateStr = remember(receipt.timestamp) { dateFormatter.format(Date(receipt.timestamp)) }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onHaptic(); selectedReceiptId = receipt.id }
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            "#${ArabicNumerals.localizeDigits(receipt.receiptNumber, eastern)}",
                                            style = MiuixTheme.textStyles.footnote1,
                                            fontWeight = FontWeight.Bold,
                                            color = MiuixTheme.colorScheme.primary
                                        )
                                        Text(
                                            receipt.customerName.ifBlank { strings.generalSeller },
                                            style = MiuixTheme.textStyles.headline2,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MiuixTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(dateStr, style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                        if (receipt.totalWeightKg > 0) {
                                            Text(
                                                "${ArabicNumerals.formatQuantity(receipt.totalWeightKg, eastern)} ${strings.unitKgShort}",
                                                style = MiuixTheme.textStyles.footnote2,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            )
                                        }
                                        if (receipt.totalPieces > 0) {
                                            Text(
                                                "${ArabicNumerals.formatQuantity(receipt.totalPieces, eastern)} ${strings.unitPieceShort}",
                                                style = MiuixTheme.textStyles.footnote2,
                                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                                            )
                                        }
                                        if (receipt.sentToTelegram) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(6.dp)
                                                        .clip(CircleShape)
                                                        .background(semantic.success)
                                                )
                                                Text(
                                                    strings.sentBadge,
                                                    style = MiuixTheme.textStyles.footnote2,
                                                    color = semantic.success
                                                )
                                            }
                                        }
                                    }
                                }

                                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        "${ArabicNumerals.formatMoney(receipt.totalAmount, eastern)} ${strings.currencyShort}",
                                        style = MiuixTheme.textStyles.headline2,
                                        fontWeight = FontWeight.Bold,
                                        color = MiuixTheme.colorScheme.onSurface
                                    )
                                    IconButton(
                                        onClick = { onHaptic(); onDeleteReceipt(receipt) },
                                        backgroundColor = semantic.dangerContainer,
                                        cornerRadius = 12.dp,
                                        minWidth = 38.dp,
                                        minHeight = 38.dp
                                    ) {
                                        Icon(
                                            Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.deleteLabel,
                                            tint = semantic.onDangerContainer,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            if (idx < filteredReceipts.lastIndex) {
                                MiuixInsetDivider()
                            }
                        }
                    }
                }
            }
        }
    }

    selectedReceiptForDetail?.let { receipt ->
        val itemsList = remember(receipt.itemsJson) { parseItemsFromJson(receipt.itemsJson) }
        val dateStr = remember(receipt.timestamp) { dateFormatter.format(Date(receipt.timestamp)) }

        HyperOsDialog(
            title = "${strings.receiptTitle} #${ArabicNumerals.localizeDigits(receipt.receiptNumber, eastern)}",
            onDismissRequest = { selectedReceiptId = null }
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(SmoothRoundedCornerShape(14.dp))
                        .background(MiuixTheme.colorScheme.secondaryContainer)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (receipt.sellerName.isNotBlank()) DetailRow(strings.warehouseLabel, receipt.sellerName)
                    if (receipt.customerName.isNotBlank()) DetailRow(strings.sellerLabel, receipt.customerName, highlight = true)
                    DetailRow(strings.dateTimeLabel, dateStr)
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 200.dp)
                        .clip(SmoothRoundedCornerShape(14.dp))
                        .background(MiuixTheme.colorScheme.secondaryContainer)
                ) {
                    LazyColumn(contentPadding = PaddingValues(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(itemsList) { item ->
                            val unitStr = if (item.unit == "piece") strings.unitPieceShort else strings.unitKgShort
                            val qtyStr = ArabicNumerals.formatQuantity(item.kg, useEasternDigits = eastern)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.customName.ifBlank { strings.customMaterial }, style = MiuixTheme.textStyles.body2, fontWeight = FontWeight.SemiBold, color = MiuixTheme.colorScheme.onSurface)
                                    Text("$qtyStr $unitStr × ${ArabicNumerals.formatMoney(item.numericPrice, eastern)}", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
                                }
                                Text(
                                    "${ArabicNumerals.formatMoney(item.totalAmount, eastern)} ${strings.currencyShort}",
                                    style = MiuixTheme.textStyles.body2,
                                    fontWeight = FontWeight.Bold,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(strings.grandTotal, style = MiuixTheme.textStyles.headline2, color = MiuixTheme.colorScheme.onSurface)
                    Text(
                        "${ArabicNumerals.formatMoney(receipt.totalAmount, eastern)} ${strings.currency}",
                        style = MiuixTheme.textStyles.title4,
                        fontWeight = FontWeight.Bold,
                        color = MiuixTheme.colorScheme.primary
                    )
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            onHaptic()
                            val plainText = TelegramService.formatPlainReceiptText(
                                receiptNumber = receipt.receiptNumber,
                                sellerName = receipt.sellerName,
                                customerName = receipt.customerName,
                                dateTimeStr = dateStr,
                                items = itemsList,
                                totalAmount = receipt.totalAmount,
                                totalWeightKg = receipt.totalWeightKg,
                                totalPieces = receipt.totalPieces,
                                strings = strings
                            )
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("Receipt", plainText))
                            Toast.makeText(context, strings.receiptCopied, Toast.LENGTH_SHORT).show()
                        },
                        cornerRadius = 12.dp,
                        minHeight = 42.dp,
                        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, tint = MiuixTheme.colorScheme.onSecondary, modifier = Modifier.size(15.dp))
                        Text(" ${strings.copyReceipt}", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Button(
                        onClick = { onHaptic(); onSendTelegram(receipt, itemsList) },
                        cornerRadius = 12.dp,
                        minHeight = 42.dp,
                        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(AppIcons.Telegram, contentDescription = null, tint = MiuixTheme.colorScheme.onSecondary, modifier = Modifier.size(15.dp))
                        Text(" ${strings.sendTelegram}", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    Button(
                        onClick = { onHaptic(); onPrintReceipt(receipt, itemsList) },
                        cornerRadius = 12.dp,
                        minHeight = 42.dp,
                        insideMargin = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, tint = MiuixTheme.colorScheme.onSecondary, modifier = Modifier.size(15.dp))
                        Text(" ${strings.printReceipt}", style = MiuixTheme.textStyles.footnote2, color = MiuixTheme.colorScheme.onSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                TextButton(
                    text = strings.close,
                    onClick = { selectedReceiptId = null },
                    minHeight = 46.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String, highlight: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MiuixTheme.textStyles.footnote1, color = MiuixTheme.colorScheme.onSurfaceVariantSummary)
        Text(value, style = MiuixTheme.textStyles.body2, fontWeight = FontWeight.SemiBold, color = if (highlight) MiuixTheme.colorScheme.primary else MiuixTheme.colorScheme.onSurface)
    }
}

private fun parseItemsFromJson(jsonStr: String): List<InvoiceItem> {
    if (jsonStr.isBlank()) return emptyList()
    return try {
        val array = JSONArray(jsonStr)
        buildList(array.length()) {
            for (i in 0 until array.length()) {
                val obj = array.getJSONObject(i)
                add(
                    InvoiceItem(
                        id = obj.optString("id", UUID.randomUUID().toString()),
                        materialId = obj.optString("materialId", "custom"),
                        customName = obj.optString("customName", ""),
                        price = obj.optString("price", "0"),
                        kg = obj.optString("kg", "0"),
                        unit = obj.optString("unit", "kg")
                    )
                )
            }
        }
    } catch (_: Exception) {
        emptyList()
    }
}
