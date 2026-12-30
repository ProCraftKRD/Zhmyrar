package com.procraftkrd.zhmyrar.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "materials")
data class MaterialItem(
    @PrimaryKey
    val id: String,
    val category: String,
    val name: String,
    val defaultPrice: Double,
    val unit: String, // "kg" or "piece"
    val sortOrder: Int = 0
)
