package com.procraftkrd.zhmyrar.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import com.procraftkrd.zhmyrar.R
import top.yukonga.miuix.kmp.theme.TextStyles
import top.yukonga.miuix.kmp.theme.defaultTextStyles

val VazirmatnFontFamily = FontFamily(
    Font(R.font.vazirmatn, FontWeight.Normal),
    Font(R.font.vazirmatn, FontWeight.Medium),
    Font(R.font.vazirmatn, FontWeight.SemiBold),
    Font(R.font.vazirmatn, FontWeight.Bold),
    Font(R.font.vazirmatn, FontWeight.ExtraBold),
    Font(R.font.vazirmatn, FontWeight.Black)
)

private val BalancedLineHeightStyle = LineHeightStyle(
    alignment = LineHeightStyle.Alignment.Center,
    trim = LineHeightStyle.Trim.None
)

/**
 * Xiaomi HyperOS-proportioned typography powered by Vazirmatn for crisp
 * Kurdish Sorani, Arabic, and English rendering.
 * Dynamic sizing is applied cleanly through [AppDisplayScale] via LocalDensity.
 */
fun getMiuixTextStyles(isRtl: Boolean = true): TextStyles {
    val dir = if (isRtl) TextDirection.ContentOrRtl else TextDirection.ContentOrLtr

    fun ts(
        size: Float,
        line: Float,
        weight: FontWeight = FontWeight.Normal,
        letterSpacingSp: Float = 0f
    ) = TextStyle(
        fontFamily = VazirmatnFontFamily,
        fontWeight = weight,
        fontSize = size.sp,
        lineHeight = line.sp,
        letterSpacing = letterSpacingSp.sp,
        textDirection = dir,
        lineHeightStyle = BalancedLineHeightStyle,
        fontFeatureSettings = "tnum"
    )

    return defaultTextStyles(
        title1 = ts(30f, 40f, FontWeight.Bold, -0.4f),     // HyperOS Large TopAppBar Title
        title2 = ts(22f, 30f, FontWeight.Bold, -0.25f),    // Prominent monetary/KPI totals
        title3 = ts(18.5f, 26f, FontWeight.SemiBold, -0.15f), // Sheet/dialog headers
        title4 = ts(16.5f, 24f, FontWeight.SemiBold, -0.1f),  // SmallTopAppBar & card titles
        headline1 = ts(16f, 23f, FontWeight.SemiBold),     // Primary row title (HyperOS list item)
        headline2 = ts(15f, 21.5f, FontWeight.Medium),     // Compact row/tile title
        main = ts(15.5f, 23f, FontWeight.Normal),          // Standard reading text
        paragraph = ts(15f, 23.5f, FontWeight.Normal),     // Multi-line prose
        button = ts(15f, 21f, FontWeight.SemiBold),        // HyperOS capsule/rounded button
        subtitle = ts(13.5f, 19.5f, FontWeight.Medium),    // SmallTitle section headers
        body1 = ts(14.5f, 21.5f, FontWeight.Normal),
        body2 = ts(13.5f, 20f, FontWeight.Normal),
        footnote1 = ts(12.5f, 18f, FontWeight.Normal),     // HyperOS row summary text
        footnote2 = ts(11.5f, 16.5f, FontWeight.Medium)    // Compact metadata labels
    )
}
