package com.procraftkrd.zhmyrar.ui.i18n

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppStringsTest {

    @Test
    fun `language direction and digit mode are accurate`() {
        assertTrue(AppLanguage.KURDISH_SORANI.isRtl)
        assertTrue(AppLanguage.ARABIC.isRtl)
        assertFalse(AppLanguage.ENGLISH.isRtl)

        assertTrue(StringsCkb.useEasternDigits)
        assertTrue(StringsAr.useEasternDigits)
        assertFalse(StringsEn.useEasternDigits)
    }

    @Test
    fun `default categories translate cleanly across all three languages`() {
        assertEquals("کانزا", StringsCkb.displayCategory("کانزا"))
        assertEquals("المعادن", StringsAr.displayCategory("کانزا"))
        assertEquals("Metals", StringsEn.displayCategory("کانزا"))

        assertEquals("خۆراک", StringsCkb.displayCategory("خۆراک"))
        assertEquals("المواد الغذائية", StringsAr.displayCategory("خۆراک"))
        assertEquals("Food", StringsEn.displayCategory("خۆراک"))

        // Custom category names remain untouched
        assertEquals("پلاستیک", StringsEn.displayCategory("پلاستیک"))
    }
}
