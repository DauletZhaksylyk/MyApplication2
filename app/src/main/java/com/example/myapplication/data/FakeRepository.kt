package com.example.myapplication.data

object FakeRepository {

    // Хардкод логина
    const val DEMO_LOGIN = "demo"
    const val DEMO_PASS = "demo123"

    // Хардкод рынка
    val stocks: List<Stock> = listOf(
        Stock("AAPL", "Apple Inc.", 192.34, 1.12, listOf(185.0, 187.5, 186.2, 189.8, 192.34)),
        Stock("MSFT", "Microsoft", 412.10, -0.54, listOf(420.0, 418.4, 416.9, 413.2, 412.10)),
        Stock("TSLA", "Tesla", 185.70, 2.34, listOf(172.0, 176.2, 178.9, 181.0, 185.70)),
        Stock("NVDA", "NVIDIA", 892.55, 0.86, listOf(845.0, 860.0, 875.2, 885.7, 892.55)),
        Stock("AMZN", "Amazon", 168.21, -1.05, listOf(175.3, 173.0, 171.6, 169.1, 168.21))
    )
}