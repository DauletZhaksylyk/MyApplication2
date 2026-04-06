package com.example.myapplication.data

data class Stock(
    val ticker: String,
    val name: String,
    val price: Double,
    val changePct: Double,
    val history: List<Double> // для мини-графика
)

data class Position(
    val ticker: String,
    val avgPrice: Double,
    val shares: Int
)