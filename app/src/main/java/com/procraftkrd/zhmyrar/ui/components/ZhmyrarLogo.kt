package com.procraftkrd.zhmyrar.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.procraftkrd.zhmyrar.ui.theme.LocalSemanticColors
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.utils.SmoothRoundedCornerShape

/**
 * Dynamic theme-aware Zhmyrar logo (scale + sawtooth receipt inside a HyperOS squircle).
 * Automatically adapts to every MIUIX accent palette, light/OLED dark mode, and Dynamic Color.
 */
@Composable
fun ZhmyrarLogo(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
    cornerRadius: Dp = size * 0.27f,
    contentDescription: String? = null
) {
    val primary = MiuixTheme.colorScheme.primary
    val onPrimary = MiuixTheme.colorScheme.onPrimary
    val isDark = LocalSemanticColors.current.isDark

    // Slightly deeper secondary stop for subtle HyperOS depth without harsh gradients
    val bgEnd = if (isDark) {
        lerp(primary, Color.Black, 0.22f)
    } else {
        lerp(primary, Color.Black, 0.14f)
    }
    val sheetBg = onPrimary
    val sheetBottom = lerp(onPrimary, primary, 0.08f)
    val softLine = primary.copy(alpha = 0.28f)
    val barSecondary = primary.copy(alpha = 0.72f)

    Canvas(
        modifier = modifier
            .size(size)
            .clip(SmoothRoundedCornerShape(cornerRadius))
            .then(
                if (contentDescription != null) {
                    Modifier.semantics { this.contentDescription = contentDescription }
                } else Modifier
            )
    ) {
        val sx = this.size.width / 512f
        val sy = this.size.height / 512f

        // Full squircle fill (clipped cleanly by SmoothRoundedCornerShape)
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(primary, bgEnd),
                start = Offset(0f, 0f),
                end = Offset(this.size.width, this.size.height)
            )
        )

        // Subtle inner rim highlight
        drawRoundRect(
            color = onPrimary.copy(alpha = 0.14f),
            topLeft = Offset(18f * sx, 18f * sy),
            size = Size(476f * sx, 476f * sy),
            cornerRadius = CornerRadius(118f * sx, 118f * sy),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f * sx)
        )

        // Sawtooth receipt card
        val sheetPath = Path().apply {
            moveTo(146f * sx, 146f * sy)
            cubicTo(146f * sx, 124f * sy, 164f * sx, 106f * sy, 186f * sx, 106f * sy)
            lineTo(326f * sx, 106f * sy)
            cubicTo(348f * sx, 106f * sy, 366f * sx, 124f * sy, 366f * sx, 146f * sy)
            lineTo(366f * sx, 392f * sy)
            lineTo(344f * sx, 374f * sy)
            lineTo(322f * sx, 392f * sy)
            lineTo(300f * sx, 374f * sy)
            lineTo(278f * sx, 392f * sy)
            lineTo(256f * sx, 374f * sy)
            lineTo(234f * sx, 392f * sy)
            lineTo(212f * sx, 374f * sy)
            lineTo(190f * sx, 392f * sy)
            lineTo(168f * sx, 374f * sy)
            lineTo(146f * sx, 392f * sy)
            close()
        }
        drawPath(
            path = sheetPath,
            brush = Brush.verticalGradient(
                colors = listOf(sheetBg, sheetBottom),
                startY = 106f * sy,
                endY = 392f * sy
            )
        )

        // Scale crossbar motif
        drawRoundRect(
            color = primary,
            topLeft = Offset(190f * sx, 152f * sy),
            size = Size(132f * sx, 24f * sy),
            cornerRadius = CornerRadius(12f * sx, 12f * sy)
        )
        drawCircle(
            color = primary,
            radius = 22f * sx,
            center = Offset(256f * sx, 164f * sy)
        )
        drawCircle(
            color = sheetBg,
            radius = 9f * sx,
            center = Offset(256f * sx, 164f * sy)
        )

        // Balance bars
        drawRoundRect(
            color = primary.copy(alpha = 0.88f),
            topLeft = Offset(190f * sx, 212f * sy),
            size = Size(58f * sx, 20f * sy),
            cornerRadius = CornerRadius(10f * sx, 10f * sy)
        )
        drawRoundRect(
            color = barSecondary,
            topLeft = Offset(268f * sx, 212f * sy),
            size = Size(54f * sx, 20f * sy),
            cornerRadius = CornerRadius(10f * sx, 10f * sy)
        )

        // Ledger rows
        drawRoundRect(
            color = softLine,
            topLeft = Offset(190f * sx, 258f * sy),
            size = Size(132f * sx, 18f * sy),
            cornerRadius = CornerRadius(9f * sx, 9f * sy)
        )
        drawRoundRect(
            color = softLine,
            topLeft = Offset(190f * sx, 298f * sy),
            size = Size(84f * sx, 18f * sy),
            cornerRadius = CornerRadius(9f * sx, 9f * sy)
        )

        // Accent total pill
        drawRoundRect(
            color = primary,
            topLeft = Offset(286f * sx, 294f * sy),
            size = Size(36f * sx, 26f * sy),
            cornerRadius = CornerRadius(13f * sx, 13f * sy)
        )
    }
}
