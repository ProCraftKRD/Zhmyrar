package com.procraftkrd.zhmyrar.data.model

data class ReceiptDesignConfig(
    val paperWidth: String = "58mm", // "58mm" (384 dots) or "80mm" (576 dots)
    val headerFontSize: Int = 24, // 20, 24, 28
    val showDate: Boolean = true,
    val showReceiptNumber: Boolean = true,
    val showSeller: Boolean = true,
    val showWeight: Boolean = true,
    val showPieces: Boolean = true,
    val customFooter: String = "سوپاس بۆ مامەڵەکەتان",
    val autoCut: Boolean = true,
    val feedLines: Int = 2
)
