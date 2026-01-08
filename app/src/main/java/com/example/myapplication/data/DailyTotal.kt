package com.example.myapplication.data

import androidx.room.ColumnInfo

// Represents a grouped daily total returned by a Room query
data class DailyTotal(
    @ColumnInfo(name = "day") val day: String,
    @ColumnInfo(name = "total") val total: Double?
)
