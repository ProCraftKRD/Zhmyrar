package com.procraftkrd.zhmyrar.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.procraftkrd.zhmyrar.data.local.Converters
import com.procraftkrd.zhmyrar.utils.ArabicNumerals

@Entity(tableName = "invoice_items")
@TypeConverters(Converters::class)
data class InvoiceItem(
    @PrimaryKey
    val id: String,
    val materialId: String,
    val customName: String = "",
    val price: String = "",
    val kg: String = "",
    val unit: String = "kg", // "kg" or "piece"
    val history: List<Double> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
) {
    val numericWeight: Double
        get() {
            val cleaned = ArabicNumerals.fromArabicNums(kg).trim()
            return if (cleaned.isEmpty()) {
                if (unit == "piece") 1.0 else 0.0
            } else {
                cleaned.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
            }
        }

    val numericPrice: Double
        get() = ArabicNumerals.fromArabicNums(price).trim().toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0

    val totalAmount: Double
        get() = numericPrice * numericWeight
}
