package com.example.myapplication.data.db.entities

import androidx.room.Entity

@Entity(
    tableName = "positions",
    primaryKeys = ["userId", "ticker"]
)
data class PositionEntity(
    val userId: Long,
    val ticker: String,
    val avgPrice: Double,
    val shares: Int
)