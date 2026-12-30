package com.procraftkrd.zhmyrar.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Surface
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

/**
 * Clean Xiaomi HyperOS floating summary bar.
 * Borderless elevated surface, crisp tabular numerals with rolling counter, no rainbow shimmer.
 */
@Composable
fun GrandTotalBar(
    totalAmount: Double,
    itemCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val eastern = strings.useEasternDigits
    val hasItems = itemCount > 0

    Surface(
        onClick = onClick,
        enabled = hasItems,
        shape = SmoothRoundedCornerShape(20.dp),
        color = MiuixTheme.colorScheme.surface,
        shadowElevation = if (hasItems) 6f else 1f,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            val isCompact = maxWidth < 310.dp

            val totalBlock: @Composable (Modifier) -> Unit = { m ->
                Column(modifier = m, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (hasItems) {
                                "${strings.grandTotal} · ${ArabicNumerals.localizeDigits(itemCount, eastern)}"
                            } else {
                                strings.grandTotal
                            },
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (hasItems) {
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowUp,
                                contentDescription = null,
                                tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        AnimatedContent(
                            targetState = ArabicNumerals.formatMoney(totalAmount, eastern),
                            transitionSpec = {
                                (slideInVertically(tween(180)) { it / 2 } + fadeIn(tween(180))) togetherWith
                                    (slideOutVertically(tween(180)) { -it / 2 } + fadeOut(tween(180)))
                            },
                            label = "totalRoll"
                        ) { formatted ->
                            Text(
                                text = formatted,
                                style = MiuixTheme.textStyles.title2,
                                fontWeight = FontWeight.Bold,
                                color = if (hasItems) {
                                    MiuixTheme.colorScheme.onSurface
                                } else {
                                    MiuixTheme.colorScheme.onSurfaceVariantSummary
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = strings.currency,
                            style = MiuixTheme.textStyles.footnote1,
                            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            modifier = Modifier.padding(bottom = 3.dp)
                        )
                    }
                }
            }

            val actionButton: @Composable (Modifier) -> Unit = { m ->
                Button(
                    onClick = onClick,
                    enabled = hasItems,
                    cornerRadius = 14.dp,
                    minHeight = 44.dp,
                    colors = ButtonDefaults.buttonColorsPrimary(),
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    modifier = m
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(17.dp)
                        )
                        Text(
                            text = strings.viewReceipt,
                            style = MiuixTheme.textStyles.button,
                            color = MiuixTheme.colorScheme.onPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (isCompact) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    totalBlock(Modifier.fillMaxWidth())
                    actionButton(Modifier.fillMaxWidth())
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    totalBlock(Modifier.weight(1f).padding(end = 12.dp))
                    actionButton(Modifier)
                }
            }
        }
    }
}
