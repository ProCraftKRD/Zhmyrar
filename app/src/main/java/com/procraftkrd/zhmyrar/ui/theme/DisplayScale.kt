package com.procraftkrd.zhmyrar.ui.theme

import androidx.compose.ui.unit.Density

/**
 * Accessibility-friendly UI & text scaling presets that scale layouts, icons, spacing,
 * touch targets, and typography harmoniously across all screen sizes and DPIs.
 */
enum class AppDisplayScale(
    val storageKey: String,
    val densityMultiplier: Float,
    val fontMultiplier: Float
) {
    COMPACT("COMPACT", densityMultiplier = 0.92f, fontMultiplier = 0.92f),
    NORMAL("NORMAL", densityMultiplier = 1.00f, fontMultiplier = 1.00f),
    LARGE("LARGE", densityMultiplier = 1.10f, fontMultiplier = 1.12f),
    EXTRA_LARGE("EXTRA_LARGE", densityMultiplier = 1.20f, fontMultiplier = 1.26f);

    /**
     * Computes an effective Compose [Density] combining the device's physical DPI/font scale
     * with the user's chosen preset, safely clamped so extreme OS font settings never break layout.
     */
    fun applyTo(base: Density): Density {
        val effectiveDensity = (base.density * densityMultiplier).coerceIn(1.0f, 5.5f)
        val effectiveFontScale = (base.fontScale * fontMultiplier).coerceIn(0.80f, 1.85f)
        return Density(density = effectiveDensity, fontScale = effectiveFontScale)
    }

    companion object {
        fun fromKey(key: String?): AppDisplayScale =
            entries.firstOrNull { it.storageKey.equals(key, ignoreCase = true) } ?: NORMAL
    }
}
