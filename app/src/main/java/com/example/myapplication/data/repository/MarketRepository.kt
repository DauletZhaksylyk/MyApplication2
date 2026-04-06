package com.example.myapplication.data.repository

import com.example.myapplication.data.Stock
import com.example.myapplication.data.db.dao.StocksDao
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest

class MarketRepository(
    private val dao: StocksDao
) {
    fun observeMarket(): Flow<List<Stock>> =
        dao.observeStocks().mapLatest { stocks ->
            // Подтягиваем history для каждого тикера (для мини-графика)
            coroutineScope {
                stocks.map { s ->
                    async {
                        val hist = dao.getHistory(s.ticker).map { it.price }
                        Stock(
                            ticker = s.ticker,
                            name = s.name,
                            price = s.price,
                            changePct = s.changePct,
                            history = hist
                        )
                    }
                }.map { it.await() }
            }
        }
}