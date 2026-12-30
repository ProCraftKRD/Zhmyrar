package com.procraftkrd.zhmyrar.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMerge
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.ui.components.MiuixInsetDivider
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape
import top.yukonga.miuix.kmp.utils.overScrollVertical

@Composable
fun CalculatorScreen(
    materials: List<MaterialItem>,
    invoiceItems: List<InvoiceItem>,
    customerName: String,
    onCustomerNameChange: (String) -> Unit,
    activeCategory: String,
    listState: LazyListState,
    onCategorySelected: (String) -> Unit,
    onMaterialClick: (MaterialItem) -> Unit,
    onCustomMaterialClick: () -> Unit,
    onEditCartItem: (InvoiceItem) -> Unit,
    onDeleteCartItem: (InvoiceItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val eastern = strings.useEasternDigits
    val focusManager = LocalFocusManager.current

    val categories = remember(materials) {
        materials.map { it.category.ifBlank { "گشتی" } }.distinct().ifEmpty { listOf("گشتی") }
    }
    val categoryCounts = remember(materials) {
        materials.groupingBy { it.category.ifBlank { "گشتی" } }.eachCount()
    }
    val filteredMaterials = remember(materials, activeCategory, categories) {
        if (categories.size <= 1) materials
        else materials.filter { it.category.ifBlank { "گشتی" } == activeCategory }
    }
    val totalWeightKg = remember(invoiceItems) { invoiceItems.filter { it.unit == "kg" }.sumOf { it.numericWeight } }
    val totalPieces = remember(invoiceItems) { invoiceItems.filter { it.unit == "piece" }.sumOf { it.numericWeight } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) { detectTapGestures(onTap = { focusManager.clearFocus() }) }
    ) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .overScrollVertical(),
            contentPadding = PaddingValues(top = 4.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Seller Input (clean borderless MIUIX pill field)
            item {
                TextField(
                    value = customerName,
                    onValueChange = onCustomerNameChange,
                    label = strings.sellerNameLabel,
                    leadingIcon = {
                        Icon(
                            Icons.Rounded.PersonOutline,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(start = 14.dp).size(20.dp)
                        )
                    },
                    trailingIcon = if (customerName.isNotEmpty()) {
                        {
                            IconButton(
                                onClick = { onCustomerNameChange("") },
                                minWidth = 38.dp,
                                minHeight = 38.dp
                            ) {
                                Icon(
                                    Icons.Rounded.Close,
                                    contentDescription = strings.cancel,
                                    tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else null,
                    backgroundColor = MiuixTheme.colorScheme.surface,
                    cornerRadius = 16.dp,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                )
            }

            // Category Capsule Chips (clean borderless HyperOS pills)
            if (categories.size > 1) {
                item {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(categories, key = { it }) { category ->
                            val isActive = category == activeCategory
                            val count = categoryCounts[category] ?: 0
                            Box(
                                modifier = Modifier
                                    .clip(SmoothRoundedCornerShape(20.dp))
                                    .background(
                                        if (isActive) MiuixTheme.colorScheme.primary
                                        else MiuixTheme.colorScheme.surface
                                    )
                                    .clickable { onCategorySelected(category) }
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${strings.displayCategory(category)} · ${ArabicNumerals.localizeDigits(count, eastern)}",
                                    style = MiuixTheme.textStyles.body2,
                                    fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isActive) MiuixTheme.colorScheme.onPrimary else MiuixTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            // Borderless Squircle Material Grid
            item {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp)
                ) {
                    val cols = when {
                        maxWidth < 320.dp -> 2
                        maxWidth < 560.dp -> 3
                        maxWidth < 780.dp -> 4
                        else -> 5
                    }
                    val chunked = filteredMaterials.chunked(cols)

                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        chunked.forEach { rowMaterials ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowMaterials.forEach { mat ->
                                    MaterialQuickTile(
                                        material = mat,
                                        onClick = { onMaterialClick(mat) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                repeat(cols - rowMaterials.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }

                        // Clean Custom Item Button
                        Button(
                            onClick = onCustomMaterialClick,
                            colors = ButtonDefaults.buttonColors(
                                color = MiuixTheme.colorScheme.surface,
                                disabledColor = MiuixTheme.colorScheme.surface.copy(alpha = 0.5f)
                            ),
                            cornerRadius = 16.dp,
                            minHeight = 46.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier.size(19.dp)
                                )
                                Text(
                                    strings.addOtherMaterial,
                                    style = MiuixTheme.textStyles.headline2,
                                    fontWeight = FontWeight.Medium,
                                    color = MiuixTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Grouped HyperOS Cart Section
            item {
                val summarySuffix = buildList {
                    add(ArabicNumerals.localizeDigits(invoiceItems.size, eastern))
                    if (totalWeightKg > 0) add("${ArabicNumerals.formatQuantity(totalWeightKg, eastern)} ${strings.unitKgShort}")
                    if (totalPieces > 0) add("${ArabicNumerals.formatQuantity(totalPieces, eastern)} ${strings.unitPieceShort}")
                }.joinToString(" · ")

                Column(modifier = Modifier.fillMaxWidth()) {
                    SmallTitle(
                        text = if (invoiceItems.isNotEmpty()) "${strings.cartTitle}  ($summarySuffix)" else strings.cartTitle
                    )

                    if (invoiceItems.isEmpty()) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            insideMargin = PaddingValues(vertical = 36.dp, horizontal = 24.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    Icons.Rounded.ShoppingCart,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                    modifier = Modifier.size(32.dp)
                                )
                                Text(
                                    strings.emptyCartTitle,
                                    style = MiuixTheme.textStyles.headline2,
                                    color = MiuixTheme.colorScheme.onSurface
                                )
                                Text(
                                    strings.emptyCartDesc,
                                    style = MiuixTheme.textStyles.footnote1,
                                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            insideMargin = PaddingValues(0.dp)
                        ) {
                            invoiceItems.forEachIndexed { idx, item ->
                                val matched = materials.find { it.id == item.materialId }
                                val displayName = if (item.materialId == "custom") {
                                    item.customName.ifBlank { strings.customMaterial }
                                } else {
                                    item.customName.ifBlank { matched?.name ?: strings.unknownItem }
                                }
                                CartItemRow(
                                    item = item,
                                    displayName = displayName,
                                    onClick = { onEditCartItem(item) },
                                    onDelete = { onDeleteCartItem(item) }
                                )
                                if (idx < invoiceItems.lastIndex) {
                                    MiuixInsetDivider(startIndent = 16.dp, endIndent = 16.dp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MaterialQuickTile(
    material: MaterialItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val eastern = strings.useEasternDigits
    val unitLabel = if (material.unit == "piece") strings.unitPieceShort else strings.unitKgShort
    val priceText = if (material.defaultPrice > 0) ArabicNumerals.formatMoney(material.defaultPrice, eastern) else strings.noPrice

    Surface(
        onClick = onClick,
        shape = SmoothRoundedCornerShape(16.dp),
        color = MiuixTheme.colorScheme.surface,
        modifier = modifier.heightIn(min = 76.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = material.name,
                style = MiuixTheme.textStyles.headline2,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Text(
                text = "$priceText / $unitLabel",
                style = MiuixTheme.textStyles.footnote2,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun CartItemRow(
    item: InvoiceItem,
    displayName: String,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current
    val eastern = strings.useEasternDigits
    val unitLabel = if (item.unit == "piece") strings.unitPieceShort else strings.unitKgShort

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                .clip(SmoothRoundedCornerShape(12.dp))
                .background(MiuixTheme.colorScheme.secondaryContainer)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    ArabicNumerals.formatQuantity(item.kg, useEasternDigits = eastern),
                    style = MiuixTheme.textStyles.headline2,
                    fontWeight = FontWeight.Bold,
                    color = MiuixTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                Text(
                    unitLabel,
                    style = MiuixTheme.textStyles.footnote2.copy(fontSize = 10.sp),
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary
                )
            }
        }

        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                displayName,
                style = MiuixTheme.textStyles.headline2,
                fontWeight = FontWeight.SemiBold,
                color = MiuixTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                "${ArabicNumerals.formatMoney(item.numericPrice, eastern)} ${strings.currency} / $unitLabel",
                style = MiuixTheme.textStyles.footnote1,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (item.history.size > 1) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Rounded.CallMerge,
                        contentDescription = null,
                        tint = MiuixTheme.colorScheme.primary,
                        modifier = Modifier.size(12.dp)
                    )
                    val histText = item.history.joinToString(" + ") {
                        if (it % 1.0 == 0.0) it.toLong().toString() else it.toString()
                    }
                    Text(
                        "(${ArabicNumerals.localizeDigits(histText, eastern)})",
                        style = MiuixTheme.textStyles.footnote2,
                        color = MiuixTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                ArabicNumerals.formatMoney(item.totalAmount, eastern),
                style = MiuixTheme.textStyles.headline2,
                fontWeight = FontWeight.Bold,
                color = MiuixTheme.colorScheme.onSurface
            )
            IconButton(
                onClick = onDelete,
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
}
