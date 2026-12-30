package com.procraftkrd.zhmyrar.ui.theme

import androidx.compose.ui.graphics.Color
import top.yukonga.miuix.kmp.theme.Colors
import top.yukonga.miuix.kmp.theme.darkColorScheme as miuixDarkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme as miuixLightColorScheme

enum class AppColorPalette(val storageKey: String, val swatchColor: Color) {
    DYNAMIC("DYNAMIC", Color(0xFF3482FF)),
    INDIGO("INDIGO", Color(0xFF4F46E5)),
    NAVY("NAVY", Color(0xFF1A417A)),
    AMOLED("AMOLED", Color(0xFF3482FF)),
    YIN_YANG("YIN_YANG", Color(0xFF111111)),
    EMERALD("EMERALD", Color(0xFF059669)),
    TEAL("TEAL", Color(0xFF0D9488)),
    AMETHYST("AMETHYST", Color(0xFF7C3AED)),
    ROSE("ROSE", Color(0xFFE11D48)),
    SUNSET("SUNSET", Color(0xFFFF6900)); // Iconic Xiaomi Orange

    companion object {
        fun fromKey(key: String?): AppColorPalette =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: DYNAMIC
    }
}

enum class ThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(key: String?): ThemeMode =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * Authentic Xiaomi HyperOS / MIUIX 0.3.0 neutral color system.
 * Backgrounds stay pure calm neutral (#F7F7F7 light / #000000 OLED dark)
 * with borderless elevated cards (#FFFFFF light / #1A1A1A dark).
 * Palettes tint accents cleanly without washing the whole page in pastel color.
 */
object AppColors {
    val SuccessLight = Color(0xFF16A34A)
    val SuccessContainerLight = Color(0xFFE8F8EE)
    val OnSuccessContainerLight = Color(0xFF14532D)
    val SuccessDark = Color(0xFF4ADE80)
    val SuccessContainerDark = Color(0xFF132A1C)
    val OnSuccessContainerDark = Color(0xFF86EFAC)

    val DangerLight = Color(0xFFE53935)
    val DangerContainerLight = Color(0xFFFDECEC)
    val OnDangerContainerLight = Color(0xFF991B1B)
    val DangerDark = Color(0xFFFF6B6B)
    val DangerContainerDark = Color(0xFF2D1616)
    val OnDangerContainerDark = Color(0xFFFFB4B4)

    val WarningLight = Color(0xFFF59E0B)
    val WarningContainerLight = Color(0xFFFFF5E5)
    val OnWarningContainerLight = Color(0xFF78350F)
    val WarningDark = Color(0xFFFBBF24)
    val WarningContainerDark = Color(0xFF2E220D)
    val OnWarningContainerDark = Color(0xFFFDE68A)

    fun lightMiuix(
        primary: Color,
        onPrimary: Color = Color.White,
        primaryVariant: Color = primary,
        tertiaryBg: Color = primary.copy(alpha = 0.10f),
        background: Color = Color(0xFFF7F7F7),
        surface: Color = Color(0xFFFFFFFF),
        surfaceContainer: Color = Color(0xFFF9F9F9),
        surfaceContainerHigh: Color = Color(0xFFE8E8E8)
    ): Colors = miuixLightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primaryVariant,
        onPrimaryVariant = primary.copy(alpha = 0.78f),
        disabledPrimary = primary.copy(alpha = 0.32f),
        disabledOnPrimary = Color.White.copy(alpha = 0.85f),
        disabledPrimaryButton = primary.copy(alpha = 0.32f),
        disabledOnPrimaryButton = Color.White,
        disabledPrimarySlider = primary.copy(alpha = 0.32f),
        primaryContainer = primary.copy(alpha = 0.14f),
        onPrimaryContainer = primary,
        secondary = Color(0xFFF0F0F0),
        onSecondary = Color(0xFF1A1A1A),
        secondaryVariant = Color(0xFFF2F2F2),
        onSecondaryVariant = Color(0xFF333333),
        secondaryContainer = Color(0xFFF0F0F0),
        onSecondaryContainer = Color(0xFF5C5C5C),
        secondaryContainerVariant = Color(0xFFEBEBEB),
        onSecondaryContainerVariant = Color(0xFF4F4F4F),
        tertiaryContainer = tertiaryBg,
        onTertiaryContainer = primary,
        tertiaryContainerVariant = tertiaryBg,
        background = background,
        onBackground = Color(0xFF000000),
        onBackgroundVariant = Color(0xFF7A7A7A),
        surface = surface,
        onSurface = Color(0xFF000000),
        surfaceVariant = Color(0xFFF5F5F5),
        onSurfaceSecondary = Color(0xCC000000),
        onSurfaceVariantSummary = Color(0x8C000000),
        onSurfaceVariantActions = Color(0x66000000),
        outline = Color(0xFFD9D9D9),
        dividerLine = Color(0xFFE8E8E8),
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = Color(0xFF1A1A1A),
        onSurfaceContainerVariant = Color(0xFF737373),
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = Color(0xFF4D4D4D),
        surfaceContainerHighest = Color(0xFFE5E5E5),
        onSurfaceContainerHighest = Color(0xFF000000)
    )

    fun darkMiuix(
        primary: Color,
        onPrimary: Color = Color.White,
        primaryVariant: Color = primary,
        tertiaryBg: Color = primary.copy(alpha = 0.18f),
        background: Color = Color(0xFF000000),
        surface: Color = Color(0xFF1A1A1A),
        surfaceContainer: Color = Color(0xFF141414),
        surfaceContainerHigh: Color = Color(0xFF242424)
    ): Colors = miuixDarkColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryVariant = primaryVariant,
        onPrimaryVariant = primary.copy(alpha = 0.80f),
        disabledPrimary = primary.copy(alpha = 0.30f),
        disabledOnPrimary = Color(0xFF9E9E9E),
        disabledPrimaryButton = primary.copy(alpha = 0.30f),
        disabledOnPrimaryButton = Color.White.copy(alpha = 0.55f),
        disabledPrimarySlider = primary.copy(alpha = 0.30f),
        primaryContainer = primary.copy(alpha = 0.20f),
        onPrimaryContainer = primary,
        secondary = Color(0xFF292929),
        onSecondary = Color(0xFFF2F2F2),
        secondaryVariant = Color(0xFF242424),
        onSecondaryVariant = Color(0xFFDADADA),
        secondaryContainer = Color(0xFF262626),
        onSecondaryContainer = Color(0xFFA3A3A3),
        secondaryContainerVariant = Color(0xFF2E2E2E),
        onSecondaryContainerVariant = Color(0xFFB3B3B3),
        tertiaryContainer = tertiaryBg,
        onTertiaryContainer = primary,
        tertiaryContainerVariant = tertiaryBg,
        background = background,
        onBackground = Color(0xFFFFFFFF),
        onBackgroundVariant = Color(0xFF8C8C8C),
        surface = surface,
        onSurface = Color(0xFFFFFFFF),
        surfaceVariant = Color(0xFF222222),
        onSurfaceSecondary = Color(0xCCFFFFFF),
        onSurfaceVariantSummary = Color(0x8CFFFFFF),
        onSurfaceVariantActions = Color(0x66FFFFFF),
        outline = Color(0xFF3A3A3A),
        dividerLine = Color(0xFF2B2B2B),
        surfaceContainer = surfaceContainer,
        onSurfaceContainer = Color(0xFFF0F0F0),
        onSurfaceContainerVariant = Color(0xFF999999),
        surfaceContainerHigh = surfaceContainerHigh,
        onSurfaceContainerHigh = Color(0xFFCCCCCC),
        surfaceContainerHighest = Color(0xFF303030),
        onSurfaceContainerHighest = Color.White
    )

    fun colorsFor(palette: AppColorPalette, isDark: Boolean, dynamicPrimary: Color? = null): Colors {
        return when (palette) {
            AppColorPalette.DYNAMIC -> {
                val p = dynamicPrimary ?: if (isDark) Color(0xFF277AF7) else Color(0xFF3482FF)
                val onP = if (isDark && dynamicPrimary != null) Color(0xFF0A0A0A) else Color.White
                if (isDark) darkMiuix(primary = p, onPrimary = onP) else lightMiuix(primary = p)
            }
            AppColorPalette.INDIGO -> if (isDark) {
                darkMiuix(primary = Color(0xFF6E7BF2), onPrimary = Color.White)
            } else {
                lightMiuix(primary = Color(0xFF4F46E5))
            }
            AppColorPalette.NAVY -> if (isDark) {
                darkMiuix(primary = Color(0xFF5B9BFF), onPrimary = Color(0xFF071A36))
            } else {
                lightMiuix(primary = Color(0xFF1A417A))
            }
            AppColorPalette.AMOLED -> if (isDark) {
                darkMiuix(
                    primary = Color(0xFF277AF7),
                    onPrimary = Color.White,
                    background = Color(0xFF000000),
                    surface = Color(0xFF111111),
                    surfaceContainer = Color(0xFF0A0A0A),
                    surfaceContainerHigh = Color(0xFF1C1C1C)
                )
            } else {
                lightMiuix(
                    primary = Color(0xFF3482FF),
                    background = Color(0xFFF7F7F7),
                    surface = Color(0xFFFFFFFF)
                )
            }
            AppColorPalette.YIN_YANG -> if (isDark) {
                darkMiuix(
                    primary = Color(0xFFFFFFFF),
                    onPrimary = Color(0xFF000000),
                    tertiaryBg = Color(0xFF2A2A2A)
                )
            } else {
                lightMiuix(
                    primary = Color(0xFF111111),
                    onPrimary = Color.White,
                    tertiaryBg = Color(0xFFEBEBEB)
                )
            }
            AppColorPalette.EMERALD -> if (isDark) {
                darkMiuix(primary = Color(0xFF22C55E), onPrimary = Color(0xFF052E16))
            } else {
                lightMiuix(primary = Color(0xFF059669))
            }
            AppColorPalette.TEAL -> if (isDark) {
                darkMiuix(primary = Color(0xFF2DD4BF), onPrimary = Color(0xFF042F2E))
            } else {
                lightMiuix(primary = Color(0xFF0D9488))
            }
            AppColorPalette.AMETHYST -> if (isDark) {
                darkMiuix(primary = Color(0xFFA78BFA), onPrimary = Color(0xFF1E103D))
            } else {
                lightMiuix(primary = Color(0xFF7C3AED))
            }
            AppColorPalette.ROSE -> if (isDark) {
                darkMiuix(primary = Color(0xFFFB7185), onPrimary = Color(0xFF3D0616))
            } else {
                lightMiuix(primary = Color(0xFFE11D48))
            }
            AppColorPalette.SUNSET -> if (isDark) {
                darkMiuix(primary = Color(0xFFFF7A1A), onPrimary = Color(0xFF2E1200))
            } else {
                lightMiuix(primary = Color(0xFFFF6900))
            }
        }
    }
}
