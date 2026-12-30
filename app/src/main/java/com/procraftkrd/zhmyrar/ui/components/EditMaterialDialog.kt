package com.procraftkrd.zhmyrar.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun EditMaterialDialog(
    material: MaterialItem,
    availableCategories: List<String>,
    onDismiss: () -> Unit,
    onSave: (MaterialItem) -> Unit,
    onHaptic: () -> Unit
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current
    val eastern = strings.useEasternDigits

    var name by remember(material) { mutableStateOf(material.name) }
    var category by remember(material) { mutableStateOf(material.category.ifBlank { "گشتی" }) }
    var unit by remember(material) { mutableStateOf(material.unit) }
    var priceText by remember(material) {
        mutableStateOf(ArabicNumerals.formatPlainDecimal(material.defaultPrice))
    }
    var nameError by remember(material) { mutableStateOf(false) }

    val mergedCategories = remember(availableCategories) {
        (listOf("کانزا", "خۆراک", "گشتی") + availableCategories).distinct()
    }

    HyperOsDialog(
        title = strings.editTitle,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                value = name,
                onValueChange = {
                    name = it
                    if (it.isNotBlank()) nameError = false
                },
                label = strings.materialNameLabel,
                backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            if (nameError) {
                Text(
                    text = strings.materialNameRequired,
                    style = MiuixTheme.textStyles.footnote2,
                    color = semantic.danger,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Category selection pills (no category editing text box)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                mergedCategories.forEach { cat ->
                    val selected = category == cat
                    Box(
                        modifier = Modifier
                            .clip(SmoothRoundedCornerShape(10.dp))
                            .background(
                                if (selected) MiuixTheme.colorScheme.primary
                                else MiuixTheme.colorScheme.secondaryContainer
                            )
                            .clickable {
                                onHaptic()
                                category = cat
                            }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(
                            text = strings.displayCategory(cat),
                            style = MiuixTheme.textStyles.footnote1,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (selected) MiuixTheme.colorScheme.onPrimary
                            else MiuixTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            MiuixSegmentedToggle(
                options = listOf(strings.unitKgLong, strings.unitPieceLong),
                selectedIndex = if (unit == "piece") 1 else 0,
                onSelect = { idx ->
                    onHaptic()
                    unit = if (idx == 1) "piece" else "kg"
                }
            )

            TextField(
                value = ArabicNumerals.localizeDigits(priceText, eastern),
                onValueChange = { priceText = ArabicNumerals.sanitizeDecimalInput(it) },
                label = strings.basePriceLabel,
                backgroundColor = MiuixTheme.colorScheme.secondaryContainer,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    text = strings.cancel,
                    onClick = { onHaptic(); onDismiss() },
                    minHeight = 46.dp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = strings.saveChanges,
                    onClick = {
                        onHaptic()
                        if (name.isBlank()) {
                            nameError = true
                            return@TextButton
                        }
                        val parsedPrice = ArabicNumerals.fromArabicNums(priceText)
                            .toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                        onSave(
                            material.copy(
                                name = name.trim(),
                                category = category,
                                unit = unit,
                                defaultPrice = parsedPrice
                            )
                        )
                    },
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                    minHeight = 46.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
