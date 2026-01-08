package com.example.myapplication.data

import androidx.room.ColumnInfo

data class MonthlyTotal(
    @ColumnInfo(name = "month") val month: String,   // ej. "2025-12"
    @ColumnInfo(name = "total") val total: Double?
)
