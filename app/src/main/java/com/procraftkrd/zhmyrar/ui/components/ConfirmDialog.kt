package com.procraftkrd.zhmyrar.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ConfirmDialog(
    title: String? = null,
    message: String,
    confirmLabel: String? = null,
    dismissLabel: String? = null,
    neutralLabel: String? = null,
    isDestructive: Boolean = true,
    onConfirm: () -> Unit,
    onNeutral: (() -> Unit)? = null,
    onDismiss: () -> Unit,
    onHaptic: () -> Unit
) {
    val strings = LocalAppStrings.current
    val semantic = LocalSemanticColors.current

    HyperOsDialog(
        title = title ?: strings.confirmTitle,
        summary = message,
        onDismissRequest = onDismiss
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (neutralLabel != null && onNeutral != null) {
                TextButton(
                    text = neutralLabel,
                    onClick = {
                        onHaptic()
                        onNeutral()
                    },
                    colors = ButtonDefaults.textButtonColors(
                        color = semantic.dangerContainer,
                        textColor = semantic.onDangerContainer
                    ),
                    minHeight = 46.dp,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TextButton(
                    text = dismissLabel ?: strings.no,
                    onClick = {
                        onHaptic()
                        onDismiss()
                    },
                    minHeight = 46.dp,
                    modifier = Modifier.weight(1f)
                )
                TextButton(
                    text = confirmLabel ?: strings.yes,
                    onClick = {
                        onHaptic()
                        onConfirm()
                    },
                    colors = if (isDestructive) {
                        ButtonDefaults.textButtonColors(
                            color = semantic.danger,
                            textColor = MiuixTheme.colorScheme.onPrimary
                        )
                    } else {
                        ButtonDefaults.textButtonColorsPrimary()
                    },
                    minHeight = 46.dp,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
