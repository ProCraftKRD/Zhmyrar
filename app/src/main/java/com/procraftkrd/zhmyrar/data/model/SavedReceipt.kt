package com.procraftkrd.zhmyrar.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "saved_receipts")
data class SavedReceipt(
    @PrimaryKey val id: String,
    val receiptNumber: Long,
    val customerName: String,
    val timestamp: Long,
    val itemsJson: String,
    val totalAmount: Double,
    val totalWeightKg: Double,
    val totalPieces: Double,
    val sellerName: String = "",
    val sentToTelegram: Boolean = false
)
