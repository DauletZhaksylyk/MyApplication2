package com.example.myapplication.data.db.entities

import androidx.room.Entity

@Entity(
    tableName = "stock_history",
    primaryKeys = ["ticker", "idx"]
)
data class StockHistoryEntity(
    val ticker: String,
    val idx: Int,      // 0..n-1 (или timestamp)
    val price: Double
)