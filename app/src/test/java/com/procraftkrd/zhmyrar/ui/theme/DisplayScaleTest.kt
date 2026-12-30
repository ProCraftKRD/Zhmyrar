package com.procraftkrd.zhmyrar.ui.theme

import androidx.compose.ui.unit.Density
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DisplayScaleTest {

    @Test
    fun `fromKey resolves all presets and falls back to NORMAL`() {
        assertEquals(AppDisplayScale.COMPACT, AppDisplayScale.fromKey("COMPACT"))
        assertEquals(AppDisplayScale.NORMAL, AppDisplayScale.fromKey("normal"))
        assertEquals(AppDisplayScale.LARGE, AppDisplayScale.fromKey("LARGE"))
        assertEquals(AppDisplayScale.EXTRA_LARGE, AppDisplayScale.fromKey("EXTRA_LARGE"))
        assertEquals(AppDisplayScale.NORMAL, AppDisplayScale.fromKey(null))
        assertEquals(AppDisplayScale.NORMAL, AppDisplayScale.fromKey("UNKNOWN"))
    }

    @Test
    fun `applyTo scales density and fontScale proportionally for standard phone`() {
        val base = Density(density = 2.75f, fontScale = 1.0f)

        val compact = AppDisplayScale.COMPACT.applyTo(base)
        val normal = AppDisplayScale.NORMAL.applyTo(base)
        val large = AppDisplayScale.LARGE.applyTo(base)
        val xl = AppDisplayScale.EXTRA_LARGE.applyTo(base)

        assertTrue(compact.density < normal.density)
        assertTrue(normal.density < large.density)
        assertTrue(large.density < xl.density)

        assertTrue(compact.fontScale < normal.fontScale)
        assertTrue(normal.fontScale < large.fontScale)
        assertTrue(large.fontScale < xl.fontScale)
    }

    @Test
    fun `applyTo safely clamps extreme OS fontScale and DPI values`() {
        val hugeOs = Density(density = 5.0f, fontScale = 2.2f)
        val xl = AppDisplayScale.EXTRA_LARGE.applyTo(hugeOs)
        assertEquals(5.5f, xl.density, 0.001f)
        assertEquals(1.85f, xl.fontScale, 0.001f)

        val tinyOs = Density(density = 0.75f, fontScale = 0.6f)
        val compact = AppDisplayScale.COMPACT.applyTo(tinyOs)
        assertEquals(1.0f, compact.density, 0.001f)
        assertEquals(0.80f, compact.fontScale, 0.001f)
    }
}
