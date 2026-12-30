package com.procraftkrd.zhmyrar.data.local

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromDoubleList(list: List<Double>?): String {
        return list?.joinToString(",") ?: ""
    }

    @TypeConverter
    fun toDoubleList(data: String?): List<Double> {
        if (data.isNullOrBlank()) return emptyList()
        return data.split(",").mapNotNull { it.toDoubleOrNull() }
    }
}
