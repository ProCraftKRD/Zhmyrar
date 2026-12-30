package com.procraftkrd.zhmyrar.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.core.view.WindowCompat
import com.procraftkrd.zhmyrar.ui.i18n.AppLanguage
import com.procraftkrd.zhmyrar.ui.i18n.LocalAppStrings
import com.procraftkrd.zhmyrar.ui.i18n.stringsFor
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Immutable
data class SemanticColors(
    val success: Color,
    val successContainer: Color,
    val onSuccessContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val onDangerContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val onWarningContainer: Color,
    val isDark: Boolean
)

val LocalSemanticColors = staticCompositionLocalOf {
    SemanticColors(
        success = AppColors.SuccessLight,
        successContainer = AppColors.SuccessContainerLight,
        onSuccessContainer = AppColors.OnSuccessContainerLight,
        danger = AppColors.DangerLight,
        dangerContainer = AppColors.DangerContainerLight,
        onDangerContainer = AppColors.OnDangerContainerLight,
        warning = AppColors.WarningLight,
        warningContainer = AppColors.WarningContainerLight,
        onWarningContainer = AppColors.OnWarningContainerLight,
        isDark = false
    )
}

@Composable
fun ZhmyrarTheme(
    colorPalette: AppColorPalette = AppColorPalette.DYNAMIC,
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    language: AppLanguage = AppLanguage.KURDISH_SORANI,
    displayScale: AppDisplayScale = AppDisplayScale.NORMAL,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val context = LocalContext.current
    val dynamicPrimary = remember(isDark, colorPalette, context) {
        if (colorPalette == AppColorPalette.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (isDark) dynamicDarkColorScheme(context).primary else dynamicLightColorScheme(context).primary
        } else null
    }

    val miuixColors = remember(isDark, colorPalette, dynamicPrimary) {
        AppColors.colorsFor(colorPalette, isDark, dynamicPrimary)
    }

    val semanticColors = remember(isDark) {
        if (isDark) {
            SemanticColors(
                success = AppColors.SuccessDark,
                successContainer = AppColors.SuccessContainerDark,
                onSuccessContainer = AppColors.OnSuccessContainerDark,
                danger = AppColors.DangerDark,
                dangerContainer = AppColors.DangerContainerDark,
                onDangerContainer = AppColors.OnDangerContainerDark,
                warning = AppColors.WarningDark,
                warningContainer = AppColors.WarningContainerDark,
                onWarningContainer = AppColors.OnWarningContainerDark,
                isDark = true
            )
        } else {
            SemanticColors(
                success = AppColors.SuccessLight,
                successContainer = AppColors.SuccessContainerLight,
                onSuccessContainer = AppColors.OnSuccessContainerLight,
                danger = AppColors.DangerLight,
                dangerContainer = AppColors.DangerContainerLight,
                onDangerContainer = AppColors.OnDangerContainerLight,
                warning = AppColors.WarningLight,
                warningContainer = AppColors.WarningContainerLight,
                onWarningContainer = AppColors.OnWarningContainerLight,
                isDark = false
            )
        }
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !isDark
            insetsController.isAppearanceLightNavigationBars = !isDark
        }
    }

    val baseDensity = LocalDensity.current
    val adaptedDensity = remember(baseDensity, displayScale) {
        displayScale.applyTo(baseDensity)
    }

    val appStrings = remember(language) { stringsFor(language) }
    val layoutDirection = if (language.isRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    val textStyles = remember(language.isRtl) { getMiuixTextStyles(isRtl = language.isRtl) }

    CompositionLocalProvider(
        LocalDensity provides adaptedDensity,
        LocalSemanticColors provides semanticColors,
        LocalAppStrings provides appStrings,
        LocalLayoutDirection provides layoutDirection
    ) {
        MiuixTheme(
            colors = miuixColors,
            textStyles = textStyles,
            content = content
        )
    }
}
