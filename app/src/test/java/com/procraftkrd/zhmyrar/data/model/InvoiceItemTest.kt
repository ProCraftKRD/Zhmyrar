package com.procraftkrd.zhmyrar.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class InvoiceItemTest {

    @Test
    fun `computes kg subtotal accurately`() {
        val item = InvoiceItem(
            id = "1",
            materialId = "101",
            customName = "ئاسن",
            price = "250",
            kg = "12.5",
            unit = "kg"
        )
        assertEquals(12.5, item.numericWeight, 0.0001)
        assertEquals(250.0, item.numericPrice, 0.0001)
        assertEquals(3125.0, item.totalAmount, 0.0001)
    }

    @Test
    fun `defaults blank piece quantity to one`() {
        val item = InvoiceItem(
            id = "2",
            materialId = "114",
            customName = "ماتۆر",
            price = "10000",
            kg = "",
            unit = "piece"
        )
        assertEquals(1.0, item.numericWeight, 0.0001)
        assertEquals(10000.0, item.totalAmount, 0.0001)
    }

    @Test
    fun `defaults blank kg quantity to zero`() {
        val item = InvoiceItem(
            id = "3",
            materialId = "101",
            price = "250",
            kg = "",
            unit = "kg"
        )
        assertEquals(0.0, item.numericWeight, 0.0001)
        assertEquals(0.0, item.totalAmount, 0.0001)
    }

    @Test
    fun `parses eastern arabic digits and clamps negative values`() {
        val item = InvoiceItem(
            id = "4",
            materialId = "custom",
            price = "١٠٠٠",
            kg = "٥",
            unit = "kg"
        )
        assertEquals(5000.0, item.totalAmount, 0.0001)

        val negative = InvoiceItem(id = "5", materialId = "custom", price = "-100", kg = "-2")
        assertEquals(0.0, negative.totalAmount, 0.0001)
    }
}
