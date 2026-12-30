package com.procraftkrd.zhmyrar.viewmodel

import com.procraftkrd.zhmyrar.data.model.InvoiceItem
import com.procraftkrd.zhmyrar.data.model.MaterialItem
import com.procraftkrd.zhmyrar.utils.ArabicNumerals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class MaterialSyncTest {

    @Test
    fun `updates cart item price name and unit when matching old template default`() {
        val oldMat = MaterialItem("101", "کانزا", "ئاسن", 250.0, "kg")
        val updatedMat = MaterialItem("101", "کانزا", "ئاسنی نوێ", 500.0, "piece")
        val cartItem = InvoiceItem(
            id = "c1",
            materialId = "101",
            customName = "ئاسن",
            price = "250",
            kg = "10",
            unit = "kg",
            history = listOf(4.0, 6.0),
            timestamp = 12345L
        )

        val result = MainViewModel.applyMaterialUpdateToCartItem(cartItem, oldMat, updatedMat)

        assertNotNull(result)
        assertEquals("ئاسنی نوێ", result!!.customName)
        assertEquals("500", result.price)
        assertEquals("piece", result.unit)
        assertEquals(listOf(4.0, 6.0), result.history)
        assertEquals(12345L, result.timestamp)
    }

    @Test
    fun `preserves custom overridden cart price while still syncing name`() {
        val oldMat = MaterialItem("101", "کانزا", "ئاسن", 250.0, "kg")
        val updatedMat = MaterialItem("101", "کانزا", "ئاسنی باش", 400.0, "kg")
        val cartItem = InvoiceItem(
            id = "c1",
            materialId = "101",
            customName = "ئاسن",
            price = "300", // manually negotiated override
            kg = "5",
            unit = "kg"
        )

        val result = MainViewModel.applyMaterialUpdateToCartItem(cartItem, oldMat, updatedMat)

        assertNotNull(result)
        assertEquals("ئاسنی باش", result!!.customName)
        assertEquals("300", result.price)
    }

    @Test
    fun `ignores cart items from other materials`() {
        val oldMat = MaterialItem("101", "کانزا", "ئاسن", 250.0, "kg")
        val updatedMat = MaterialItem("101", "کانزا", "ئاسن", 500.0, "kg")
        val otherItem = InvoiceItem("c2", "201", "نان", "100", "2", "kg")

        assertNull(MainViewModel.applyMaterialUpdateToCartItem(otherItem, oldMat, updatedMat))
    }

    @Test
    fun `formatPlainDecimal formats integers decimals and zeros cleanly`() {
        assertEquals("", ArabicNumerals.formatPlainDecimal(0.0, blankIfZero = true))
        assertEquals("0", ArabicNumerals.formatPlainDecimal(0.0, blankIfZero = false))
        assertEquals("250", ArabicNumerals.formatPlainDecimal(250.0))
        assertEquals("12.5", ArabicNumerals.formatPlainDecimal(12.5))
    }
}
